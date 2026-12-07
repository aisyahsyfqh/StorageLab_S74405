package com.example.storagelab_s74405

import android.Manifest
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // PHOTO PICKER
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // SAF: CREATE DOCUMENT
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write(
                    """{"receipt":"001","total":"RM25.00"}""".toByteArray()
                )
            }
            show("Saved: $it")
        }
    }

    // SAF: OPEN DOCUMENT
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { reader ->
                    reader.readText()
                }

            show(text ?: "Could not be read")
        }
    }

    // REQUEST PERMISSION
    private val askPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        show("READ_MEDIA_IMAGES granted = $granted")
        listImages()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // PHOTO PICKER
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // SAVE DOCUMENT
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("data.json")
        }

        // OPEN DOCUMENT
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // SAVE TO GALLERY
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // LIST IMAGES
        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        // REQUEST PERMISSION
        b.btnPermission.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 33) {
                askPerm.launch(
                    Manifest.permission.READ_MEDIA_IMAGES
                )
            } else {
                show("This permission test requires Android 13 or higher")
            }
        }
    }

    // MEDIASTORE: SAVE IMAGE
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400,
            400,
            Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )

            put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/png"
            )

            // Modification C: Downloads
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS
            )

            put(
                MediaStore.Images.Media.IS_PENDING,
                1
            )
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        try {
            contentResolver.openOutputStream(uri)?.use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }

            values.clear()
            values.put(
                MediaStore.Images.Media.IS_PENDING,
                0
            )

            contentResolver.update(uri, values, null, null)

            show("Saved: $uri")

        } catch (e: Exception) {
            show("Error: ${e.message}")
        }
    }

    // MEDIASTORE: LIST IMAGES
    private fun listImages() {

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->

            show("Visible images: ${cursor.count}")

            val nameIndex = cursor.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var n = 0

            while (cursor.moveToNext() && n < 5) {
                show(" - ${cursor.getString(nameIndex)}")
                n++
            }
        }
    }
}
