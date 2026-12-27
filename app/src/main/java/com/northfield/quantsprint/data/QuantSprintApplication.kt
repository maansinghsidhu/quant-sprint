package com.northfield.quantsprint.data

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.northfield.quantsprint.data.ai.AiCoachRepository
import com.northfield.quantsprint.data.billing.BillingManager
import com.northfield.quantsprint.data.local.FermiTreeEntity
import com.northfield.quantsprint.data.local.QuantSprintDatabase
import com.northfield.quantsprint.data.local.UserPreferencesDataStore
import com.northfield.quantsprint.data.remote.CloudSyncRepository
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: QuantSprintDatabase = Room.databaseBuilder(
        appContext,
        QuantSprintDatabase::class.java,
        "quant_sprint.db",
    ).build()

    val preferencesDataStore = UserPreferencesDataStore(appContext)
    val billingManager = BillingManager(appContext, preferencesDataStore)
    val aiCoachRepository = AiCoachRepository(appContext)
    val cloudSyncRepository = CloudSyncRepository(
        context = appContext,
        sprintSessionDao = database.sprintSessionDao(),
        fermiTreeDao = database.fermiTreeDao(),
        preferencesDataStore = preferencesDataStore,
    )

    suspend fun seedInitialFermiTemplatesIfEmpty() {
        val existing = database.fermiTreeDao().getAll()
        if (existing.isEmpty()) {
            val defaults = FermiTreeEvaluator.builtInTemplates()
            database.fermiTreeDao().upsertAll(defaults.map { FermiTreeEntity.fromDomain(it) })
        }
    }
}

class QuantSprintApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.billingManager.connectAndReconcile()
        container.cloudSyncRepository.refreshAuthState()
        appScope.launch {
            container.seedInitialFermiTemplatesIfEmpty()
        }
    }
}
