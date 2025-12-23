package com.example.room2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class AddEditTaskActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "com.example.room2.EXTRA_ID"
        const val EXTRA_TITLE = "com.example.room2.EXTRA_TITLE"
        const val EXTRA_DESCRIPTION = "com.example.room2.EXTRA_DESCRIPTION"
        const val EXTRA_COMPLETED = "com.example.room2.EXTRA_COMPLETED"
    }

    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var cbCompleted: CheckBox
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_task)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        cbCompleted = findViewById(R.id.cbCompletedAdd)
        btnSave = findViewById(R.id.btnSave)

        supportActionBar?.setHomeAsUpIndicator(android.R.drawable.ic_menu_close_clear_cancel)

        if (intent.hasExtra(EXTRA_ID)) {
            title = "Modifier Tâche"
            etTitle.setText(intent.getStringExtra(EXTRA_TITLE))
            etDescription.setText(intent.getStringExtra(EXTRA_DESCRIPTION))
            cbCompleted.isChecked = intent.getBooleanExtra(EXTRA_COMPLETED, false)
        } else {
            title = "Ajouter Tâche"
        }

        btnSave.setOnClickListener {
            saveTask()
        }
    }

    private fun saveTask() {
        val title = etTitle.text.toString()
        val description = etDescription.text.toString()
        val isCompleted = cbCompleted.isChecked

        if (title.trim().isEmpty() || description.trim().isEmpty()) {
            Toast.makeText(this, "Veuillez remplir le titre et la description", Toast.LENGTH_SHORT).show()
            return
        }

        val data = Intent().apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_DESCRIPTION, description)
            putExtra(EXTRA_COMPLETED, isCompleted)

            val id = intent.getIntExtra(EXTRA_ID, -1)
            if (id != -1) {
                putExtra(EXTRA_ID, id)
            }
        }

        setResult(RESULT_OK, data)
        finish()
    }
}
