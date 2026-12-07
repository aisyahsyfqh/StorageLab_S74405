package com.example.storagelab_s74405

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab_s74405.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding

    private var db: SQLiteDatabase? = null

    private fun openDb(): SQLiteDatabase {
        if (db == null || db?.isOpen == false) {
            db = openOrCreateDatabase(
                "import_demo",
                MODE_PRIVATE,
                null
            )
        }
        return db!!
    }

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("TASK9", msg)
    }

    // Import SQL file using Scanner and StringBuilder
    private fun importSql(
        database: SQLiteDatabase,
        resId: Int
    ): Int {

        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->

            while (scan.hasNextLine()) {

                val line = scan.nextLine()

                // Modification C: Ignore blank lines and comments
                if (line.isBlank() || line.trim().startsWith("--")) {
                    continue
                }

                query.append(line).append("\n")

                // Execute when statement ends with semicolon
                if (query.toString().trim().endsWith(";")) {

                    database.execSQL(query.toString())

                    count++

                    query.clear()
                }
            }
        }

        return count
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDb()

        // Import SQL file with transaction
        b.btnImport.setOnClickListener {

            b.tvOutput.text = ""

            val database = openDb()

            database.beginTransaction()

            try {

                val count = importSql(
                    database,
                    R.raw.school_seed
                )

                database.setTransactionSuccessful()

                show("$count statements executed")
                show("Import successful")

            } catch (e: SQLException) {

                show("Import cancelled: ${e.message}")

            } catch (e: Exception) {

                show("Error: ${e.message}")

            } finally {

                database.endTransaction()
            }
        }

        // List courses and lecturers
        b.btnList.setOnClickListener {

            b.tvOutput.text = ""

            val database = openDb()

            try {

                database.rawQuery(
                    "SELECT code, title, credit FROM courses",
                    null
                ).use { c ->

                    show("--- ${c.count} courses ---")

                    while (c.moveToNext()) {

                        show(
                            "${c.getString(0)} | " +
                                    "${c.getString(1)} | " +
                                    "${c.getInt(2)}"
                        )
                    }
                }

                database.rawQuery(
                    "SELECT lecturer_id, lecturer_name FROM lecturers",
                    null
                ).use { c ->

                    show("--- ${c.count} lecturers ---")

                    while (c.moveToNext()) {

                        show(
                            "${c.getInt(0)} | ${c.getString(1)}"
                        )
                    }
                }

            } catch (e: Exception) {

                show("Please import the SQL file first.")
                show(e.message ?: "Unknown error")
            }
        }

        // Reset database and import again
        b.btnReset.setOnClickListener {

            b.tvOutput.text = ""

            db?.close()
            db = null

            deleteDatabase("import_demo")

            show("Database deleted")

            val database = openDb()

            database.beginTransaction()

            try {

                val count = importSql(
                    database,
                    R.raw.school_seed
                )

                database.setTransactionSuccessful()

                show("$count statements executed")
                show("Database reset and import successful")

            } catch (e: Exception) {

                show("Reset failed: ${e.message}")

            } finally {

                database.endTransaction()
            }
        }
    }

    override fun onDestroy() {
        db?.close()
        db = null
        super.onDestroy()
    }
}