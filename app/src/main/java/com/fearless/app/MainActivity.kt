package com.fearless.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.fearless.app.service.OverlayStimulusService
import com.fearless.app.ui.navigation.FearlessNavGraph
import com.fearless.app.ui.navigation.Screen
import com.fearless.app.ui.theme.FearLessTheme
import com.fearless.app.ui.theme.NavyDeep

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as FearlessApplication

        setContent {
            FearLessTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = NavyDeep
                ) {
                    val navController = rememberNavController()

                    // Ekran üstü pencereden derin bağlantı (Deep Link) ile gelinmişse ilgili görevi aç
                    LaunchedEffect(intent) {
                        handleDeepLinkIntent(intent, navController)
                    }

                    FearlessNavGraph(
                        navController = navController,
                        app = app
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun handleDeepLinkIntent(
        intent: Intent?,
        navController: androidx.navigation.NavHostController
    ) {
        if (intent?.action == OverlayStimulusService.ACTION_OPEN_TASK) {
            val phobiaTypeStr = intent.getStringExtra("EXTRA_PHOBIA_TYPE") ?: "SPIDER"
            navController.navigate(Screen.ExposureTask.createRoute(phobiaTypeStr)) {
                popUpTo(Screen.Dashboard.route)
            }
        }
    }
}
