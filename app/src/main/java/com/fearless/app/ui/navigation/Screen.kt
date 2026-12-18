package com.fearless.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object ModeSelection : Screen("mode_selection")
    object OnboardingConsent : Screen("onboarding_consent")
    object Dashboard : Screen("dashboard")
    object PhobiaSelection : Screen("phobia_selection")
    object AssessmentMode : Screen("assessment_mode")
    object OverlaySettings : Screen("overlay_settings")
    object ExposureTask : Screen("exposure_task/{phobiaType}") {
        fun createRoute(phobiaType: String) = "exposure_task/$phobiaType"
    }
    object SmartwatchConnect : Screen("smartwatch_connect")
    object SessionResult : Screen("session_result/{phobiaType}/{fearScore}/{peakBpm}/{baselineBpm}") {
        fun createRoute(phobiaType: String, fearScore: Int, peakBpm: Int, baselineBpm: Int) =
            "session_result/$phobiaType/$fearScore/$peakBpm/$baselineBpm"
    }
    object Analytics : Screen("analytics")
    object CompletedPhobias : Screen("completed_phobias")
    object SettingsPrivacy : Screen("settings_privacy")
}
