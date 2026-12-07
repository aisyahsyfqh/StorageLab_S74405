package com.example.storagelab_s74405

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Write button - Modification A
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n").toByteArray()
                )
            }

            show("Written: $text")
        }

        // Read button - Modification B
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1

                    br.forEachLine {
                        show("${n++}. $it")
                    }
                }

            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // Info button
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // Cache button
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt")
                .writeText("temporary data")

            show("Written to cacheDir")
        }

        // External button
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED
            ) {

                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt")
                        .writeText("external app-specific data")

                    show("Written to: ${dir.absolutePath}")
                } else {
                    show("External directory unavailable")
                }

            } else {
                show("External storage is not available")
            }
        }


        b.btnRaw.setOnClickListener {
            show("Reading raw file...")

            try {
                Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                    while (sc.hasNextLine()) {
                        show(sc.nextLine())
                    }
                }
            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }
    }
}