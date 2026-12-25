package voice.playback

import android.content.ComponentName
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.guava.asDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import voice.common.AppScope
import voice.common.BookId
import voice.common.pref.CurrentBook
import voice.data.Book
import voice.data.BookContent
import voice.data.ChapterId
import voice.data.repo.BookRepository
import voice.data.toUri
import voice.logging.core.Logger
import voice.playback.misc.Decibel
import voice.playback.player.BookVideo
import voice.playback.player.bookVideo
import voice.playback.session.CustomCommand
import voice.playback.session.MediaId
import voice.playback.session.MediaItemProvider
import voice.playback.session.PlaybackService
import voice.playback.session.sendCustomCommand
import voice.playback.session.toMediaIdOrNull
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** How long video stays on after its last viewer left, so a screen change does not turn it off and on again. */
private val VIDEO_OFF_DELAY = 2.seconds

/** One for the whole app: with a controller per screen, a closing one would take the video from the next. */
@SingleIn(AppScope::class)
class PlayerController
@Inject constructor(
  private val context: Context,
  @CurrentBook
  private val currentBookId: DataStore<BookId?>,
  private val bookRepository: BookRepository,
  private val mediaItemProvider: MediaItemProvider,
) {

  private var _controller: Deferred<MediaController> = newControllerAsync()

  private fun newControllerAsync() = MediaController
    .Builder(context, SessionToken(context, ComponentName(context, PlaybackService::class.java)))
    .buildAsync()
    .asDeferred()

  private val controller: Deferred<MediaController>
    get() {
      if (_controller.isCompleted) {
        val completedController = if (_controller.getCompletionExceptionOrNull() == null) _controller.getCompleted() else null
        if (completedController?.isConnected != true) {
          completedController?.release()
          _controller = newControllerAsync()
        }
      }
      return _controller
    }
  private val scope = CoroutineScope(Dispatchers.Main.immediate)

  fun setPosition(
    time: Long,
    id: ChapterId,
  ) = executeAfterPrepare { controller ->
    val bookId = currentBookId.data.first() ?: return@executeAfterPrepare
    val book = bookRepository.get(bookId) ?: return@executeAfterPrepare
    val index = book.chapters.indexOfFirst { it.id == id }
    if (index != -1) {
      controller.seekTo(index, time)
    }
  }

  fun pauseIfCurrentBookDifferentFrom(id: BookId) {
    scope.launch {
      val controller = awaitConnect() ?: return@launch
      val currentBookId = controller.currentBookId()
      if (currentBookId != null && currentBookId != id) {
        controller.pause()
      }
    }
  }

  fun skipSilence(skip: Boolean) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetSkipSilence(skip))
  }

  fun fastForward() = executeAfterPrepare { controller ->
    controller.seekForward()
  }

  fun rewind() = executeAfterPrepare { controller ->
    controller.seekBack()
  }

  fun previous() = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.ForceSeekToPrevious)
  }

  fun next() = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.ForceSeekToNext)
  }

  fun play() = executeAfterPrepare { controller ->
    controller.play()
  }

  fun pause() = executeAfterPrepare { controller ->
    controller.pause()
  }

  fun playPause() = executeAfterPrepare { controller ->
    if (controller.isPlaying) {
      controller.pause()
    } else {
      controller.play()
    }
  }

  /** Moves the player along when the position of [bookId] was changed outside of it. */
  fun seekIfLoaded(
    bookId: BookId,
    chapterId: ChapterId,
    time: Long,
  ) {
    scope.launch {
      val controller = awaitConnect() ?: return@launch
      if (controller.currentBookId() != bookId) return@launch
      val index = bookRepository.get(bookId)?.chapters?.indexOfFirst { it.id == chapterId } ?: return@launch
      if (index in 0 until controller.mediaItemCount) {
        controller.seekTo(index, time)
      }
    }
  }

  /**
   * The player's own position in [bookId], to the millisecond, or null if that book is not loaded.
   * The stored position lags it by up to the PositionUpdater interval while playing.
   */
  suspend fun livePosition(bookId: BookId): Pair<ChapterId, Long>? {
    val controller = awaitConnect() ?: return null
    if (controller.currentBookId() != bookId) return null
    val mediaId = controller.currentMediaItem?.mediaId?.toMediaIdOrNull() as? MediaId.Chapter ?: return null
    val position = controller.currentPosition.takeIf { it >= 0 } ?: return null
    return mediaId.chapterId to position
  }

  /** [book] with its position replaced by the player's live one, for millisecond-accurate bookmarks. */
  suspend fun withLivePosition(book: Book): Book {
    val (chapterId, position) = livePosition(book.id) ?: return book
    if (book.chapters.none { it.id == chapterId }) return book
    return book.copy(content = book.content.copy(currentChapter = chapterId, positionInChapter = position))
  }

  /**
   * The video of [bookId]'s current file, or null while it has none. Video is only decoded while this
   * is collected, so collect it only while the video can be seen. With [load], a video file that is not
   * in the player yet is loaded, so its picture shows before the first play.
   */
  fun video(
    bookId: BookId,
    load: Boolean,
  ): Flow<BookVideo?> = callbackFlow {
    // loading a book writes to the current book, so it has to be this one by then
    currentBookId.data.first { it == bookId }
    val controller = awaitConnect()
    if (controller == null) {
      close()
      return@callbackFlow
    }

    fun update() {
      when {
        controller.currentBookId() != bookId -> trySend(null)
        // not known yet, such as right after a jump to another file: keep showing what is shown
        controller.currentTracks.isEmpty -> Unit
        else -> trySend(controller.bookVideo())
      }
    }

    val listener = object : Player.Listener {
      override fun onEvents(player: Player, events: Player.Events) = update()
    }
    controller.addListener(listener)
    videoViewers++
    try {
      controller.setVideoEnabled(true)
      update()
      if (load && controller.currentBookId() != bookId && isVideoFile(bookId)) {
        // audio books are loaded by their first action
        // the other book must not play on into this one, but a play already asked for this one stays
        if (controller.currentBookId().let { it != null && it != bookId }) controller.pause()
        maybePrepare(controller)
      }
      awaitClose()
    } finally {
      // also when cancelled while still loading
      controller.removeListener(listener)
      videoViewers--
      scope.launch {
        delay(VIDEO_OFF_DELAY)
        if (videoViewers == 0) controller.setVideoEnabled(false)
      }
    }
  }.distinctUntilChanged()

  // only touched on the main thread
  private var videoViewers = 0

  private suspend fun isVideoFile(bookId: BookId): Boolean {
    val book = bookRepository.get(bookId) ?: return false
    return withContext(Dispatchers.IO) {
      try {
        context.contentResolver.getType(book.currentChapter.id.toUri())?.startsWith("video/") == true
      } catch (e: SecurityException) {
        Logger.w(e, "Can't read the type of ${book.currentChapter.id}")
        false
      }
    }
  }

  private fun MediaController.setVideoEnabled(enabled: Boolean) {
    trackSelectionParameters = trackSelectionParameters.buildUpon()
      .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, !enabled)
      .build()
  }

  // two actions at once must not both load the book, as the second load undoes the first action
  private val prepareMutex = Mutex()

  private suspend fun maybePrepare(controller: MediaController): Boolean = prepareMutex.withLock {
    val bookId = currentBookId.data.first() ?: return false
    if (controller.currentBookId() == bookId &&
      controller.playbackState in listOf(Player.STATE_READY, Player.STATE_BUFFERING)
    ) {
      return true
    }
    val book = bookRepository.get(bookId) ?: return false
    controller.setMediaItem(mediaItemProvider.mediaItem(book))
    controller.prepare()
    return true
  }

  private fun MediaController.currentBookId(): BookId? {
    val currentMediaItem = currentMediaItem ?: return null
    val mediaId = currentMediaItem.mediaId.toMediaIdOrNull() ?: return null
    return when (mediaId) {
      is MediaId.Book -> mediaId.id
      is MediaId.Chapter -> mediaId.bookId
      MediaId.Recent -> null
      MediaId.Root -> null
    }
  }

  fun pauseWithRewind(rewind: Duration) = executeAfterPrepare { controller ->
    controller.pause()
    controller.seekTo((controller.currentPosition - rewind.inWholeMilliseconds).coerceAtLeast(0))
  }

  fun setSpeed(speed: Float) = executeAfterPrepare { controller ->
    controller.setPlaybackSpeed(speed)
  }

  fun setGain(gain: Decibel) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetGain(gain))
  }

  fun setVolume(volume: Float) = executeAfterPrepare {
    require(volume in 0F..1F)
    it.volume = volume
  }

  private inline fun executeAfterPrepare(crossinline action: suspend (MediaController) -> Unit) {
    scope.launch {
      val controller = awaitConnect() ?: return@launch
      if (maybePrepare(controller)) {
        action(controller)
      }
    }
  }

  suspend fun awaitConnect(): MediaController? {
    return try {
      controller.await()
    } catch (e: Exception) {
      if (e is CancellationException) throw e
      Logger.e(e, "Error while connecting to media controller")
      null
    }
  }

  //PlayBook
  fun setRepeat(mode: Int) = executeAfterPrepare { controller ->
    controller.sendCustomCommand(CustomCommand.SetSetRepeat(mode))
    updateBook { it.copy(repeatMode = mode) }
  }

  fun showChapterNumbers(show: Boolean) = executeAfterPrepare { _ ->
    updateBook { it.copy(showChapterNumbers = show) }
  }

  fun useChapterCover(use: Boolean) = executeAfterPrepare { _ ->
    updateBook { it.copy(useChapterCover = use) }
  }

  private suspend fun updateBook(update: (BookContent) -> BookContent) {
    val bookId = currentBookId.data.first() ?: return
    bookRepository.updateBook(bookId, update)
  }
}
