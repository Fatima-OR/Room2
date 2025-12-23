package com.example.room2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.room2.data.Task
import com.example.room2.data.TaskDatabase
import com.example.room2.data.TaskRepository
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    val allTasks: LiveData<List<Task>>
    
    // For filtering
    private val _filterStatus = MutableLiveData<Boolean?>(null) // null = all, true = completed, false = incomplete
    
    val tasks: LiveData<List<Task>>

    init {
        val taskDao = TaskDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        allTasks = repository.allTasks
        
        // Dynamic filtering based on _filterStatus
        tasks = _filterStatus.switchMap { status ->
            when (status) {
                null -> repository.allTasks
                false -> repository.incompleteTasks // Using the specific requested query for incomplete tasks
                true -> repository.getTasksByStatus(true)
            }
        }
    }

    fun insert(task: Task) = viewModelScope.launch {
        repository.insert(task)
    }

    fun update(task: Task) = viewModelScope.launch {
        repository.update(task)
    }

    fun delete(task: Task) = viewModelScope.launch {
        repository.delete(task)
    }
    
    fun setFilter(isCompleted: Boolean?) {
        _filterStatus.value = isCompleted
    }
}
