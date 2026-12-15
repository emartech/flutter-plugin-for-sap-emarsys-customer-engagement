package com.emarsys.emarsys_sdk.push

import android.app.Application
import android.content.SharedPreferences
import android.util.Log
import com.emarsys.Emarsys
import com.emarsys.common.feature.InnerFeature
import com.emarsys.core.feature.FeatureRegistry
import com.emarsys.core.provider.wrapper.WrapperInfoContainer
import com.emarsys.di.isEmarsysComponentSetup
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test

class ColdStartSetupTest {

    private lateinit var mockApplication: Application

    @Before
    fun setUp() {
        mockApplication = mockk(relaxed = true)
        every { mockApplication.applicationContext } returns mockApplication
        every {
            mockApplication.getSharedPreferences("emarsys_setup_cache", 0)
        } returns mockk<SharedPreferences>(relaxed = true)

        mockkStatic("com.emarsys.di.EmarsysComponentKt")
        mockkStatic(Emarsys::class)
        mockkStatic(FeatureRegistry::class)
        mockkStatic(Log::class)

        every { Emarsys.setup(any()) } just Runs
        every { FeatureRegistry.enableFeature(any()) } just Runs
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkAll()
        WrapperInfoContainer.wrapperInfo = null
    }

    @Test
    fun ensureSetup_shouldSetupFromCache_whenSdkIsNotSetUp() {
        every { isEmarsysComponentSetup() } returns false

        val result = ColdStartSetup.ensureSetup(mockApplication)

        result shouldBe true
        verify(exactly = 1) { Emarsys.setup(any()) }
        verify { FeatureRegistry.enableFeature(InnerFeature.APP_EVENT_CACHE) }
        WrapperInfoContainer.wrapperInfo shouldBe "flutter"
    }

    @Test
    fun ensureSetup_shouldNotSetupAgain_whenSdkIsAlreadySetUp() {
        every { isEmarsysComponentSetup() } returns true

        val result = ColdStartSetup.ensureSetup(mockApplication)

        result shouldBe true
        verify(exactly = 0) { Emarsys.setup(any()) }
        verify { FeatureRegistry.enableFeature(InnerFeature.APP_EVENT_CACHE) }
        WrapperInfoContainer.wrapperInfo shouldBe "flutter"
    }

    @Test
    fun ensureSetup_shouldReturnFalseAndNotThrow_whenSetupFails() {
        every { isEmarsysComponentSetup() } returns false
        every { Emarsys.setup(any()) } throws IllegalStateException("setup failed")

        val result = ColdStartSetup.ensureSetup(mockApplication)

        result shouldBe false
    }
}
