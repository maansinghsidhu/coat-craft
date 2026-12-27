package com.northfield.coatcraft

import android.app.Application
import com.northfield.coatcraft.data.ai.GeminiPaintAdvisor
import com.northfield.coatcraft.data.billing.CoatCraftBillingManager
import com.northfield.coatcraft.data.cloud.CloudSyncRepository
import com.northfield.coatcraft.data.preferences.CoatCraftPreferences
import com.northfield.coatcraft.data.repository.CoatCraftRepository

class CoatCraftApplication : Application() {
    val preferences: CoatCraftPreferences by lazy { CoatCraftPreferences(this) }
    val repository: CoatCraftRepository by lazy { CoatCraftRepository(this, preferences) }
    val billingManager: CoatCraftBillingManager by lazy { CoatCraftBillingManager(this) }
    val aiAdvisor: GeminiPaintAdvisor by lazy { GeminiPaintAdvisor(this) }
    val cloudSync: CloudSyncRepository by lazy { CloudSyncRepository(this) }

    override fun onCreate() {
        super.onCreate()
        billingManager.connectAndRefresh()
    }
}
