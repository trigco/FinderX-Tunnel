package com.finderx.tunnel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finderx.tunnel.data.AppSettings
import com.finderx.tunnel.data.ProfileRepository
import com.finderx.tunnel.data.SettingsRepository
import com.finderx.tunnel.theme.FinderXTunnelTheme
import com.finderx.tunnel.theme.SeedColor
import com.finderx.tunnel.ui.AppNav
import com.finderx.tunnel.ui.SplashScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.finderx.tunnel.vpn.ConnectionCoordinator
import com.finderx.tunnel.vpn.LogStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LogStore.log("APP", "FinderX Tunnel started")
        setContent {
            val profileRepository = remember { ProfileRepository(applicationContext) }
            val settingsRepository = remember { SettingsRepository(applicationContext) }
            val coordinator = ConnectionCoordinator
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            val seed = SeedColor.entries.firstOrNull { it.label == settings.seedName } ?: SeedColor.Emerald
            FinderXTunnelTheme(
                darkTheme = settings.dark,
                amoled = settings.amoled,
                seed = seed,
                dynamicColor = settings.dynamicColor
            ) {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen { showSplash = false }
                } else {
                    AppNav(profileRepository, settingsRepository, settings, coordinator)
                }
            }
        }
    }
}
