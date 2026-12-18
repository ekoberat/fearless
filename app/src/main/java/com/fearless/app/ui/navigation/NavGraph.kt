package com.fearless.app.ui.navigation

import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.fearless.app.FearlessApplication
import com.fearless.app.data.model.AppMode
import com.fearless.app.data.model.PhobiaType
import com.fearless.app.service.OverlayStimulusService
import com.fearless.app.ui.screens.AnalyticsScreen
import com.fearless.app.ui.screens.AssessmentModeScreen
import com.fearless.app.ui.screens.CompletedPhobiasScreen
import com.fearless.app.ui.screens.DashboardScreen
import com.fearless.app.ui.screens.ExposureTaskScreen
import com.fearless.app.ui.screens.ModeSelectionScreen
import com.fearless.app.ui.screens.OnboardingConsentScreen
import com.fearless.app.ui.screens.OverlaySettingsScreen
import com.fearless.app.ui.screens.PhobiaSelectionScreen
import com.fearless.app.ui.screens.SessionResultScreen
import com.fearless.app.ui.screens.SettingsPrivacyScreen
import com.fearless.app.ui.screens.SmartwatchConnectScreen
import com.fearless.app.ui.screens.SplashScreen

@Composable
fun FearlessNavGraph(
    navController: NavHostController,
    app: FearlessApplication
) {
    val context = LocalContext.current
    val repo = app.repository
    val heartRateProvider = app.heartRateProvider

    val phobias by repo.phobiasFlow.collectAsState()
    val sessions by repo.sessionsFlow.collectAsState()
    val overlayConfig by repo.overlayConfigFlow.collectAsState()
    val hasGivenConsent by repo.hasGivenConsentFlow.collectAsState()
    val language by repo.languageFlow.collectAsState()
    val appMode by repo.appModeFlow.collectAsState()
    val heartRateData by heartRateProvider.heartRateData.collectAsState()

    val isAssessmentActive by repo.isTwoDayAssessmentActiveFlow.collectAsState()
    val assessmentStartTime by repo.assessmentStartTimeFlow.collectAsState()
    val assessmentRecords by repo.assessmentRecordsFlow.collectAsState()
    val currentPhobiaIndex by repo.currentAssessmentPhobiaIndexFlow.collectAsState()
    val currentLevel by repo.currentAssessmentLevelFlow.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                hasGivenConsent = hasGivenConsent,
                onNavigateNext = { consentGiven ->
                    if (!consentGiven) {
                        navController.navigate(Screen.OnboardingConsent.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else if (appMode == AppMode.NONE) {
                        navController.navigate(Screen.ModeSelection.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.OnboardingConsent.route) {
            OnboardingConsentScreen(
                onConsentAccepted = {
                    repo.setConsentGiven(true)
                    navController.navigate(Screen.ModeSelection.route) {
                        popUpTo(Screen.OnboardingConsent.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ModeSelection.route) {
            ModeSelectionScreen(
                onSelectWithWatch = {
                    repo.setAppMode(AppMode.WITH_WATCH)
                    repo.startTwoDayAssessment()

                    // Servisi başlat
                    val serviceIntent = Intent(context, OverlayStimulusService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }

                    navController.navigate(Screen.AssessmentMode.route) {
                        popUpTo(Screen.ModeSelection.route) { inclusive = true }
                    }
                },
                onSelectWithoutWatch = {
                    repo.setAppMode(AppMode.WITHOUT_WATCH)
                    repo.stopTwoDayAssessment()

                    val serviceIntent = Intent(context, OverlayStimulusService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }

                    navController.navigate(Screen.PhobiaSelection.route) {
                        popUpTo(Screen.ModeSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                phobias = phobias,
                heartRateData = heartRateData,
                appMode = appMode,
                language = language,
                onNavigateToAssessment = { navController.navigate(Screen.AssessmentMode.route) },
                onNavigateToSelection = { navController.navigate(Screen.PhobiaSelection.route) },
                onNavigateToTask = { typeStr -> navController.navigate(Screen.ExposureTask.createRoute(typeStr)) },
                onNavigateToOverlay = { navController.navigate(Screen.OverlaySettings.route) },
                onNavigateToWatch = { navController.navigate(Screen.SmartwatchConnect.route) },
                onNavigateToAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateToCompleted = { navController.navigate(Screen.CompletedPhobias.route) },
                onNavigateToSettings = { navController.navigate(Screen.SettingsPrivacy.route) },
                onNavigateToModeSelection = { navController.navigate(Screen.ModeSelection.route) }
            )
        }

        composable(Screen.PhobiaSelection.route) {
            PhobiaSelectionScreen(
                phobias = phobias,
                onTogglePhobia = { repo.togglePhobiaSelection(it) },
                onNavigateBack = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.PhobiaSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AssessmentMode.route) {
            AssessmentModeScreen(
                phobias = phobias,
                heartRateData = heartRateData,
                isAssessmentActive = isAssessmentActive,
                assessmentStartTime = assessmentStartTime,
                assessmentRecords = assessmentRecords,
                currentPhobiaIndex = currentPhobiaIndex,
                currentLevel = currentLevel,
                onStartAssessment = {
                    repo.startTwoDayAssessment()
                    val serviceIntent = Intent(context, OverlayStimulusService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(serviceIntent)
                    } else {
                        context.startService(serviceIntent)
                    }
                },
                onStopAssessment = {
                    repo.stopTwoDayAssessment()
                },
                onNavigateToWatch = { navController.navigate(Screen.SmartwatchConnect.route) },
                onNavigateBack = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.AssessmentMode.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.OverlaySettings.route) {
            OverlaySettingsScreen(
                currentConfig = overlayConfig,
                onSaveConfig = { repo.updateOverlayConfig(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ExposureTask.route,
            arguments = listOf(navArgument("phobiaType") { type = NavType.StringType })
        ) { backStackEntry ->
            val typeStr = backStackEntry.arguments?.getString("phobiaType") ?: PhobiaType.SPIDER.name
            val type = try { PhobiaType.valueOf(typeStr) } catch (e: Exception) { PhobiaType.SPIDER }

            ExposureTaskScreen(
                phobiaType = type,
                phobias = phobias,
                heartRateData = heartRateData,
                onCompleteTask = { fearScore, peakBpm, baselineBpm ->
                    navController.navigate(
                        Screen.SessionResult.createRoute(type.name, fearScore, peakBpm, baselineBpm)
                    ) {
                        popUpTo(Screen.Dashboard.route)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SmartwatchConnect.route) {
            SmartwatchConnectScreen(
                heartRateData = heartRateData,
                heartRateProvider = heartRateProvider,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SessionResult.route,
            arguments = listOf(
                navArgument("phobiaType") { type = NavType.StringType },
                navArgument("fearScore") { type = NavType.IntType },
                navArgument("peakBpm") { type = NavType.IntType },
                navArgument("baselineBpm") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val typeStr = backStackEntry.arguments?.getString("phobiaType") ?: PhobiaType.SPIDER.name
            val fearScore = backStackEntry.arguments?.getInt("fearScore") ?: 5
            val peakBpm = backStackEntry.arguments?.getInt("peakBpm") ?: 85
            val baselineBpm = backStackEntry.arguments?.getInt("baselineBpm") ?: 72

            val type = try { PhobiaType.valueOf(typeStr) } catch (e: Exception) { PhobiaType.SPIDER }

            SessionResultScreen(
                phobiaType = type,
                fearScore = fearScore,
                peakBpm = peakBpm,
                baselineBpm = baselineBpm,
                phobias = phobias,
                pastSessions = sessions,
                onAdvanceLevel = { pType, nextLvl -> repo.updatePhobiaLevel(pType, nextLvl) },
                onNavigateHome = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                sessions = sessions,
                phobias = phobias,
                assessmentRecords = assessmentRecords.values.toList(),
                language = language,
                onExportCsv = {
                    com.fearless.app.data.repository.DataExportHelper.exportAndShare(
                        context = context,
                        content = repo.exportSessionsAsCsv(),
                        extension = "csv",
                        isEn = language == "en"
                    )
                },
                onExportJson = {
                    com.fearless.app.data.repository.DataExportHelper.exportAndShare(
                        context = context,
                        content = repo.exportResearchDataAsJson(),
                        extension = "json",
                        isEn = language == "en"
                    )
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CompletedPhobias.route) {
            CompletedPhobiasScreen(
                phobias = phobias,
                onStartPostAssessment = { newTypeStr ->
                    navController.navigate(Screen.ExposureTask.createRoute(newTypeStr))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SettingsPrivacy.route) {
            SettingsPrivacyScreen(
                overlayConfig = overlayConfig,
                language = language,
                onChangeLanguage = { repo.setLanguage(it) },
                onUpdateOverlayConfig = { repo.updateOverlayConfig(it) },
                onExportCsv = {
                    com.fearless.app.data.repository.DataExportHelper.exportAndShare(
                        context = context,
                        content = repo.exportSessionsAsCsv(),
                        extension = "csv",
                        isEn = language == "en"
                    )
                },
                onExportJson = {
                    com.fearless.app.data.repository.DataExportHelper.exportAndShare(
                        context = context,
                        content = repo.exportResearchDataAsJson(),
                        extension = "json",
                        isEn = language == "en"
                    )
                },
                onClearAllData = { repo.clearAllData() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
