package com.example.storagelab_s74405

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import com.example.storagelab_s74405.com.example.storagelab_s74405.Note
import com.example.storagelab_s74405.databinding.ActivityTask11Binding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class Task11Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask11Binding

    private val dao by lazy {
        NotesDb.get(this).noteDao()
    }

    private val searchText = MutableStateFlow("")

    private var currentNotes = listOf<Note>()
    private var selectedNoteId: Int? = null
    private var attachmentPath: String? = null

    private var pendingExportText = ""

    // DataStore keys
    private val displayNameKey =
        stringPreferencesKey("campus_display_name")

    private val darkModeKey =
        booleanPreferencesKey("campus_dark_mode")

    // Photo Picker
    private val pickImage =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->

            if (uri != null) {

                copyToPrivate(uri)

            } else {
                show("No image selected")
            }
        }

    // SAF CreateDocument
    private val createDocument =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri: Uri? ->

            if (uri != null) {
                exportNote(uri)
            } else {
                show("Export cancelled")
            }
        }

    private fun show(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()

        Log.d("CAMPUS_NOTES", message)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask11Binding.inflate(layoutInflater)
        setContentView(b.root)

        setupNotes()
        setupSettings()
        setupImagePicker()
        setupExport()
    }

    // ==========================================
    // M1: ROOM DATABASE
    // ==========================================

    private fun setupNotes() {

        // Automatically update note list using Flow
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                searchText
                    .flatMapLatest { term ->
                        dao.searchNotes(term)
                    }
                    .collect { notes ->

                        currentNotes = notes

                        val displayList = notes.map {
                            "${it.title}\n${it.body}"
                        }

                        b.lvNotes.adapter = ArrayAdapter(
                            this@Task11Activity,
                            android.R.layout.simple_list_item_1,
                            displayList
                        )

                        b.tvNoteCount.text =
                            "Total notes: ${notes.size}"
                    }
            }
        }

        // Live Search
        b.etSearch.doAfterTextChanged { text ->
            searchText.value = text.toString()
        }

        // Select note from ListView
        b.lvNotes.setOnItemClickListener { _, _, position, _ ->

            val note = currentNotes[position]

            selectedNoteId = note.id

            b.etTitle.setText(note.title)
            b.etBody.setText(note.body)

            attachmentPath = note.attachmentPath

            show("Selected: ${note.title}")
        }

        // Add or Update Note
        b.btnSaveNote.setOnClickListener {

            val title = b.etTitle.text.toString().trim()
            val body = b.etBody.text.toString().trim()

            if (title.isEmpty() || body.isEmpty()) {
                show("Please enter title and body")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                withContext(Dispatchers.IO) {

                    val id = selectedNoteId

                    if (id == null) {

                        dao.insert(
                            Note(
                                title = title,
                                body = body,
                                createdAt = System.currentTimeMillis(),
                                attachmentPath = attachmentPath
                            )
                        )

                    } else {

                        dao.update(
                            Note(
                                id = id,
                                title = title,
                                body = body,
                                createdAt = System.currentTimeMillis(),
                                attachmentPath = attachmentPath
                            )
                        )
                    }
                }

                clearNoteForm()
                show("Note saved")
            }
        }

        // Delete Note
        b.btnDeleteNote.setOnClickListener {

            val id = selectedNoteId

            if (id == null) {
                show("Select a note first")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val note = withContext(Dispatchers.IO) {
                    dao.getNoteById(id)
                }

                if (note != null) {

                    withContext(Dispatchers.IO) {

                        dao.delete(note)

                        // Delete attached image if available
                        note.attachmentPath?.let { path ->
                            File(path).delete()
                        }
                    }

                    clearNoteForm()
                    show("Note deleted")

                } else {
                    show("Note not found")
                }
            }
        }

        // Clear form
        b.btnClearNote.setOnClickListener {
            clearNoteForm()
        }
    }

    private fun clearNoteForm() {

        selectedNoteId = null
        attachmentPath = null

        b.etTitle.text.clear()
        b.etBody.text.clear()
    }

    // ==========================================
    // M2: DATASTORE SETTINGS
    // ==========================================

    private fun setupSettings() {

        // Read and restore saved settings
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data.collect { preferences ->

                    val name = preferences[displayNameKey] ?: ""
                    val dark = preferences[darkModeKey] ?: false

                    if (!b.etDisplayName.hasFocus()) {
                        b.etDisplayName.setText(name)
                    }

                    b.swDarkMode.isChecked = dark

                    b.tvSettings.text =
                        "Display name: $name\nDark mode: $dark"
                }
            }
        }

        // Save settings
        b.btnSaveSettings.setOnClickListener {

            val name = b.etDisplayName.text.toString().trim()
            val dark = b.swDarkMode.isChecked

            lifecycleScope.launch {

                dataStore.edit { preferences ->

                    preferences[displayNameKey] = name
                    preferences[darkModeKey] = dark
                }

                show("Settings saved")
            }
        }
    }

    // ==========================================
    // M3: PHOTO PICKER AND PRIVATE FILE STORAGE
    // ==========================================

    private fun setupImagePicker() {

        b.btnPickImage.setOnClickListener {

            pickImage.launch(
                androidx.activity.result.PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
    }

    // Copy selected image into filesDir/attachments
    private fun copyToPrivate(uri: Uri) {

        lifecycleScope.launch {

            try {

                val path = withContext(Dispatchers.IO) {

                    val directory = File(
                        filesDir,
                        "attachments"
                    ).apply {
                        mkdirs()
                    }

                    val outputFile = File(
                        directory,
                        "img_${System.currentTimeMillis()}.jpg"
                    )

                    contentResolver.openInputStream(uri)?.use { input ->

                        outputFile.outputStream().use { output ->
                            input.copyTo(output)
                        }

                    } ?: throw Exception("Cannot open selected image")

                    outputFile.absolutePath
                }

                attachmentPath = path

                b.tvAttachment.text =
                    "Image attached successfully"

                show("Image copied to private storage")

            } catch (e: Exception) {

                show("Image copy failed: ${e.message}")
            }
        }
    }

    // ==========================================
    // M3: SAF EXPORT
    // ==========================================

    private fun setupExport() {

        b.btnExportNote.setOnClickListener {

            val id = selectedNoteId

            if (id == null) {
                show("Select a note to export first")
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val note = withContext(Dispatchers.IO) {
                    dao.getNoteById(id)
                }

                if (note == null) {
                    show("Note not found")
                    return@launch
                }

                pendingExportText = """
                    CampusNotes

                    Title: ${note.title}

                    Body:
                    ${note.body}

                    Created At: ${note.createdAt}

                    Attachment: ${note.attachmentPath ?: "No attachment"}
                """.trimIndent()

                createDocument.launch(
                    "${note.title}.txt"
                )
            }
        }
    }

    private fun exportNote(uri: Uri) {

        lifecycleScope.launch {

            try {

                withContext(Dispatchers.IO) {

                    contentResolver.openOutputStream(uri)?.use { output ->

                        output.write(
                            pendingExportText.toByteArray(Charsets.UTF_8)
                        )

                    } ?: throw Exception("Cannot create output file")
                }

                show("Note exported successfully")

            } catch (e: Exception) {

                show("Export failed: ${e.message}")
            }
        }
    }
}