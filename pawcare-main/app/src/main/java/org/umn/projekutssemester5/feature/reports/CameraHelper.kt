package org.umn.projekutssemester5.feature.reports

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.LifecycleOwner
import java.io.File
import java.io.FileOutputStream

private const val TAG = "CameraHelper"

@Composable
fun CameraPreview(
    imageCapture: ImageCapture,
    lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    torchEnabled: Boolean = false, //fitur flash camera
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        update = { previewView ->
            val context = previewView.context
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val lifecycleOwner = context as? LifecycleOwner ?: return@addListener

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()

                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )

                    // Aktifkan / matikan torch (flash)
                    camera.cameraControl.enableTorch(torchEnabled)
                } catch (e: Exception) {
                    Log.e(TAG, "Camera bind failed", e)
                }
            }, ContextCompat.getMainExecutor(context))
        },
        modifier = modifier
    )
}

/**
 * Mengambil foto menggunakan ImageCapture dan mengembalikan Bitmap
 * yang sudah dikoreksi orientasinya berdasarkan data EXIF.
 *
 *
 *  imageCapture Instance ImageCapture yang sudah di-bind ke camera.
 *  onPhotoCaptured Callback saat foto berhasil diambil (Bitmap).
 *  onError Callback saat terjadi error.
 */
fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onPhotoCaptured: (Bitmap) -> Unit,
    onError: (Exception) -> Unit
) {
    val photoFile = File(
        context.cacheDir,
        "pawcare_photo_${System.currentTimeMillis()}.jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                try {
                    val bitmap = decodePortraitBitmap(photoFile.absolutePath)
                    if (bitmap != null) {
                        onPhotoCaptured(bitmap)
                    } else {
                        onError(Exception("Failed to decode captured photo"))
                    }
                } catch (e: Exception) {
                    onError(e)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "Photo capture failed: ${exception.message}", exception)
                onError(exception)
            }
        }
    )
}

/**
 * Decode file JPEG menjadi Bitmap dengan koreksi rotasi EXIF.
 * Fungsi ini memastikan foto yang dihasilkan selalu portrait/tegak
 * sesuai orientasi asli saat pengambilan foto, mengatasi masalah
 * sensor kamera yang sering menghasilkan gambar miring.
 *
 *
 */
fun decodePortraitBitmap(filePath: String): Bitmap? {
    return try {
        val exif = ExifInterface(filePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val rotationDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val originalBitmap = BitmapFactory.decodeFile(filePath) ?: return null

        if (rotationDegrees == 0f) {
            originalBitmap
        } else {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            val rotatedBitmap = Bitmap.createBitmap(
                originalBitmap,
                0, 0,
                originalBitmap.width,
                originalBitmap.height,
                matrix,
                true
            )
            if (rotatedBitmap != originalBitmap) {
                originalBitmap.recycle()
            }
            rotatedBitmap
        }
    } catch (e: Exception) {
        Log.e(TAG, "decodePortraitBitmap error", e)
        null
    }
}
