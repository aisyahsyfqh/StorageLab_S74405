package com.example.storagelab_s74405

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.DbHelper
import com.example.storagelab_s74405.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding

    private val helper by lazy {
        DbHelper(this)
    }

    private val db by lazy {
        helper.writableDatabase
    }

    // Display output
    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    // Prepare four students if database is empty
    private fun seedIfEmpty() {

        val empty = db.rawQuery(
            "SELECT COUNT(*) FROM students",
            null
        ).use {
            it.moveToFirst() && it.getInt(0) == 0
        }

        if (!empty) return

        listOf(
            "Bart" to "bart@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Lisa" to "lisa@fox.com",
            "Ralph" to "ralph@fox.com"
        ).forEach { (name, email) ->

            db.insert(
                "students",
                null,
                android.content.ContentValues().apply {
                    put("name", name)
                    put("email", email)
                }
            )
        }

        show("4 sample students inserted")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        // Step 2: Standard Cursor Loop
        b.btnLoop.setOnClickListener {

            b.tvOutput.text = "Standard Cursor Loop\n"

            val cursor = db.rawQuery(
                "SELECT id, email FROM students",
                null
            )

            cursor.use {

                if (it.moveToFirst()) {

                    do {
                        val id = it.getInt(
                            it.getColumnIndexOrThrow("id")
                        )

                        val email = it.getString(
                            it.getColumnIndexOrThrow("email")
                        )

                        show("$id: $email")

                    } while (it.moveToNext())

                } else {
                    show("No rows")
                }
            }
        }

        // Step 3: Trace Cursor Position
        b.btnTrace.setOnClickListener {

            b.tvOutput.text = "Cursor Position Trace\n"

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                show(
                    "count=${c.count} pos=${c.position} " +
                            "beforeFirst=${c.isBeforeFirst}"
                )

                show(
                    "moveToFirst=${c.moveToFirst()} " +
                            "pos=${c.position} isFirst=${c.isFirst}"
                )

                show(
                    "moveToLast=${c.moveToLast()} " +
                            "pos=${c.position} isLast=${c.isLast}"
                )

                show(
                    "moveToPosition(2)=" +
                            "${c.moveToPosition(2)} " +
                            "email=${c.getString(1)}"
                )

                show(
                    "moveToPosition(99)=" +
                            "${c.moveToPosition(99)} " +
                            "pos=${c.position}"
                )

                show(
                    "column 0 name = ${c.getColumnName(0)}"
                )
            }
        }

        // Step 4: Deliberately Cause Cursor Errors
        b.btnCrash.setOnClickListener {

            b.tvOutput.text = "Cursor Error Testing\n"

            db.rawQuery(
                "SELECT id, email FROM students",
                null
            ).use { c ->

                try {
                    show(c.getString(1))

                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }

                try {
                    c.getColumnIndexOrThrow("nama")

                } catch (e: Exception) {
                    show(
                        "${e.javaClass.simpleName}: ${e.message}"
                    )
                }
            }
        }

        // Modification A: query() without full SQL
        b.btnQuery.setOnClickListener {

            b.tvOutput.text = "Query Modification\n"

            db.query(
                "students",
                arrayOf("id", "email"),
                "name LIKE ?",
                arrayOf("L%"),
                null,
                null,
                "id DESC"
            ).use { c ->

                show("Results: ${c.count}")

                while (c.moveToNext()) {

                    show(
                        "${c.getInt(0)}: ${c.getString(1)}"
                    )
                }
            }
        }

        // Modification B: Move Cursor Backwards
        b.btnReverse.setOnClickListener {

            b.tvOutput.text = "Reverse Cursor Order\n"

            db.rawQuery(
                "SELECT id, email FROM students ORDER BY id",
                null
            ).use { c ->

                if (c.moveToLast()) {

                    do {
                        show(
                            "${c.getInt(0)}: ${c.getString(1)}"
                        )

                    } while (c.moveToPrevious())

                } else {
                    show("No rows")
                }
            }
        }

        // Modification C: Empty Result
        b.btnEmpty.setOnClickListener {

            b.tvOutput.text = "Empty Result Testing\n"

            db.rawQuery(
                "SELECT id, email FROM students WHERE name LIKE ?",
                arrayOf("Z%")
            ).use { c ->

                show("Count = ${c.count}")

                val result = c.moveToFirst()

                show("moveToFirst = $result")

                if (!result) {
                    show("No rows found")
                }
            }
        }

        // Make Phase: Search and display Student objects in ListView
        b.btnSearch.setOnClickListener {

            b.tvOutput.text = "Student Search\n"

            val term = b.etSearch.text.toString().trim()

            val students = helper.search(term)

            val studentNames = students.map { student ->
                "${student.name} (${student.email})"
            }

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                studentNames
            )

            b.lvStudents.adapter = adapter

            show("Total results: ${students.size}")

            if (students.isEmpty()) {
                show("No results")
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}