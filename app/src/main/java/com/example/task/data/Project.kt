package com.example.task.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity
data class Project(
    @PrimaryKey(autoGenerate = true) val projectId: Int = 0,
    @ColumnInfo(name = "created_at") var createdAt: Long = 1,
    val projectName: String = "Tasks",
    val isDefault: Boolean = false
)

data class ProjectWithTasks(
    @Embedded val project: Project,
    @Relation(
        parentColumn = "projectId",
        entityColumn = "projectId"
    )
    val tasks: List<Task>
)