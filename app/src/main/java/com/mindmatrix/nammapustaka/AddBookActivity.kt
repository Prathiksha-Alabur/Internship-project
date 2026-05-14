package com.mindmatrix.nammapustaka

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.mindmatrix.nammapustaka.data.LibraryRepository
import java.io.File

class AddBookActivity : AppCompatActivity() {

    private lateinit var repository: LibraryRepository
    private lateinit var coverPreview: ImageView
    private lateinit var cameraPreview: PreviewView
    private lateinit var cameraStatusText: TextView

    private var imageCapture: ImageCapture? = null
    private var capturedCoverUri: Uri? = null

    private val cameraPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                startCameraPreview()
            } else {

                cameraStatusText.text =
                    "Camera permission denied."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        repository = LibraryRepository(this)

        coverPreview = findViewById(R.id.coverPreview)
        cameraPreview = findViewById(R.id.cameraPreview)
        cameraStatusText = findViewById(R.id.cameraStatusText)

        // Removed green placeholder image
        coverPreview.setImageDrawable(null)

        findViewById<Button>(R.id.captureCoverButton).setOnClickListener {
            captureCover()
        }

        findViewById<Button>(R.id.saveBookButton).setOnClickListener {
            saveBook()
        }

        requestCameraOrOpen()
    }

    private fun requestCameraOrOpen() {

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            startCameraPreview()

        } else {

            cameraPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    private fun startCameraPreview() {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            try {

                val cameraProvider =
                    cameraProviderFuture.get()

                val preview =
                    Preview.Builder().build().also {

                        it.setSurfaceProvider(
                            cameraPreview.surfaceProvider
                        )
                    }

                imageCapture =
                    ImageCapture.Builder().build()

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )

                cameraStatusText.text =
                    "Camera ready. Tap Capture Cover."

            } catch (error: Exception) {

                cameraStatusText.text =
                    "Camera preview unavailable."
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureCover() {

        val capture = imageCapture

        if (capture == null) {

            Toast.makeText(
                this,
                "Camera not ready.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val coverDir =
            File(cacheDir, "book_covers").apply {
                mkdirs()
            }

        val coverFile =
            File(
                coverDir,
                "cover-${System.currentTimeMillis()}.jpg"
            )

        val outputOptions =
            ImageCapture.OutputFileOptions
                .Builder(coverFile)
                .build()

        capture.takePicture(

            outputOptions,

            ContextCompat.getMainExecutor(this),

            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults:
                    ImageCapture.OutputFileResults
                ) {

                    capturedCoverUri =
                        Uri.fromFile(coverFile)

                    coverPreview.setImageURI(
                        capturedCoverUri
                    )

                    cameraStatusText.text =
                        "Cover captured successfully."
                }

                override fun onError(
                    exception: ImageCaptureException
                ) {

                    Toast.makeText(
                        this@AddBookActivity,
                        "Capture failed.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun saveBook() {

        val title =
            textFrom(R.id.titleEditText)

        val author =
            textFrom(R.id.authorEditText)

        val category =
            textFrom(R.id.categoryEditText)

        val kannadaSummary =
            textFrom(R.id.kannadaSummaryEditText)

        val englishSummary =
            textFrom(R.id.englishSummaryEditText)

        if (
            title.isBlank() ||
            author.isBlank() ||
            kannadaSummary.isBlank() ||
            englishSummary.isBlank()
        ) {

            Toast.makeText(
                this,
                "Please fill all fields.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        repository.addBook(
            title = title,
            author = author,
            category = category.ifBlank { "New" },
            englishSummary = englishSummary,
            kannadaSummary = kannadaSummary,
            coverUri = capturedCoverUri?.toString()
        )

        Toast.makeText(
            this,
            "Book added successfully.",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }

    private fun textFrom(id: Int): String {

        return findViewById<EditText>(id)
            .text
            .toString()
            .trim()
    }
}