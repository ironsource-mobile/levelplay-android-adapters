package com.ironsource.adapters.line.banner

import android.widget.FrameLayout
import com.five_corp.ad.AdLoader
import com.five_corp.ad.FiveAdCustomLayout
import com.five_corp.ad.FiveAdCustomLayoutEventListener
import com.five_corp.ad.FiveAdErrorCode
import com.ironsource.adapters.line.LineAdapter
import com.ironsource.adapters.line.LineConstants
import com.ironsource.mediationsdk.adunit.adapter.listener.BannerAdListener
import com.ironsource.mediationsdk.logger.IronLog
import java.lang.ref.WeakReference

class LineBannerListener(
    private val listener: BannerAdListener,
    private val layoutParams: FrameLayout.LayoutParams,
    private val adapter: WeakReference<LineBannerAdapter>
) : FiveAdCustomLayoutEventListener, AdLoader.LoadBannerAdCallback {

    /**
     * Called when the ad was loaded and is ready to be displayed
     * @param bannerAd - Ad instance
     */
    override fun onLoad(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
        bannerAd.setEventListener(this)
        bannerAd.enableSound(false)
        adapter.get()?.setBannerAdView(bannerAd)
        listener.onAdLoadSuccess(bannerAd, layoutParams)
    }

    /**
     * Called when the ad failed to load
     * @param errorCode - The load error code
     */
    override fun onError(errorCode: FiveAdErrorCode) {
        IronLog.ADAPTER_CALLBACK.error(LineConstants.Logs.FAILED_TO_LOAD.format(errorCode.value, errorCode.name))
        listener.onAdLoadFailed(LineAdapter.getLoadErrorType(errorCode), errorCode.value, errorCode.name)
    }

    /**
     * Called when the ad failed to show
     * @param bannerAd - Ad instance
     * @param errorCode - The show error code
     */
    override fun onViewError(bannerAd: FiveAdCustomLayout, errorCode: FiveAdErrorCode) {
        IronLog.ADAPTER_CALLBACK.error(LineConstants.Logs.FAILED_TO_SHOW.format(errorCode.value, errorCode.name))
        listener.onAdShowFailed(errorCode.value, errorCode.name)
    }

    /**
     * Called when the ad impression is tracked
     * @param bannerAd - Ad instance
     */
    override fun onImpression(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
        listener.onAdOpened()
    }

    /**
     * Called when the ad is clicked
     * @param bannerAd - Ad instance
     */
    override fun onClick(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
        listener.onAdClicked()
    }

    /**
     * Called when the ad playback starts
     * @param bannerAd - Ad instance
     */
    override fun onPlay(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
    }

    /**
     * Called when the ad playback pauses
     * @param bannerAd - Ad instance
     */
    override fun onPause(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
    }

    /**
     * Called when the ad playback reaches the view-through point
     * @param bannerAd - Ad instance
     */
    override fun onViewThrough(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
    }

    /**
     * Called when the ad view is removed
     * @param bannerAd - Ad instance
     */
    override fun onRemove(bannerAd: FiveAdCustomLayout) {
        IronLog.ADAPTER_CALLBACK.verbose()
    }
}
