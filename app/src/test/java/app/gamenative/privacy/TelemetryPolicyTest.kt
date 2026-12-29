package app.gamenative.privacy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TelemetryPolicyTest {

    @Test
    fun telemetryDefaultsAreOff() {
        assertFalse(TelemetryPolicy.ANALYTICS_DEFAULT)
        assertFalse(TelemetryPolicy.BOOT_ADS_DEFAULT)
        assertFalse(TelemetryPolicy.RECOMMENDATIONS_DEFAULT)
        assertFalse(TelemetryPolicy.FEX_CODE_MAP_UPLOAD_DEFAULT)
        assertFalse(TelemetryPolicy.SHARED_SHADER_CACHE_DEFAULT)
    }

    @Test
    fun postHogIsOptedOutUnlessAnalyticsIsOn() {
        assertTrue(TelemetryPolicy.postHogOptOut(analyticsEnabled = false))
        assertFalse(TelemetryPolicy.postHogOptOut(analyticsEnabled = true))
    }

    @Test
    fun funnelIsRecordedOnlyWhenAnalyticsIsOn() {
        assertFalse(TelemetryPolicy.shouldRecordFunnel(analyticsEnabled = false))
        assertTrue(TelemetryPolicy.shouldRecordFunnel(analyticsEnabled = true))
    }

    @Test
    fun campaignsAreFetchedOnlyWhenSomethingCanShowThem() {
        assertFalse(
            TelemetryPolicy.shouldFetchCampaigns(
                showRecommendations = false,
                bootAdsEnabled = false,
                bootRecommendationsEnabled = false,
            ),
        )
        assertTrue(
            TelemetryPolicy.shouldFetchCampaigns(
                showRecommendations = true,
                bootAdsEnabled = false,
                bootRecommendationsEnabled = false,
            ),
        )
        assertTrue(
            TelemetryPolicy.shouldFetchCampaigns(
                showRecommendations = false,
                bootAdsEnabled = true,
                bootRecommendationsEnabled = false,
            ),
        )
        assertTrue(
            TelemetryPolicy.shouldFetchCampaigns(
                showRecommendations = false,
                bootAdsEnabled = false,
                bootRecommendationsEnabled = true,
            ),
        )
    }
}
