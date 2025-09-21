package com.example.task.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Task(
    @PrimaryKey(autoGenerate = true)
    val taskId: Int,
    val projectId: Int = 1,
    val taskTitle: String = "",
    val taskDetails: String = "",
    val taskPriority: String = " ",
    val isFavorited: Boolean = false
)