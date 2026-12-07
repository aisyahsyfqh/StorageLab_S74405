package com.example.storagelab_s74405

import android.content.ContentValues
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.DbHelper
import com.example.storagelab_s74405.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding

    private val helper by lazy {
        DbHelper(this)
    }

    private val db by lazy {
        helper.writableDatabase
    }

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
        Log.d("LAB", message)
    }

    private fun getStudentList() {

        b.tvOutput.text = "Student Directory\n"

        db.rawQuery(
            "SELECT id, name, email FROM students ORDER BY id",
            null
        ).use { cursor ->

            show("--- ${cursor.count} students ---")

            while (cursor.moveToNext()) {

                val id = cursor.getInt(0)
                val name = cursor.getString(1)
                val email = cursor.getString(2)

                show("$id | $name | $email")
            }
        }

        db.rawQuery(
            "SELECT COUNT(*) FROM students",
            null
        ).use { cursor ->

            if (cursor.moveToFirst()) {
                show("Total students: ${cursor.getInt(0)}")
            }
        }
    }

    private fun isValidStudent(name: String, email: String): Boolean {

        if (name.isBlank()) {
            show("Error: Name cannot be blank")
            return false
        }

        if (!email.contains("@")) {
            show("Error: Email must contain @")
            return false
        }

        return true
    }

    private fun emailExists(email: String, excludeId: String? = null): Boolean {

        val query: String
        val args: Array<String>

        if (excludeId == null) {
            query = "SELECT id FROM students WHERE email = ?"
            args = arrayOf(email)
        } else {
            query = "SELECT id FROM students WHERE email = ? AND id != ?"
            args = arrayOf(email, excludeId)
        }

        db.rawQuery(query, args).use { cursor ->
            return cursor.count > 0
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Step 3: Insert using ContentValues
        b.btnInsert.setOnClickListener {

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (!isValidStudent(name, email)) {
                return@setOnClickListener
            }

            if (emailExists(email)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }

            val rowId = db.insert("students", null, cv)

            if (rowId == -1L) {
                show("Insert failed")
            } else {
                show("New row, id = $rowId")
            }

            getStudentList()
        }

        // Step 4: Read student records
        b.btnList.setOnClickListener {
            getStudentList()
        }

        // Step 5: Update email using ContentValues
        b.btnUpdate.setOnClickListener {

            val id = b.etId.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id.isBlank()) {
                show("Error: Enter student ID")
                return@setOnClickListener
            }

            if (!email.contains("@")) {
                show("Error: Email must contain @")
                return@setOnClickListener
            }

            if (emailExists(email, id)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("email", email)
            }

            val rows = db.update(
                "students",
                cv,
                "id = ?",
                arrayOf(id)
            )

            show("$rows rows updated")
            getStudentList()
        }

        // Step 5: Delete with confirmation
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString().trim()

            if (id.isBlank()) {
                show("Error: Enter student ID")
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete student ID $id?")
                .setPositiveButton("Yes") { _, _ ->

                    val rows = db.delete(
                        "students",
                        "id = ?",
                        arrayOf(id)
                    )

                    show("$rows rows deleted")
                    getStudentList()
                }
                .setNegativeButton("No", null)
                .show()
        }

        // Investigation 3: Unsafe SQL Search
        b.btnSearchUnsafe.setOnClickListener {

            val query = b.etName.text.toString()

            try {
                db.rawQuery(
                    "SELECT id, name FROM students WHERE name = '$query'",
                    null
                ).use { cursor ->

                    show("[unsafe] ${cursor.count} results")
                }

            } catch (e: SQLiteException) {
                show("Unsafe search error: ${e.message}")
            }
        }

        // Investigation 3: Safe SQL Search
        b.btnSearchSafe.setOnClickListener {

            val query = b.etName.text.toString()

            db.rawQuery(
                "SELECT id, name FROM students WHERE name = ?",
                arrayOf(query)
            ).use { cursor ->

                show("[safe] ${cursor.count} results")
            }
        }

        // Modification B: Replace using db.replace()
        b.btnReplace.setOnClickListener {

            val id = b.etId.text.toString().trim()
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id.isBlank()) {
                show("Error: Enter existing student ID")
                return@setOnClickListener
            }

            if (!isValidStudent(name, email)) {
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("id", id.toIntOrNull() ?: return@setOnClickListener)
                put("name", name)
                put("email", email)
            }

            val rowId = db.replace("students", null, cv)

            if (rowId == -1L) {
                show("Replace failed")
            } else {
                show("Replace successful, row id = $rowId")
            }

            getStudentList()
        }

        // Modification C: Update using execSQL
        b.btnExecUpdate.setOnClickListener {

            val id = b.etId.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id.isBlank()) {
                show("Error: Enter student ID")
                return@setOnClickListener
            }

            if (!email.contains("@")) {
                show("Error: Email must contain @")
                return@setOnClickListener
            }

            if (emailExists(email, id)) {
                show("Error: Email already exists")
                return@setOnClickListener
            }

            db.execSQL(
                "UPDATE students SET email = ? WHERE id = ?",
                arrayOf(email, id)
            )

            show("Update executed using execSQL")
            getStudentList()
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}