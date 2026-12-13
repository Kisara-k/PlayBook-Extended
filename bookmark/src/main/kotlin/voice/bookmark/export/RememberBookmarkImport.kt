package voice.bookmark.export

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import voice.common.BookId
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
  var result by remember { mutableStateOf<String?>(null) }
  val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { source ->
    if (source == null) return@rememberLauncherForActivityResult
    scope.launch {
      val message = try {
        val counts = importer.import(bookId, source)
        if (counts.added + counts.renamed > 0) currentOnImported.value()
        context.importMessage(counts)
      } catch (e: Exception) {
        Logger.e(e, "Could not import the bookmarks")
        context.getString(StringsR.string.bookmark_import_failed)
      }
      result = message
    }
  }
  result?.let { message ->
    AlertDialog(
      onDismissRequest = { result = null },
      title = { Text(stringResource(StringsR.string.bookmark_import)) },
      text = { Text(message) },
      confirmButton = {
        TextButton(onClick = { result = null }) {
          Text(stringResource(CommonR.string.ok))
        }
      },
    )
  }
  return { pick.launch(importMimeTypes) }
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
  }.joinToString(separator = "\n")
}
