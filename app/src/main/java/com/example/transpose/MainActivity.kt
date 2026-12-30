package com.example.transpose

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.main.MainScreen
import com.example.main.ProLifetimeGateScreen
import com.example.ui.theme.TransposeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var hasRrProEqLifetime by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TransposeTheme {
                if (hasRrProEqLifetime) {
                    MainScreen()
                } else {
                    ProLifetimeGateScreen(
                        onOpenRrProEq = ::openRrProEq,
                        onCheckAgain = ::refreshRrProEqLifetime
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshRrProEqLifetime()
    }

    private fun refreshRrProEqLifetime() {
        lifecycleScope.launch {
            val isLicensed = withContext(Dispatchers.IO) { readRrProEqLifetimeStatus() }
            hasRrProEqLifetime = isLicensed
        }
    }

    private fun readRrProEqLifetimeStatus(): Boolean = runCatching {
        val statusUri = Uri.parse("content://com.rr.proeq.lifetime/status")
        val cursor = contentResolver.query(statusUri, arrayOf("is_pro_lifetime"), null, null, null)
        if (cursor == null) {
            false
        } else {
            cursor.use {
                it.moveToFirst() && it.getInt(0) == 1
            }
        }
    }.getOrDefault(false)

    private fun openRrProEq() {
        val launchIntent = packageManager.getLaunchIntentForPackage("com.rr.proeq")
        if (launchIntent != null) {
            startActivity(launchIntent)
        }
    }
}
