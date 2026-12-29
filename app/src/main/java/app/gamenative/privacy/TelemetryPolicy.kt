package app.gamenative.privacy

object TelemetryPolicy {
    const val ANALYTICS_DEFAULT = false
    const val BOOT_ADS_DEFAULT = false
    const val RECOMMENDATIONS_DEFAULT = false
    const val FEX_CODE_MAP_UPLOAD_DEFAULT = false
    const val SHARED_SHADER_CACHE_DEFAULT = false

    fun postHogOptOut(analyticsEnabled: Boolean): Boolean = !analyticsEnabled

    fun shouldRecordFunnel(analyticsEnabled: Boolean): Boolean = analyticsEnabled

    fun shouldFetchCampaigns(
        showRecommendations: Boolean,
        bootAdsEnabled: Boolean,
        bootRecommendationsEnabled: Boolean,
    ): Boolean = showRecommendations || bootAdsEnabled || bootRecommendationsEnabled
}
