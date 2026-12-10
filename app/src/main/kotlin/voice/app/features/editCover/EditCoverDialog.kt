package voice.app.features.editCover

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.transformations
import coil3.toBitmap
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import voice.app.injection.appComponent
import voice.common.BookId
import voice.strings.R as StringsR

// half of the image cropped still fills the saved cover
private const val CROP_DECODE_SIZE_PX = 2400

@Composable
fun EditCoverDialog(
  bookId: BookId,
  cover: Uri,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var crop: Rect? by remember { mutableStateOf(null) }
  var saving by remember { mutableStateOf(false) }

  fun save(selected: Rect) {
    saving = true
    scope.launch {
      val bitmap = context.imageLoader
        .execute(
          ImageRequest.Builder(context)
            .data(cover)
            .size(CROP_DECODE_SIZE_PX)
            .allowHardware(false)
            .transformations(CropTransformation(selected))
            .build(),
        )
        .image
        ?.toBitmap()
      if (bitmap != null) {
        // leaving the dialog mid-save would leave the book pointing at a deleted cover
        withContext(NonCancellable) {
          appComponent.coverSaver.save(bookId, bitmap)
        }
      }
      onDismiss()
    }
  }

  Surface(
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(StringsR.string.cover),
        style = MaterialTheme.typography.headlineSmall,
      )
      CoverCropper(
        cover = cover,
        onCropChange = { crop = it },
        // shrinks to leave room for the buttons on short screens
        modifier = Modifier
          .weight(1F, fill = false)
          .heightIn(max = 420.dp),
      )
      Row(modifier = Modifier.align(Alignment.End)) {
        TextButton(
          onClick = onDismiss,
          enabled = !saving,
        ) {
          Text(stringResource(StringsR.string.dialog_cancel))
        }
        TextButton(
          onClick = { crop?.let(::save) },
          enabled = crop != null && !saving,
        ) {
          Text(stringResource(StringsR.string.dialog_confirm))
        }
      }
    }
  }
}
