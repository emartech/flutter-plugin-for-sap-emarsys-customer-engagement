package com.emarsys.emarsys_sdk.push

import android.content.Context
import android.content.SharedPreferences
import com.emarsys.emarsys_sdk.di.FakeDependencyContainer
import com.emarsys.emarsys_sdk.di.dependencyContainerIsSetup
import com.emarsys.emarsys_sdk.di.setupDependencyContainer
import com.emarsys.emarsys_sdk.di.tearDownDependencyContainer
import com.emarsys.emarsys_sdk.storage.PushTokenStorage
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test

class PushTokenHandlerTest {
    private companion object {
        const val PUSH_TOKEN = "testPushToken"
    }

    private lateinit var mockContext: Context
    private lateinit var mockSharedPreferences: SharedPreferences

    @Before
    fun setUp() {
        mockContext = mockk(relaxed = true)
        mockSharedPreferences = mockk(relaxed = true)
        every { mockContext.getSharedPreferences("flutter_wrapper", 0) } returns mockSharedPreferences
    }

    @After
    fun tearDown() {
        tearDownDependencyContainer()
    }

    @Test
    fun onNewToken_shouldStoreTokenThroughContainerStorage_whenContainerIsSetUp() {
        val mockPushTokenStorage: PushTokenStorage = mockk(relaxed = true)
        setupDependencyContainer(FakeDependencyContainer(pushTokenStorage = mockPushTokenStorage))

        PushTokenHandler.onNewToken(mockContext, PUSH_TOKEN)

        verify { mockPushTokenStorage.pushToken = PUSH_TOKEN }
        verify(exactly = 0) { mockContext.getSharedPreferences(any(), any()) }
    }

    @Test
    fun onNewToken_shouldStoreTokenInFlutterWrapperPreferences_whenContainerIsNotSetUp() {
        PushTokenHandler.onNewToken(mockContext, PUSH_TOKEN)

        verify { mockSharedPreferences.edit().putString("push_token", PUSH_TOKEN).apply() }
        dependencyContainerIsSetup() shouldBe false
    }
}
