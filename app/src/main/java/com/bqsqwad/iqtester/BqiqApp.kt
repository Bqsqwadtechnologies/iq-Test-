package com.bqsqwad.iqtester

import android.app.Application
import com.bqsqwad.iqtester.billing.BillingManager
import com.bqsqwad.iqtester.data.Repository

class BqiqApp : Application() {
    lateinit var repo: Repository; private set
    lateinit var billing: BillingManager; private set

    override fun onCreate() {
        super.onCreate()
        repo = Repository(this)
        billing = BillingManager(this).also { it.connect() }
    }
}
