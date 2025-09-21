package com.example.task

import android.app.Application
import com.example.task.data.AppContainer
import com.example.task.data.AppDataContainer

class TaskRangerApplication : Application() {

    /**
     * AppContainer instance used by the rest of classes to obtain dependencies
     */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}
