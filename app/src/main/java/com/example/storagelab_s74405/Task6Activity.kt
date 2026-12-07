package com.example.storagelab_s74405

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private var db: SQLiteDatabase? = null

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
        Log.d("LAB", message)
    }

    private fun openDatabase() {
        if (db == null || db?.isOpen == false) {
            db = openOrCreateDatabase("school", MODE_PRIVATE, null)
            show("Database opened")
        }
    }

    private fun createStudentsTable() {
        openDatabase()

        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, email TEXT)"
        )

        show("Table students is ready")
    }

    private fun insertStudents() {
        openDatabase()
        createStudentsTable()

        db?.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Bart', 'bart@fox.com')"
        )

        db?.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Milhouse', 'milhouse@fox.com')"
        )

        db?.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Lisa', 'lisa@fox.com')"
        )

        db?.execSQL(
            "INSERT INTO students (name, email) " +
                    "VALUES ('Ralph', 'ralph@fox.com')"
        )

        show("4 rows inserted")
    }

    private fun countStudents() {
        if (db == null || db?.isOpen == false) {
            show("Database is not open. Create the database first.")
            return
        }

        try {
            db?.rawQuery(
                "SELECT COUNT(*) FROM students",
                null
            )?.use { cursor ->

                if (cursor.moveToFirst()) {
                    show("Row count: ${cursor.getInt(0)}")
                }
            }
        } catch (e: SQLiteException) {
            show("SQLite Error: ${e.message}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDatabase()

        // Step 2: Create table
        b.btnCreate.setOnClickListener {
            try {
                createStudentsTable()
            } catch (e: SQLiteException) {
                show("Error: ${e.message}")
            }
        }

        // Step 3: Insert four student records
        b.btnInsert.setOnClickListener {
            try {
                insertStudents()
            } catch (e: SQLiteException) {
                show("Insert error: ${e.message}")
            }
        }

        // Step 4: Count rows using rawQuery
        b.btnCount.setOnClickListener {
            countStudents()
        }

        // Modification A: Broken SQL
        b.btnBad.setOnClickListener {
            try {
                openDatabase()

                db?.execSQL(
                    "CREAT TABLE x (id INTEGER)"
                )

                show("SQL executed")
            } catch (e: SQLiteException) {
                show("SQLiteException: ${e.message}")
            }
        }

        // Modification B: Transaction
        b.btnTransaction.setOnClickListener {
            openDatabase()
            createStudentsTable()

            val database = db ?: return@setOnClickListener

            database.beginTransaction()

            try {
                database.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Bart', 'bart@fox.com')"
                )

                database.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Milhouse', 'milhouse@fox.com')"
                )

                // Invalid SQL as the third statement
                database.execSQL(
                    "INSRT INTO students (name, email) " +
                            "VALUES ('Lisa', 'lisa@fox.com')"
                )

                database.execSQL(
                    "INSERT INTO students (name, email) " +
                            "VALUES ('Ralph', 'ralph@fox.com')"
                )

                database.setTransactionSuccessful()

            } catch (e: SQLiteException) {
                show("Transaction error: ${e.message}")

            } finally {
                database.endTransaction()
                show("Transaction ended")
            }

            countStudents()
        }

        // Make phase: Courses table
        b.btnCourses.setOnClickListener {
            try {
                openDatabase()

                db?.execSQL(
                    "CREATE TABLE IF NOT EXISTS courses (" +
                            "code TEXT PRIMARY KEY, " +
                            "title TEXT, " +
                            "credit INTEGER)"
                )

                // Insert three courses only if table is empty
                db?.rawQuery(
                    "SELECT COUNT(*) FROM courses",
                    null
                )?.use { cursor ->

                    if (cursor.moveToFirst() && cursor.getInt(0) == 0) {

                        db?.execSQL(
                            "INSERT INTO courses VALUES " +
                                    "('CS101', 'Programming', 3)"
                        )

                        db?.execSQL(
                            "INSERT INTO courses VALUES " +
                                    "('CS102', 'Database', 4)"
                        )

                        db?.execSQL(
                            "INSERT INTO courses VALUES " +
                                    "('CS103', 'Networking', 3)"
                        )

                        show("3 courses inserted")
                    }
                }

                // Count courses with 3 credits using ?
                db?.rawQuery(
                    "SELECT COUNT(*) FROM courses WHERE credit = ?",
                    arrayOf("3")
                )?.use { cursor ->

                    if (cursor.moveToFirst()) {
                        show(
                            "Courses with 3 credits: ${cursor.getInt(0)}"
                        )
                    }
                }

            } catch (e: SQLiteException) {
                show("Courses error: ${e.message}")
            }
        }

        // Modification C: Delete database
        b.btnDrop.setOnClickListener {
            try {
                db?.close()
                db = null

                val deleted = deleteDatabase("school")

                show("Database deleted: $deleted")
                show("Press Create to create a new database.")

            } catch (e: SQLiteException) {
                show("Delete error: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        db?.close()
        db = null
        super.onDestroy()
    }
}