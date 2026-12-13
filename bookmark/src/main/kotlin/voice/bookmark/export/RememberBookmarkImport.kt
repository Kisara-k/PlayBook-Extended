package voice.bookmark.export

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import voice.common.BookId
import voice.common.formatTime
import voice.common.formatTimeFraction
import voice.common.rootComponentAs
import voice.logging.core.Logger
import voice.common.R as CommonR
import voice.strings.R as StringsR

/** File managers label CSV files in several ways, so text and the common CSV types are offered. */
private val importMimeTypes = arrayOf(
  "text/*",
  "application/csv",
  "application/vnd.ms-excel",
  "application/octet-stream",
)

/**
 * Lets the user pick a bookmark file exported by this app and imports it.
 *
 * @param bookId the book to import into, or null to match the file's books to the library by title
 * @param onImported called after bookmarks were added or renamed
 * @return call this to start
 */
@Composable
fun rememberBookmarkImport(
  bookId: BookId?,
  onImported: () -> Unit = {},
): () -> Unit {
  val context = LocalContext.current
  val importer = remember { rootComponentAs<BookmarkExportComponent>().bookmarkImporter }
  val currentOnImported = rememberUpdatedState(onImported)
  // not bound to the screen, so leaving it does not stop the import halfway
  val scope = remember { MainScope() }
  // a dialog, as a toast shows only two lines
  var result by remember { mutableStateOf<ImportDialogState?>(null) }
  val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { source ->
    if (source == null) return@rememberLauncherForActivityResult
    scope.launch {
      result = try {
        val imported = importer.import(bookId, source)
        if (imported.counts.added + imported.counts.renamed > 0) currentOnImported.value()
        ImportDialogState(context.importMessage(imported.counts), imported.unmatchedBooks, imported.issues)
      } catch (e: Exception) {
        Logger.e(e, "Could not import the bookmarks")
        ImportDialogState(context.getString(StringsR.string.bookmark_import_failed), emptyList(), emptyList())
      }
    }
  }
  result?.let { state ->
    AlertDialog(
      onDismissRequest = { result = null },
      title = { Text(stringResource(StringsR.string.bookmark_import)) },
      text = { ImportResultContent(state) },
      confirmButton = {
        TextButton(onClick = { result = null }) {
          Text(stringResource(CommonR.string.ok))
        }
      },
    )
  }
  return { pick.launch(importMimeTypes) }
}

private class ImportDialogState(
  val message: String,
  val unmatchedBooks: List<ImportedBook>,
  val issues: List<BookIssues>,
)

/**
 * The counts, the books that matched no library book, and the bookmarks of matched books that
 * do not fit them, so the user knows what was left out or may sit in the wrong place.
 */
@Composable
private fun ImportResultContent(state: ImportDialogState) {
  Column(Modifier.verticalScroll(rememberScrollState())) {
    Text(state.message)
    if (state.unmatchedBooks.isNotEmpty()) {
      Text(
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        text = stringResource(StringsR.string.bookmark_import_unmatched_books),
        style = MaterialTheme.typography.titleSmall,
      )
      state.unmatchedBooks.forEach { book ->
        Column(Modifier.padding(vertical = 4.dp)) {
          Text(book.title, style = MaterialTheme.typography.bodyMedium)
          val count = pluralStringResource(StringsR.plurals.bookmark_import_book_count, book.bookmarks.size, book.bookmarks.size)
          Text(
            text = listOfNotNull(book.author, count).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    if (state.issues.isNotEmpty()) {
      Text(
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        text = stringResource(StringsR.string.bookmark_import_issues),
        style = MaterialTheme.typography.titleSmall,
      )
      state.issues.forEach { book ->
        Text(
          modifier = Modifier.padding(top = 8.dp),
          text = book.title,
          style = MaterialTheme.typography.bodyMedium,
        )
        book.issues.forEach { issue ->
          Column(Modifier.padding(vertical = 4.dp)) {
            Text(
              text = "${formatTimeFraction(issue.entry.positionInBook)}  ${issue.entry.title}",
              style = MaterialTheme.typography.bodySmall,
            )
            Text(
              text = issueText(issue),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun issueText(issue: ImportIssue): String = when (issue) {
  is ImportIssue.PastEnd -> stringResource(StringsR.string.bookmark_import_issue_past_end, formatTime(issue.bookDuration))
  is ImportIssue.MissingChapter -> stringResource(StringsR.string.bookmark_import_issue_missing_chapter, issue.entry.chapter)
  is ImportIssue.ChapterTooShort -> stringResource(
    StringsR.string.bookmark_import_issue_chapter_short,
    issue.entry.chapter,
    formatTime(issue.chapterDuration),
    formatTime(issue.entry.positionInChapter ?: 0),
  )
  is ImportIssue.OtherChapter -> stringResource(StringsR.string.bookmark_import_issue_other_chapter, issue.placedIn, issue.entry.chapter)
}

private fun Context.importMessage(counts: ImportCounts): String {
  if (counts.found == 0) return getString(StringsR.string.bookmark_import_none)
  fun part(
    id: Int,
    count: Int,
  ) = resources.getQuantityString(id, count, count)
  return buildList {
    add(part(StringsR.plurals.bookmark_import_added, counts.added))
    if (counts.renamed > 0) add(part(StringsR.plurals.bookmark_import_renamed, counts.renamed))
    if (counts.duplicates > 0) add(part(StringsR.plurals.bookmark_import_duplicates, counts.duplicates))
    if (counts.unmatched > 0) add(part(StringsR.plurals.bookmark_import_unmatched, counts.unmatched))
    if (counts.pastEnd > 0) add(part(StringsR.plurals.bookmark_import_past_end, counts.pastEnd))
  }.joinToString(separator = "\n")
}
