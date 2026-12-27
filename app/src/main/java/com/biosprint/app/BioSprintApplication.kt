package com.biosprint.app

import android.app.Application
import com.biosprint.app.data.local.BioSprintDatabase
import com.biosprint.app.data.repository.BioSprintRepository

class BioSprintApplication : Application() {
    lateinit var repository: BioSprintRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = BioSprintDatabase(this)
        repository = BioSprintRepository(this, db)
    }
}
