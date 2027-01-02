package com.example.ninora

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.core.navigation.NinoraNavHost
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
            val activityContext = LocalContext.current
            val baseConfig = LocalConfiguration.current
            val localizedResourcesContext = remember(prefs.languageCode, activityContext, baseConfig) {
                val locale = Locale.forLanguageTag(prefs.languageCode.ifBlank { "en" })
                val config = Configuration(baseConfig).apply { setLocale(locale) }
                activityContext.createConfigurationContext(config)
            }
            // Keep Activity as ContextWrapper base so ActivityResultLauncher & startActivity work normally.
            val wrappedContext = remember(localizedResourcesContext, activityContext) {
                object : ContextWrapper(activityContext) {
                    override fun getResources(): Resources = localizedResourcesContext.resources
                }
            }
            val localizedConfig = remember(localizedResourcesContext) {
                localizedResourcesContext.resources.configuration
            }

            CompositionLocalProvider(
                LocalContext provides wrappedContext,
                LocalConfiguration provides localizedConfig
            ) {
                NinoraTheme(
                    darkTheme = prefs.darkThemeEnabled,
                    fontScaleMultiplier = prefs.fontScaleMultiplier,
                    reducedMotion = prefs.reducedMotion
                ) {
                    NinoraNavHost(
                        preferences = prefs,
                        onLanguageChange = mainViewModel::setLanguage,
                        onFontScaleChange = mainViewModel::setFontScale,
                        onDarkThemeChange = mainViewModel::setDarkTheme,
                        onReducedMotionChange = mainViewModel::setReducedMotion,
                        onUpdateProfile = mainViewModel::updateProfile,
                        onLogout = mainViewModel::logout
                    )
                }
            }
        }
    }
}
