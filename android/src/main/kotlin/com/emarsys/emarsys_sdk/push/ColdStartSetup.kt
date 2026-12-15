package com.emarsys.emarsys_sdk.push

import android.app.Application
import android.content.Context
import android.util.Log
import com.emarsys.Emarsys
import com.emarsys.common.feature.InnerFeature
import com.emarsys.config.ConfigLoader
import com.emarsys.core.feature.FeatureRegistry
import com.emarsys.core.provider.wrapper.WrapperInfoContainer
import com.emarsys.di.isEmarsysComponentSetup
import com.emarsys.emarsys_sdk.di.DefaultDependencyContainer.Companion.EMARSYS_SETUP_CACHE_SHARED_PREFERENCES

internal object ColdStartSetup {
    private const val LOG_TAG = "EmarsysColdStartSetup"
    private const val WRAPPER_INFO = "flutter"

    private val lock = Any()

    fun ensureSetup(context: Context): Boolean = synchronized(lock) {
        try {
            WrapperInfoContainer.wrapperInfo = WRAPPER_INFO
            FeatureRegistry.enableFeature(InnerFeature.APP_EVENT_CACHE)
            if (!isEmarsysComponentSetup()) {
                setupFromCache(context.applicationContext as Application)
            }
            true
        } catch (throwable: Throwable) {
            Log.e(LOG_TAG, "Emarsys setup from cache failed", throwable)
            false
        }
    }

    private fun setupFromCache(application: Application) {
        Emarsys.setup(
            ConfigLoader().loadConfigFromSharedPref(
                application,
                EMARSYS_SETUP_CACHE_SHARED_PREFERENCES
            ).build()
        )
    }
}
