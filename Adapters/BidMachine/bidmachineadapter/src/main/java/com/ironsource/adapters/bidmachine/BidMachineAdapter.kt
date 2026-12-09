package com.ironsource.adapters.bidmachine

import android.content.Context
import com.ironsource.mediationsdk.adunit.adapter.listener.NetworkInitializationListener
import com.ironsource.mediationsdk.adunit.adapter.utility.AdData
import com.ironsource.mediationsdk.adunit.adapter.utility.AdapterErrorType
import com.ironsource.mediationsdk.bidding.BiddingDataCallback
import com.ironsource.mediationsdk.logger.IronLog
import com.ironsource.mediationsdk.metadata.MetaData
import com.ironsource.mediationsdk.metadata.MetaDataUtils
import com.unity3d.mediation.LevelPlay
import com.unity3d.mediation.adapters.levelplay.LevelPlayBaseAdapter
import io.bidmachine.BMError
import io.bidmachine.BidMachine
import io.bidmachine.BidMachineInstance
import io.bidmachine.BidTokenCallback
import io.bidmachine.model.BidMachineConfiguration
import io.bidmachine.model.ConsentData
import io.bidmachine.model.MediationInfo
import io.bidmachine.model.Placement
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

class BidMachineAdapter : LevelPlayBaseAdapter() {

    companion object {
        // Init state possible values
        enum class InitState {
            INIT_STATE_NONE,
            INIT_STATE_IN_PROGRESS,
            INIT_STATE_SUCCESS
        }

        private const val GitHash: String = BuildConfig.GitHash

        // Handle init callback for all adapter instances
        private val wasInitCalled: AtomicBoolean = AtomicBoolean(false)
        private var initState: InitState = InitState.INIT_STATE_NONE
        private val initListeners = CopyOnWriteArrayList<NetworkInitializationListener>()

        @Volatile
        private var bidMachineInstance: BidMachineInstance? = null

        private val consentLock = Any()
        private var coppa: Boolean? = null
        private var gdprApplies: Boolean? = null
        private var gdprConsent: Boolean? = null

        @JvmStatic
        fun getBidMachineInstance(): BidMachineInstance? = bidMachineInstance

        @JvmStatic
        fun getLoadErrorType(error: BMError): AdapterErrorType {
            return when (error.code) {
                BMError.NO_CONTENT -> AdapterErrorType.ADAPTER_ERROR_TYPE_NO_FILL
                else -> AdapterErrorType.ADAPTER_ERROR_TYPE_INTERNAL
            }
        }

        @Suppress("ACCIDENTAL_OVERRIDE")
        @JvmStatic
        fun networkAdapterVersion(): String = BidMachineConstants.ADAPTER_VERSION
    }

    // region Adapter Methods

    override fun getAdapterVersion(): String = BidMachineConstants.ADAPTER_VERSION

    override fun getNetworkSDKVersion(): String = BidMachine.VERSION

    override fun isUsingActivityBeforeImpression(adFormat: LevelPlay.AdFormat): Boolean = false

