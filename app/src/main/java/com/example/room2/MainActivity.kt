package com.example.room2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.room2.adapter.TaskAdapter
import com.example.room2.data.Task
import com.example.room2.viewmodel.TaskViewModel
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var taskViewModel: TaskViewModel
    private lateinit var adapter: TaskAdapter

    private val addTaskLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val title = data?.getStringExtra(AddEditTaskActivity.EXTRA_TITLE)
            val description = data?.getStringExtra(AddEditTaskActivity.EXTRA_DESCRIPTION)
            val isCompleted = data?.getBooleanExtra(AddEditTaskActivity.EXTRA_COMPLETED, false)

            if (title != null && description != null && isCompleted != null) {
                val task = Task(titre = title, description = description, estTerminee = isCompleted)
                taskViewModel.insert(task)
                Toast.makeText(this, "Tâche enregistrée", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val editTaskLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val id = data?.getIntExtra(AddEditTaskActivity.EXTRA_ID, -1)
            
            if (id != null && id != -1) {
                val title = data?.getStringExtra(AddEditTaskActivity.EXTRA_TITLE)
                val description = data?.getStringExtra(AddEditTaskActivity.EXTRA_DESCRIPTION)
                val isCompleted = data?.getBooleanExtra(AddEditTaskActivity.EXTRA_COMPLETED, false)

                if (title != null && description != null && isCompleted != null) {
                    val task = Task(id = id, titre = title, description = description, estTerminee = isCompleted)
                    taskViewModel.update(task)
                    Toast.makeText(this, "Tâche mise à jour", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "La tâche n'a pas pu être mise à jour", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = TaskAdapter(
            onItemClick = { task ->
                val intent = Intent(this, AddEditTaskActivity::class.java).apply {
                    putExtra(AddEditTaskActivity.EXTRA_ID, task.id)
                    putExtra(AddEditTaskActivity.EXTRA_TITLE, task.titre)
                    putExtra(AddEditTaskActivity.EXTRA_DESCRIPTION, task.description)
                    putExtra(AddEditTaskActivity.EXTRA_COMPLETED, task.estTerminee)
                }
                editTaskLauncher.launch(intent)
            },
            onCheckBoxClick = { task, isChecked ->
                val updatedTask = task.copy(estTerminee = isChecked)
                taskViewModel.update(updatedTask)
            }
        )
        recyclerView.adapter = adapter

        taskViewModel = ViewModelProvider(this)[TaskViewModel::class.java]
        
        // Observers
        taskViewModel.tasks.observe(this) { tasks ->
            adapter.submitList(tasks)
        }

        // Filtering
        val toggleGroup: MaterialButtonToggleGroup = findViewById(R.id.toggleGroup)
        toggleGroup.check(R.id.btnAll)
        
        toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnAll -> taskViewModel.setFilter(null)
                    R.id.btnPending -> taskViewModel.setFilter(false)
                    R.id.btnCompleted -> taskViewModel.setFilter(true)
                }
            }
        }

        val fab: FloatingActionButton = findViewById(R.id.fab)
        fab.setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            addTaskLauncher.launch(intent)
        }
    }
}
