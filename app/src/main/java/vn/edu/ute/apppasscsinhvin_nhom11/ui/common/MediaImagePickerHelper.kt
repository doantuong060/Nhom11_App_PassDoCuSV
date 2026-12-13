package vn.edu.ute.apppasscsinhvin_nhom11.ui.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Reusable real Camera + Gallery photo picker helper for both Activities and Fragments.
 * Copies selected/captured photos into internal `filesDir/picked_images/` so saved Room URIs
 * stay readable across restarts without needing runtime permissions or fragile temporary grants.
 */
class MediaImagePickerHelper(
    caller: ActivityResultCaller,
    private val contextProvider: () -> Context?
) {
    private var pendingCallback: ((Uri) -> Unit)? = null
    private var pendingCameraTempFile: File? = null

    private val takePictureLauncher: ActivityResultLauncher<Uri> =
        caller.registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val ctx = contextProvider()
            val tempFile = pendingCameraTempFile
            pendingCameraTempFile = null
            val cb = pendingCallback
            pendingCallback = null
            if (!success || tempFile == null || !tempFile.exists() || tempFile.length() <= 0L) {
                tempFile?.delete()
                return@registerForActivityResult
            }
            if (ctx == null || cb == null) return@registerForActivityResult
            val persisted = persistNormalizedImage(ctx, Uri.fromFile(tempFile))
            tempFile.delete()
            if (persisted != null) {
                cb(persisted)
            } else {
                Toast.makeText(ctx, "Không thể lưu ảnh vừa chụp, vui lòng thử lại.", Toast.LENGTH_SHORT).show()
            }
        }

    private val pickGalleryLauncher: ActivityResultLauncher<String> =
        caller.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            val ctx = contextProvider()
            val cb = pendingCallback
            pendingCallback = null
            if (uri == null || ctx == null || cb == null) return@registerForActivityResult
            val persisted = persistNormalizedImage(ctx, uri)
            if (persisted != null) {
                cb(persisted)
            } else {
                Toast.makeText(ctx, "Không thể đọc ảnh đã chọn từ thư viện.", Toast.LENGTH_SHORT).show()
            }
        }

    fun showChooserDialog(
        title: String = "Chọn ảnh món đồ",
        onPicked: (Uri) -> Unit
    ) {
        val ctx = contextProvider() ?: return
        val options = arrayOf(
            "Chụp ảnh mới bằng Camera",
            "Chọn ảnh từ Thư viện thiết bị"
        )
        AlertDialog.Builder(ctx)
            .setTitle(title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> launchCamera(onPicked)
                    1 -> launchGallery(onPicked)
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    fun launchCamera(onPicked: (Uri) -> Unit) {
        val ctx = contextProvider() ?: return
        val cacheDir = File(ctx.cacheDir, "camera").apply { mkdirs() }
        val tempFile = File(cacheDir, "cam_${System.currentTimeMillis()}.jpg")
        val contentUri = FileProvider.getUriForFile(
            ctx,
            "${ctx.packageName}.fileprovider",
            tempFile
        )
        pendingCameraTempFile = tempFile
        pendingCallback = onPicked
        try {
            takePictureLauncher.launch(contentUri)
        } catch (_: ActivityNotFoundException) {
            pendingCameraTempFile = null
            pendingCallback = null
            tempFile.delete()
            Toast.makeText(ctx, "Thiết bị chưa hỗ trợ mở Camera.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            pendingCameraTempFile = null
            pendingCallback = null
            tempFile.delete()
            Toast.makeText(ctx, "Không mở được Camera, thử chọn từ thư viện nhé!", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchGallery(onPicked: (Uri) -> Unit) {
        val ctx = contextProvider() ?: return
        pendingCallback = onPicked
        try {
            pickGalleryLauncher.launch("image/*")
        } catch (_: ActivityNotFoundException) {
            pendingCallback = null
            Toast.makeText(ctx, "Không tìm thấy ứng dụng Thư viện ảnh.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun persistNormalizedImage(ctx: Context, sourceUri: Uri): Uri? {
        return try {
            val dir = File(ctx.filesDir, "picked_images").apply { mkdirs() }
            val dest = File(dir, "img_${System.currentTimeMillis()}_${(100..999).random()}.jpg")

            // First decode bounds cleanly so high-res camera shots stay crisp & memory-safe
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }

            if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                var sample = 1
                val maxDim = 1440
                while (boundsOpts.outWidth / sample > maxDim || boundsOpts.outHeight / sample > maxDim) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = ctx.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                }
                if (bmp != null) {
                    FileOutputStream(dest).use { out ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    bmp.recycle()
                    return Uri.fromFile(dest)
                }
            }

            // Fallback raw stream copy (e.g., WebP/HEIC edge formats)
            ctx.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { out ->
                    input.copyTo(out)
                }
            } ?: return null
            if (dest.length() > 0L) Uri.fromFile(dest) else null
        } catch (_: Exception) {
            null
        }
    }
}
