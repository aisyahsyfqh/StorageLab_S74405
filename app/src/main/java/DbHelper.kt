package com.example.storagelab_s74405

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

// Student data class
data class Student(
    val id: Int,
    val name: String,
    val email: String
)

// Database Helper
class DbHelper(ctx: Context) :
    SQLiteOpenHelper(ctx, "school.db", null, 2) {

    // Create database table
    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            "CREATE TABLE students (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "email TEXT, " +
                    "phone TEXT)"
        )

        Log.d("LAB", "onCreate called")
    }

    // Upgrade database
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        Log.d("LAB", "onUpgrade $oldVersion -> $newVersion")

        // Modification A: Upgrade without losing data
        if (oldVersion < 2) {
            db.execSQL(
                "ALTER TABLE students ADD COLUMN phone TEXT"
            )
        }
    }

    // Task 8: Search students and convert Cursor into Student objects
    fun search(term: String): List<Student> {

        val list = mutableListOf<Student>()

        readableDatabase.query(
            "students",
            arrayOf("id", "name", "email"),
            "name LIKE ?",
            arrayOf("%$term%"),
            null,
            null,
            "name ASC"
        ).use { cursor ->

            val iId = cursor.getColumnIndexOrThrow("id")
            val iName = cursor.getColumnIndexOrThrow("name")
            val iEmail = cursor.getColumnIndexOrThrow("email")

            while (cursor.moveToNext()) {

                list.add(
                    Student(
                        cursor.getInt(iId),
                        cursor.getString(iName),
                        cursor.getString(iEmail)
                    )
                )
            }
        }

        return list
    }
}