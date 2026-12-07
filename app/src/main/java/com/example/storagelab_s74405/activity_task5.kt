package com.example.storagelab_s74405

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab_s74405.databinding.ActivityTask5Binding
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private val fontSizes = listOf("Small", "Medium", "Large")

    private var currentDark = false
    private var currentFontSize = 1
    private var updatingUI = true

    private fun show(message: String) {
        b.tvOutput.append("$message\n")
        Log.d("LAB", message)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Setup font size Spinner
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            fontSizes
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        b.spFontSize.adapter = adapter

        // Observe DataStore using Flow
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .catch { e ->
                        if (e is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw e
                        }
                    }
                    .collect { prefs ->

                        val name = prefs[Keys.NAME] ?: "(none yet)"
                        val age = prefs[Keys.AGE] ?: 0
                        val dark = prefs[Keys.DARK] ?: false
                        val fontSize = prefs[Keys.FONT_SIZE] ?: 1

                        currentDark = dark
                        currentFontSize = fontSize.coerceIn(0, 2)

                        // Update screen with saved values
                        updatingUI = true

                        b.tvLive.text = "Current name: $name"
                        b.etName.setText(
                            if (name == "(none yet)") "" else name
                        )

                        b.etAge.setText(
                            if (age == 0) "" else age.toString()
                        )

                        b.swDark.isChecked = dark
                        b.spFontSize.setSelection(currentFontSize)

                        b.tvLive.textSize = when (currentFontSize) {
                            0 -> 14f
                            1 -> 18f
                            else -> 24f
                        }

                        updatingUI = false

                        Log.d("LAB", "collect: $name")
                    }
            }
        }

        // Save name and age
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            lifecycleScope.launch {

                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }

                show("Saved: $name, $age")
            }
        }

        // Read current value once
        b.btnRead.setOnClickListener {

            lifecycleScope.launch {

                val prefs = dataStore.data.first()

                val name = prefs[Keys.NAME] ?: ""
                val age = prefs[Keys.AGE] ?: 0

                show("Read: $name, $age")
            }
        }

        // Modification A: Dark Mode
        b.swDark.setOnCheckedChangeListener { _, isChecked ->

            if (!updatingUI && isChecked != currentDark) {

                currentDark = isChecked

                lifecycleScope.launch {

                    dataStore.edit { prefs ->
                        prefs[Keys.DARK] = isChecked
                    }

                    if (isChecked) {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_YES
                        )
                    } else {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_NO
                        )
                    }

                    show("Dark mode saved: $isChecked")
                }
            }
        }

        // Make phase: Font Size
        b.spFontSize.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    if (!updatingUI && position != currentFontSize) {

                        currentFontSize = position

                        lifecycleScope.launch {

                            dataStore.edit { prefs ->
                                prefs[Keys.FONT_SIZE] = position
                            }

                            show("Font size saved: ${fontSizes[position]}")
                        }
                    }
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }
    }
}