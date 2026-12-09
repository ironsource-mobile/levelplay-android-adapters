package com.ironsource.adapters.bidmachine.interstitial

import android.app.Activity
import android.content.Context
import com.ironsource.adapters.bidmachine.BidMachineAdapter
import com.ironsource.adapters.bidmachine.BidMachineConstants
import com.ironsource.mediationsdk.adunit.adapter.listener.InterstitialAdListener
import com.ironsource.mediationsdk.adunit.adapter.utility.AdData
import com.ironsource.mediationsdk.adunit.adapter.utility.AdapterErrorType
import com.ironsource.mediationsdk.adunit.adapter.utility.AdapterErrors
import com.ironsource.mediationsdk.bidding.BiddingDataCallback
import com.ironsource.mediationsdk.logger.IronLog
import com.ironsource.mediationsdk.model.NetworkSettings
import com.unity3d.mediation.adapters.levelplay.LevelPlayBaseInterstitial
import io.bidmachine.model.Placement

class BidMachineInterstitialAdapter(networkSettings: NetworkSettings) :
    LevelPlayBaseInterstitial<BidMachineAdapter>(networkSettings) {

    @Volatile
    private var interstitialListener: BidMachineInterstitialListener? = null

    // region LevelPlay Interstitial API

    override fun loadAd(
        adData: AdData,
        context: Context,
        listener: InterstitialAdListener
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

        val loadCallback = BidMachineInterstitialListener(listener)
        replaceListener(loadCallback)

        val payload = adData.serverData
        when {
            !payload.isNullOrEmpty() -> instance.loadInterstitial(payload, loadCallback)
            else -> instance.loadInterstitial(createPlacement(placementId), loadCallback)
        }
    }

    override fun showAd(
        adData: AdData,
        activity: Activity,
        listener: InterstitialAdListener
    ) {
        IronLog.ADAPTER_API.verbose()

        val currentListener = interstitialListener
        val ad = currentListener?.interstitialAd
        if (currentListener == null || ad == null || !ad.canShow() || currentListener.isExpired) {
            IronLog.ADAPTER_API.error(BidMachineConstants.AD_NOT_READY)
            listener.onAdShowFailed(
                AdapterErrors.ADAPTER_ERROR_AD_EXPIRED,
                BidMachineConstants.AD_NOT_READY
            )
            return
        }

        ad.show()
    }

    override fun isAdAvailable(adData: AdData): Boolean {
        val currentListener = interstitialListener ?: return false
        val ad = currentListener.interstitialAd ?: return false
        return ad.canShow() && !currentListener.isExpired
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

        networkAdapter.collectBiddingData(biddingDataCallback, placementId)
    }

    // endregion

    // region Helper Methods

    private fun createPlacement(placementId: String?): Placement? =
        if (placementId.isNullOrEmpty()) null else Placement(placementId)

    private fun replaceListener(newListener: BidMachineInterstitialListener?) {
        val previous = synchronized(this) {
            val current = interstitialListener
            interstitialListener = newListener
            current
        }
        previous?.destroy()
    }

    // endregion
}