    override fun init(
        adData: AdData,
        context: Context,
        networkInitializationListener: NetworkInitializationListener?
    ) {
        // Validate sourceId first before any other checks
        val sourceId = adData.getString(BidMachineConstants.SOURCE_ID_KEY)
        if (sourceId.isNullOrEmpty()) {
            val errorMessage = BidMachineConstants.Logs.MISSING_PARAM.format(BidMachineConstants.SOURCE_ID_KEY)
            IronLog.INTERNAL.error(errorMessage)
            networkInitializationListener?.onInitFailed(BMError.NO_CONTENT, errorMessage)
            return
        }

        // Check if already initialized
        if (initState == InitState.INIT_STATE_SUCCESS) {
            networkInitializationListener?.onInitSuccess()
            return
        }

        // Add listener to list if initialization is not finished yet
        if (initState == InitState.INIT_STATE_NONE || initState == InitState.INIT_STATE_IN_PROGRESS) {
            networkInitializationListener?.let { initListeners.add(it) }
        }

        // Start initialization only once using atomic boolean
        if (wasInitCalled.compareAndSet(false, true)) {
            initState = InitState.INIT_STATE_IN_PROGRESS

            IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.SOURCE_ID.format(sourceId))

            // Set log level
            BidMachine.setLoggingEnabled(isAdaptersDebugEnabled())

            val mediationInfo = MediationInfo(
                BidMachineConstants.MEDIATION_NAME,
                LevelPlay.getSdkVersion(),
                BidMachineConstants.ADAPTER_VERSION
            )
            bidMachineInstance = BidMachine.initialize(
                context.applicationContext,
                sourceId,
                BidMachineConfiguration(mediationInfo)
            )

            initializationSuccess()
        }
    }

    // endregion

    // region BidMachine SDK Init Callbacks

    private fun initializationSuccess() {
        IronLog.ADAPTER_CALLBACK.verbose()

        initState = InitState.INIT_STATE_SUCCESS

        // Iterate over all the adapter instances and report init success
        for (listener in initListeners) {
            listener.onInitSuccess()
        }

        initListeners.clear()
    }

    // endregion

    // region Legal Methods

    override fun setMetaData(key: String?, values: MutableList<String?>?) {
        if (values.isNullOrEmpty()) {
            return
        }

        // This is a list of 1 value
        val value = values[0] ?: return
        IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.META_DATA.format(key ?: "", value))

        val formattedValue: String = MetaDataUtils.formatValueForType(value, MetaData.MetaDataValueTypes.META_DATA_VALUE_BOOLEAN)

        when {
            MetaDataUtils.isValidCCPAMetaData(key, value) -> {
                IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.CCPA_NOT_SUPPORTED.format(value))
            }
            MetaDataUtils.isValidMetaData(key, BidMachineConstants.META_DATA_COPPA_KEY, formattedValue) -> {
                setCOPPAValue(MetaDataUtils.getMetaDataBooleanValue(formattedValue))
            }
        }
    }

    override fun setConsent(consent: Boolean) {
        IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.CONSENT.format(consent))
        synchronized(consentLock) {
            gdprApplies = true
            gdprConsent = consent
            applyConsentData()
        }
    }

    private fun setCOPPAValue(value: Boolean) {
        IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.COPPA.format(value))
        synchronized(consentLock) {
            coppa = value
            applyConsentData()
        }
    }

    private fun applyConsentData() {
        BidMachine.setConsentData(
            ConsentData(
                coppa = coppa,
                gdprApplies = gdprApplies,
                gdprConsent = gdprConsent
            )
        )
    }

    // endregion

    // region Helper Methods

    internal fun collectBiddingData(
        biddingDataCallback: BiddingDataCallback,
        placementId: String?
    ) {
        val instance = bidMachineInstance
        if (initState != InitState.INIT_STATE_SUCCESS || instance == null) {
            IronLog.INTERNAL.error(BidMachineConstants.Logs.TOKEN_ERROR)
            biddingDataCallback.onFailure(BidMachineConstants.Logs.TOKEN_FAILED.format(BidMachineConstants.Logs.TOKEN_ERROR))
            return
        }

        val tokenCallback = object : BidTokenCallback {
            override fun onCollected(token: String) {
                if (token.isEmpty()) {
                    IronLog.INTERNAL.error(BidMachineConstants.TOKEN_EMPTY)
                    biddingDataCallback.onFailure(BidMachineConstants.Logs.TOKEN_FAILED.format(BidMachineConstants.TOKEN_EMPTY))
                    return
                }

                IronLog.ADAPTER_API.verbose(BidMachineConstants.Logs.TOKEN.format(token))
                val result: MutableMap<String, Any> = HashMap()
                result[BidMachineConstants.TOKEN_KEY] = token
                biddingDataCallback.onSuccess(result)
            }

            override fun onCollectionFailed(error: BMError) {
                IronLog.INTERNAL.error(BidMachineConstants.Logs.TOKEN_COLLECTION_FAILED.format(error.code, error.message))
                biddingDataCallback.onFailure(BidMachineConstants.Logs.TOKEN_FAILED.format(error.message))
            }
        }

        if (placementId.isNullOrEmpty()) {
            instance.collectToken(bidTokenCallback = tokenCallback)
        } else {
            instance.collectToken(listOf(Placement(placementId)), tokenCallback)
        }
    }

    // endregion
}
