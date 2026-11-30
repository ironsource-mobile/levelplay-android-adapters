package com.ironsource.adapters.line.banner

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.widget.FrameLayout
import com.five_corp.ad.BidData
import com.five_corp.ad.FiveAdCustomLayout
import com.ironsource.adapters.line.LineAdapter
import com.ironsource.adapters.line.LineConstants
import com.ironsource.mediationsdk.AdapterUtils
import com.ironsource.mediationsdk.ISBannerSize
import com.ironsource.mediationsdk.adunit.adapter.listener.BannerAdListener
import com.ironsource.mediationsdk.adunit.adapter.utility.AdData
import com.ironsource.mediationsdk.adunit.adapter.utility.AdapterErrorType
import com.ironsource.mediationsdk.adunit.adapter.utility.AdapterErrors
import com.ironsource.mediationsdk.bidding.BiddingDataCallback
import com.ironsource.mediationsdk.logger.IronLog
import com.ironsource.mediationsdk.model.NetworkSettings
import com.unity3d.mediation.adapters.levelplay.LevelPlayBaseBanner
import java.lang.ref.WeakReference

class LineBannerAdapter(networkSettings: NetworkSettings) :
    LevelPlayBaseBanner<LineAdapter>(networkSettings) {

    private var bannerAdView: FiveAdCustomLayout? = null

    // region Adapter Methods

    override fun loadAd(
        adData: AdData,
        activity: Activity,
        bannerSize: ISBannerSize,
        listener: BannerAdListener
    ) {
        IronLog.ADAPTER_API.verbose()

        val context = activity.applicationContext
        val bannerWidth = getBannerWidth(bannerSize)
        if (bannerWidth == null) {
            IronLog.INTERNAL.error(LineConstants.Logs.UNSUPPORTED_BANNER_SIZE)
            listener.onAdLoadFailed(
                AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL,
                AdapterErrors.ADAPTER_ERROR_INTERNAL,
                LineConstants.Logs.UNSUPPORTED_BANNER_SIZE
            )
            return
        }

        val serverData = adData.serverData
        if (serverData.isNullOrEmpty()) {
            val errorMessage = LineConstants.Logs.MISSING_PARAM.format(LineConstants.SERVER_DATA)
            IronLog.INTERNAL.error(errorMessage)
            listener.onAdLoadFailed(
                AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL,
                AdapterErrors.ADAPTER_ERROR_MISSING_PARAMS,
                errorMessage
            )
            return
        }

        val adLoader = LineAdapter.getAdLoader(context)
        if (adLoader == null) {
            IronLog.INTERNAL.error(LineConstants.Logs.AD_LOADER_NULL)
            listener.onAdLoadFailed(
                AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL,
                AdapterErrors.ADAPTER_ERROR_INTERNAL,
                LineConstants.Logs.AD_LOADER_NULL
            )
            return
        }

        val widthInPixels = AdapterUtils.dpToPixels(context, bannerWidth)
        val layoutParams = FrameLayout.LayoutParams(
            widthInPixels,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        )

        val bannerAdListener = LineBannerListener(listener, layoutParams, WeakReference(this))
        adLoader.loadBannerAd(BidData(serverData, null), widthInPixels, bannerAdListener)
    }

    override fun destroyAd(adData: AdData) {
        IronLog.ADAPTER_API.verbose()
        bannerAdView = null
    }

    override fun collectBiddingData(
        adData: AdData?,
        context: Context,
        biddingDataCallback: BiddingDataCallback
    ) {
        IronLog.ADAPTER_API.verbose()

        val networkAdapter = getNetworkAdapter()
        if (networkAdapter == null) {
            biddingDataCallback.onFailure(LineConstants.Logs.ADAPTER_UNAVAILABLE)
            return
        }

        val appId = adData?.getString(LineConstants.APP_ID_KEY)
        val slotId = adData?.getString(LineConstants.SLOT_ID_KEY).orEmpty()
        networkAdapter.collectBiddingData(context, appId, slotId, biddingDataCallback)
    }

    // endregion

    // region Helper Methods

    internal fun setBannerAdView(adView: FiveAdCustomLayout) {
        bannerAdView = adView
    }

    private fun getBannerWidth(bannerSize: ISBannerSize): Int? =
        when (bannerSize.description) {
            LineConstants.BANNER_SIZE_BANNER, LineConstants.BANNER_SIZE_SMART -> LineConstants.BANNER_WIDTH
            LineConstants.BANNER_SIZE_RECTANGLE -> LineConstants.RECTANGLE_WIDTH
            else -> null
        }

    // endregion
}
