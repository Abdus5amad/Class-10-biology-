package com.biosprint.app

import android.app.Application
import com.biosprint.app.data.local.BioSprintDatabase
import com.biosprint.app.data.repository.BioSprintRepository
import com.biosprint.app.monetization.BillingManager
import com.biosprint.app.monetization.ConsentManager

class BioSprintApplication : Application() {
    lateinit var repository: BioSprintRepository
        private set
    lateinit var billingManager: BillingManager
        private set
    lateinit var consentManager: ConsentManager
        private set

    override fun onCreate() {
        super.onCreate()
        val db = BioSprintDatabase(this)
        repository = BioSprintRepository(this, db)
        billingManager = BillingManager(this)
        consentManager = ConsentManager()
        billingManager.startConnection()
    }
}
