package com.example.storagelab_s74405

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab_s74405.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private val screenPrefs by lazy {
        getPreferences(Context.MODE_PRIVATE)
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // MAKE PHASE: Remember Me and opening counter
        val savedUsername = prefs.getString("username", "")
        b.etName.setText(savedUsername)

        val count = prefs.getInt("open_count", 0) + 1
        prefs.edit().putInt("open_count", count).apply()

        show("Screen opened: $count times")

        // SAVE BUTTON: apply()
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .putBoolean("dark", true)
                .apply()

            // Remember Me
            if (b.cbRemember.isChecked) {
                prefs.edit()
                    .putString("username", name)
                    .apply()
                show("Username remembered")
            } else {
                prefs.edit()
                    .remove("username")
                    .apply()
                show("Username not remembered")
            }

            show("Saved (apply): $name, $age")
        }

        // COMMIT BUTTON
        b.btnCommit.setOnClickListener {

            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("commit succeeded = $ok")
        }

        // LOAD BUTTON
        b.btnLoad.setOnClickListener {

            try {
                val name = prefs.getString("name", "")
                val age = prefs.getInt("age", 0)
                val dark = prefs.getBoolean("dark", false)

                show("Loaded: name=$name, age=$age")
                show("dark = $dark")

                // Display all keys and values
                prefs.all.forEach { (k, v) ->
                    show("$k = $v (${v?.javaClass?.simpleName})")
                }

                show("Open count = ${prefs.getInt("open_count", 0)}")

            } catch (e: ClassCastException) {
                show("Wrong data type: ${e.message}")
            }
        }

        // MODIFICATION A: REMOVE AGE
        b.btnRemoveAge.setOnClickListener {

            prefs.edit()
                .remove("age")
                .apply()

            show("Age key removed")
        }

        // CLEAR BUTTON
        b.btnClear.setOnClickListener {

            prefs.edit()
                .clear()
                .apply()

            show("All app_prefs data cleared")
        }

        // MODIFICATION B: getPreferences()
        screenPrefs.edit()
            .putString("screen_data", "Task 4")
            .apply()

        show("getPreferences file updated")

        // MODIFICATION C: WRONG DATA TYPE
        b.btnWrongType.setOnClickListener {

            prefs.edit()
                .putString("age", "25")
                .apply()

            try {
                val age = prefs.getInt("age", 0)
                show("Age = $age")
            } catch (e: ClassCastException) {
                show("ClassCastException: ${e.message}")
            }
        }

        // MODIFICATION D: KTX edit { }
        b.btnKtx.setOnClickListener {

            val name = b.etName.text.toString()

            prefs.edit {
                putString("name", name)
            }

            show("Saved using KTX edit: $name")
        }
    }
}
