package com.kanso.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kanso.launcher.ui.screen.HomeScreen
import com.kanso.launcher.ui.screen.SettingsScreen
import com.kanso.launcher.ui.theme.KansoLauncherTheme
import com.kanso.launcher.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val launcherViewModel: LauncherViewModel = viewModel()
            val showSettings by launcherViewModel.showSettings.collectAsState()

            KansoLauncherTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (showSettings) {
                        SettingsScreen(
                            viewModel = launcherViewModel,
                            onBack = { launcherViewModel.toggleSettings() }
                        )
                    } else {
                        HomeScreen(viewModel = launcherViewModel)
                    }
                }
            }
        }
    }
}
