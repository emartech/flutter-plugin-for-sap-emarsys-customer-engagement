package com.emarsys.emarsys_sdk.push

import android.content.Context
import com.emarsys.emarsys_sdk.di.DefaultDependencyContainer.Companion.FLUTTER_WRAPPER_SHARED_PREFERENCES
import com.emarsys.emarsys_sdk.di.dependencyContainer
import com.emarsys.emarsys_sdk.di.dependencyContainerIsSetup
import com.emarsys.emarsys_sdk.storage.PushTokenStorage

internal object PushTokenHandler {

    fun onNewToken(context: Context, pushToken: String) {
        pushTokenStorage(context).pushToken = pushToken
    }

    private fun pushTokenStorage(context: Context): PushTokenStorage =
        if (dependencyContainerIsSetup()) {
            dependencyContainer().pushTokenStorage
        } else {
            PushTokenStorage(context.getSharedPreferences(FLUTTER_WRAPPER_SHARED_PREFERENCES, 0))
        }
}
