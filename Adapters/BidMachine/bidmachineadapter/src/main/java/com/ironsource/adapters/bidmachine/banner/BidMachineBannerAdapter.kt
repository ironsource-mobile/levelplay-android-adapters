package com.ironsource.adapters.bidmachine.banner

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.FrameLayout
import com.ironsource.adapters.bidmachine.BidMachineAdapter
import com.ironsource.adapters.bidmachine.BidMachineConstants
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
import io.bidmachine.model.BannerAdSize
import io.bidmachine.model.Placement

class BidMachineBannerAdapter(networkSettings: NetworkSettings) :
    LevelPlayBaseBanner<BidMachineAdapter>(networkSettings) {

    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var bannerListener: BidMachineBannerListener? = null

    // region LevelPlay Banner API

    override fun loadAd(
        adData: AdData,
        activity: Activity,
        bannerSize: ISBannerSize,
        listener: BannerAdListener
    ) {
        replaceListener(null)

        val placementId = adData.getString(BidMachineConstants.PLACEMENT_ID_KEY)
        IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.PLACEMENT_ID.format(placementId ?: ""))

        val instance = BidMachineAdapter.getBidMachineInstance()
        if (instance == null) {
            IronLog.INTERNAL.error(BidMachineConstants.Logs.SDK_NOT_INITIALIZED)
            listener.onAdLoadFailed(
                AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL,
                AdapterErrors.ADAPTER_ERROR_INTERNAL,
                BidMachineConstants.Logs.SDK_NOT_INITIALIZED
            )
            return
        }

        val appContext = activity.applicationContext
        val bidMachineBannerSize = getBannerSize(bannerSize, appContext)
        if (bidMachineBannerSize == null) {
            IronLog.INTERNAL.error(BidMachineConstants.UNSUPPORTED_BANNER_SIZE)
            listener.onAdLoadFailed(
                AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL,
                AdapterErrors.ADAPTER_ERROR_INTERNAL,
                BidMachineConstants.UNSUPPORTED_BANNER_SIZE
            )
            return
        }

        val layoutParams = FrameLayout.LayoutParams(
            AdapterUtils.dpToPixels(appContext, bidMachineBannerSize.width),
            AdapterUtils.dpToPixels(appContext, bidMachineBannerSize.height),
            Gravity.CENTER
        )

        val loadCallback = BidMachineBannerListener(listener, layoutParams)
        replaceListener(loadCallback)

        val payload = adData.serverData
        mainHandler.post {
            if (loadCallback.isDestroyed) {
                return@post
            }
            when {
                !payload.isNullOrEmpty() -> instance.loadBanner(payload, bidMachineBannerSize, loadCallback)
                else -> instance.loadBanner(createPlacement(placementId), bidMachineBannerSize, loadCallback)
            }
        }
    }

    override fun destroyAd(adData: AdData) {
        IronLog.ADAPTER_API.verbose()
        replaceListener(null)
    }

    override fun collectBiddingData(
        adData: AdData?,
        context: Context,
        biddingDataCallback: BiddingDataCallback
    ) {
        val placementId = adData?.getString(BidMachineConstants.PLACEMENT_ID_KEY)
        IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.PLACEMENT_ID.format(placementId ?: ""))

        val networkAdapter = getNetworkAdapter()
        if (networkAdapter == null) {
            IronLog.INTERNAL.error(BidMachineConstants.Logs.NETWORK_ADAPTER_IS_NULL)
            biddingDataCallback.onFailure(BidMachineConstants.Logs.NETWORK_ADAPTER_IS_NULL)
            return
        }

        val bannerSize = adData?.adUnitData?.get(BidMachineConstants.BANNER_SIZE_KEY)
        if (bannerSize !is ISBannerSize) {
            IronLog.INTERNAL.error(BidMachineConstants.BANNER_SIZE_INVALID)
            biddingDataCallback.onFailure(BidMachineConstants.Logs.TOKEN_FAILED.format(BidMachineConstants.BANNER_SIZE_INVALID))
            return
        }

        if (getBannerSize(bannerSize, context.applicationContext) == null) {
            IronLog.INTERNAL.error(BidMachineConstants.UNSUPPORTED_BANNER_SIZE)
            biddingDataCallback.onFailure(BidMachineConstants.Logs.TOKEN_FAILED.format(BidMachineConstants.UNSUPPORTED_BANNER_SIZE))
            return
        }

        networkAdapter.collectBiddingData(biddingDataCallback, placementId)
    }

    // endregion

    // region Helper Methods

    private fun createPlacement(placementId: String?): Placement? =
        if (placementId.isNullOrEmpty()) null else Placement(placementId)

    private fun replaceListener(newListener: BidMachineBannerListener?) {
        val previous = synchronized(this) {
            val current = bannerListener
            bannerListener = newListener
            current
        }
        val view = previous?.detach() ?: return
        mainHandler.post {
            view.destroy()
        }
    }

    private fun getBannerSize(bannerSize: ISBannerSize, context: Context): BannerAdSize? {
        return when (bannerSize.description) {
            BidMachineConstants.BANNER -> BannerAdSize.Banner
            BidMachineConstants.LEADERBOARD -> BannerAdSize.Leaderboard
            BidMachineConstants.RECTANGLE -> BannerAdSize.MediumRectangle
            BidMachineConstants.SMART -> if (AdapterUtils.isLargeScreen(context)) BannerAdSize.Leaderboard else BannerAdSize.Banner
            else -> null
        }
    }

    // endregion
}
