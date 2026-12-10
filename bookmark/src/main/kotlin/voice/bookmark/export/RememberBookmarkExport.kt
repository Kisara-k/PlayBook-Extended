package voice.bookmark.export

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import voice.common.BookId
import voice.common.rootComponentAs
import voice.logging.core.Logger
import voice.strings.R as StringsR

/**
 * Lets the user pick a file type and a place, then saves the bookmarks there.
 *
 * @param bookId the book to export, or null for the whole library
 * @return call this to start
 */
@Composable
fun rememberBookmarkExport(bookId: BookId?): () -> Unit {
  val context = LocalContext.current
  val exporter = remember { rootComponentAs<BookmarkExportComponent>().bookmarkExporter }
  // not bound to the screen, so leaving it does not cut the file short
  val scope = remember { MainScope() }
  var choosingFormatFor by remember { mutableStateOf<List<BookBookmarks>?>(null) }

  fun save(
    format: BookmarkFormat,
    target: Uri?,
  ) {
    if (target == null) return
    scope.launch {
      val message = try {
        val count = exporter.export(bookId, format, target)
        context.resources.getQuantityString(StringsR.plurals.bookmark_export_done, count, count)
      } catch (e: Exception) {
        Logger.e(e, "Could not export the bookmarks")
        context.getString(StringsR.string.bookmark_export_failed)
      }
      context.toast(message)
    }
  }

  val saveText = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument(BookmarkFormat.Text.mimeType),
  ) { save(BookmarkFormat.Text, it) }
  val saveCsv = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument(BookmarkFormat.Csv.mimeType),
  ) { save(BookmarkFormat.Csv, it) }

  choosingFormatFor?.let { books ->
    FormatDialog(
      onDismiss = { choosingFormatFor = null },
      onChoose = { format ->
        choosingFormatFor = null
        val fileName = bookmarkFileName(books.first().title.takeIf { bookId != null }, format)
        val launcher = when (format) {
          BookmarkFormat.Text -> saveText
          BookmarkFormat.Csv -> saveCsv
        }
        launcher.launch(fileName)
      },
    )
  }

  return {
    scope.launch {
      val books = exporter.load(bookId)
      if (books.isEmpty()) {
        context.toast(context.getString(StringsR.string.bookmark_export_none))
      } else {
        choosingFormatFor = books
      }
    }
  }
}

private fun Context.toast(message: String) {
  Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

@Composable
private fun FormatDialog(
  onDismiss: () -> Unit,
  onChoose: (BookmarkFormat) -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {},
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(StringsR.string.dialog_cancel))
      }
    },
    title = { Text(stringResource(StringsR.string.bookmark_export)) },
    text = {
      Column {
        FormatRow(
          icon = Icons.Rounded.Description,
          title = stringResource(StringsR.string.bookmark_export_text),
          onClick = { onChoose(BookmarkFormat.Text) },
        )
        FormatRow(
          icon = Icons.Rounded.TableChart,
          title = stringResource(StringsR.string.bookmark_export_csv),
          onClick = { onChoose(BookmarkFormat.Csv) },
        )
      }
    },
  )
}

@Composable
private fun FormatRow(
  icon: ImageVector,
  title: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(role = Role.Button, onClick = onClick)
      .heightIn(min = 56.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(imageVector = icon, contentDescription = null)
    Text(
      modifier = Modifier.padding(start = 16.dp),
      text = title,
      style = MaterialTheme.typography.bodyLarge,
    )
  }
}
