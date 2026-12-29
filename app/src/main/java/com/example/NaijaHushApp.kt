package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.BlockRuleRepository
import com.example.data.UnknownCallerLogRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NaijaHushApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: BlockRuleRepository by lazy { BlockRuleRepository(database.blockRuleDao()) }
    val unknownCallerLogRepository: UnknownCallerLogRepository by lazy {
        UnknownCallerLogRepository(database.unknownCallerLogDao())
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureDefaultsSeeded()
        }
    }
}
