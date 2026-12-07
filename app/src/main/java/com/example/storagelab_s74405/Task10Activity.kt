package com.example.storagelab_s74405

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s74405.databinding.ActivityTask10Binding
import kotlinx.coroutines.launch

class Task10Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask10Binding

    private val dao by lazy {
        AppDb.get(this).students()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Automatically display student list using Flow
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dao.all().collect { list ->

                    b.tvOutput.text = if (list.isEmpty()) {
                        "No students found"
                    } else {
                        list.joinToString("\n\n") {
                            "${it.id} | ${it.name} | ${it.email}"
                        }
                    }
                }
            }
        }

        // Insert
        b.btnInsert.setOnClickListener {

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                toast("Please enter name and email")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.insert(
                    Student(
                        name = name,
                        email = email
                    )
                )
                toast("Student inserted")
            }
        }

        // Update
        b.btnUpdate.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (id == null || name.isEmpty() || email.isEmpty()) {
                toast("Enter valid ID, name and email")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.update(
                    Student(
                        id = id,
                        name = name,
                        email = email
                    )
                )
                toast("Update request completed")
            }
        }

        // Delete
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()

            if (id == null) {
                toast("Enter a valid student ID")
                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.delete(
                    Student(
                        id = id,
                        name = "",
                        email = ""
                    )
                )
                toast("Delete request completed")
            }
        }

        // Search
        b.btnSearch.setOnClickListener {

            val term = b.etSearch.text.toString().trim()

            lifecycleScope.launch {
                dao.search(term).collect { list ->

                    b.tvOutput.text = if (list.isEmpty()) {
                        "No results"
                    } else {
                        list.joinToString("\n\n") {
                            "${it.id} | ${it.name} | ${it.email}"
                        }
                    }
                }
            }
        }

        // Investigation 3: Deliberately test main-thread query
        b.btnCountMain.setOnClickListener {

            try {
                val count = dao.countNow()
                toast("Total students: $count")

            } catch (e: Exception) {
                toast("Error: ${e.message}")
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}