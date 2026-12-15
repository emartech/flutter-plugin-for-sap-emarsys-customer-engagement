package com.emarsys.emarsys_sdk.api

import android.content.Context
import com.emarsys.emarsys_sdk.push.ColdStartSetup
import com.emarsys.emarsys_sdk.push.PushTokenHandler
import com.emarsys.service.EmarsysHuaweiMessagingServiceUtils
import com.huawei.hms.push.HmsMessageService
import com.huawei.hms.push.RemoteMessage
import java.util.*

class EmarsysHuaweiMessagingService : HmsMessageService() {

    companion object {
        private val messageQueue: MutableList<RemoteMessage> =
                Collections.synchronizedList(LinkedList())

        fun showInitialMessages(context: Context) {
            if (ColdStartSetup.ensureSetup(context)) {
                handleMessageQueue(context)
            }
        }

        private fun handleMessageQueue(context: Context) {
            synchronized(messageQueue) {
                messageQueue.forEach {
                    EmarsysHuaweiMessagingServiceUtils.handleMessage(context, it)
                }
                messageQueue.clear()
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        synchronized(messageQueue) {
            messageQueue.add(message)
        }
        showInitialMessages(this)
    }

    override fun onNewToken(pushToken: String) {
        super.onNewToken(pushToken)
        PushTokenHandler.onNewToken(applicationContext, pushToken)
    }
}