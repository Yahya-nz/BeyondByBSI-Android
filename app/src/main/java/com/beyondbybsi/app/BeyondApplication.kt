package com.beyondbybsi.app

import android.app.Application
import com.beyondbybsi.app.data.ByondRepository
import com.beyondbybsi.app.data.local.ByondDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BeyondApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val repository = ByondRepository(ByondDatabase.getInstance(this).byondDao())
        ByondServices.repository = repository
        applicationScope.launch {
            repository.seedIfNeeded()
        }
    }
}

object ByondServices {
    lateinit var repository: ByondRepository
        internal set
}
