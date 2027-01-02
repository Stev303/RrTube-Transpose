package com.example.transpose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.main.MainScreen
import com.example.main.ProLifetimeGateScreen
import com.example.ui.theme.TransposeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var hasStandaloneLifetime by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasStandaloneLifetime = getPreferences(MODE_PRIVATE)
            .getBoolean(PREF_STANDALONE_LIFETIME, false)

        setContent {
            TransposeTheme {
                if (hasStandaloneLifetime) {
                    MainScreen()
                } else {
                    ProLifetimeGateScreen(
                        onActivate = ::activateStandaloneLifetime
                    )
                }
            }
        }
    }

    private fun activateStandaloneLifetime(enteredCode: String): Boolean {
        val normalizedCode = enteredCode.trim().uppercase()
        if (normalizedCode != PRIVATE_LIFETIME_TEST_CODE) return false

        getPreferences(MODE_PRIVATE).edit()
            .putBoolean(PREF_STANDALONE_LIFETIME, true)
            .apply()
        hasStandaloneLifetime = true
        return true
    }
}

private const val PREF_STANDALONE_LIFETIME = "standalone_pro_lifetime_activated"
private const val PRIVATE_LIFETIME_TEST_CODE = "RRTUBE-LIFETIME-PRIVATE-2027"
