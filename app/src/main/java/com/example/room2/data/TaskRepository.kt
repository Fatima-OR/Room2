package com.example.room2.data

import androidx.lifecycle.LiveData

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: LiveData<List<Task>> = taskDao.getAllTasks()
    
    // Requirement: "Ajouter des requêtes avec des WHERE (SELECT * FROM tasks WHERE estTerminee = 0)"
    val incompleteTasks: LiveData<List<Task>> = taskDao.getIncompleteTasks()

    fun getTasksByStatus(isCompleted: Boolean): LiveData<List<Task>> {
        return taskDao.getTasksByStatus(isCompleted)
    }

    suspend fun insert(task: Task) {
        taskDao.insert(task)
    }
    
    suspend fun update(task: Task) {
        taskDao.update(task)
    }

    suspend fun delete(task: Task) {
        taskDao.delete(task)
    }
}
