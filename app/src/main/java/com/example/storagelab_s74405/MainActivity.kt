
package com.example.storagelab_s74405

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Open Task 2
        findViewById<Button>(R.id.btnTask2).setOnClickListener {
            startActivity(Intent(this, Task2Activity::class.java))
        }

        // Open Task 3
        findViewById<Button>(R.id.btnTask3).setOnClickListener {
            startActivity(Intent(this, Task3Activity::class.java))
        }

        // Open Task 4
        findViewById<Button>(R.id.btnTask4).setOnClickListener {
            startActivity(Intent(this, Task4Activity::class.java))
        }

        // Open Task 5
        findViewById<Button>(R.id.btnTask5).setOnClickListener {
            startActivity(Intent(this, Task5Activity::class.java))
        }

        // Open Task 6
        findViewById<Button>(R.id.btnTask6).setOnClickListener {
            startActivity(Intent(this, Task6Activity::class.java))
        }

        // Open Task 7
        findViewById<Button>(R.id.btnTask7).setOnClickListener {
            startActivity(Intent(this, Task7Activity::class.java))
        }

        // Open Task 8
        findViewById<Button>(R.id.btnTask8).setOnClickListener {
            startActivity(Intent(this, Task8Activity::class.java))
        }

        // Open Task 9
        findViewById<Button>(R.id.btnTask9).setOnClickListener {
            startActivity(Intent(this, Task9Activity::class.java))
        }

        // Open Task 10
        findViewById<Button>(R.id.btnTask10).setOnClickListener {
            startActivity(Intent(this, Task10Activity::class.java))
        }

        // Open Task 11
        findViewById<Button>(R.id.btnTask11).setOnClickListener {
            startActivity(Intent(this, Task11Activity::class.java))
        }
    }
}
