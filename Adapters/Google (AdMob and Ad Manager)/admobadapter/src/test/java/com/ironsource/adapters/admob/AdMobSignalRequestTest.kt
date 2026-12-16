package com.ironsource.adapters.admob

import android.os.Bundle
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerSignalRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdFormat
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialSignalRequest
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeSignalRequest
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedSignalRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdMobSignalRequestTest {

    @Test
    fun bannerSignalRequestCarriesAdaptiveSize() {
        val adaptiveSize = AdSize(360, 113)

        val request = AdMobAdapter.createSignalRequest(AdFormat.BANNER, Bundle(), adaptiveSize) as BannerSignalRequest

        assertEquals(adaptiveSize, request.adSize)
    }

    @Test
    fun bannerSignalRequestCarriesFixedSizes() {
        listOf(AdSize.BANNER, AdSize.LARGE_BANNER, AdSize.MEDIUM_RECTANGLE, AdSize.LEADERBOARD, AdSize(300, 100)).forEach { size ->
            val request = AdMobAdapter.createSignalRequest(AdFormat.BANNER, Bundle(), size) as BannerSignalRequest

            assertEquals(size, request.adSize)
        }
    }

    @Test
    fun bannerSignalRequestWithoutSizeDoesNotFail() {
        val request = AdMobAdapter.createSignalRequest(AdFormat.BANNER, null, null)

        assertTrue(request is BannerSignalRequest)
    }

    @Test
    fun interstitialRewardedAndNativeSignalRequestsIgnoreSize() {
        val size = AdSize(360, 113)

        assertTrue(AdMobAdapter.createSignalRequest(AdFormat.INTERSTITIAL, null, size) is InterstitialSignalRequest)
        assertTrue(AdMobAdapter.createSignalRequest(AdFormat.REWARDED, null, size) is RewardedSignalRequest)
        assertTrue(AdMobAdapter.createSignalRequest(AdFormat.NATIVE, null, size) is NativeSignalRequest)
    }

    @Test
    fun unsupportedFormatReturnsNull() {
        assertNull(AdMobAdapter.createSignalRequest(AdFormat.REWARDED_INTERSTITIAL, null, null))
    }
}
