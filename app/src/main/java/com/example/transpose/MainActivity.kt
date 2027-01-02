package com.example.transpose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.main.MainScreen
import com.example.main.ActivationCodeGateScreen
import com.example.ui.theme.TransposeTheme
import dagger.hilt.android.AndroidEntryPoint
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var hasActivation by mutableStateOf<Boolean?>(null)
    private var gateMessage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TransposeTheme {
                when (hasActivation) {
                    true -> MainScreen()
                    else -> ActivationCodeGateScreen(
                        initialMessage = gateMessage,
                        isChecking = hasActivation == null,
                        onSubmitCode = { code ->
                            lifecycleScope.launch {
                                hasActivation = null
                                gateMessage = null
                                val result = validateActivationCode(code)
                                if (result.first) {
                                    getSharedPreferences("activation", MODE_PRIVATE)
                                        .edit().putString("code", code.trim()).apply()
                                    hasActivation = true
                                } else {
                                    hasActivation = false
                                    gateMessage = result.second
                                }
                            }
                        }
                    )
                }
            }
        }
        lifecycleScope.launch {
            val savedCode = getSharedPreferences("activation", MODE_PRIVATE).getString("code", null)
            if (savedCode.isNullOrBlank()) {
                setGate(false, "Masukkan kode aktivasi yang sudah didaftarkan.")
                return@launch
            }
            val result = validateActivationCode(savedCode)
            if (result.first) setGate(true, null) else {
                getSharedPreferences("activation", MODE_PRIVATE).edit().remove("code").apply()
                setGate(false, result.second)
            }
        }
    }

    private fun setGate(isLicensed: Boolean, error: String?) {
        runOnUiThread {
            hasActivation = isLicensed
            gateMessage = error
        }
    }

    private suspend fun validateActivationCode(code: String): Pair<Boolean, String> = try {
        val normalized = code.trim()
        if (!normalized.matches(Regex("[A-Za-z0-9_-]{12,64}"))) {
            false to "Kode tidak valid. Periksa kembali kode Anda."
        } else {
            val auth = FirebaseAuth.getInstance()
            if (auth.currentUser == null) auth.signInAnonymously().await()
            val deviceId = auth.currentUser?.uid
                ?: return false to "Tidak dapat mengenali instalasi ini. Coba lagi."
            val license = FirebaseFirestore.getInstance().collection("activationCodes")
                .document(normalized).get(Source.SERVER).await()
            val active = license.getBoolean("active") == true
            val expiry = license.getTimestamp("expiresAt")
            val notExpired = expiry == null || expiry.toDate().time > System.currentTimeMillis()
            if (!license.exists() || !active || !notExpired) {
                false to "Kode belum terdaftar, sudah dinonaktifkan, atau kedaluwarsa."
            } else {
                val registeredDevice = license.getString("boundTo")
                when {
                    registeredDevice == deviceId -> true to ""
                    registeredDevice != null -> false to "Kode ini sudah terdaftar di perangkat lain. Hubungi WhatsApp 085113151791 untuk bantuan."
                    else -> {
                        try {
                            license.reference.update("boundTo", deviceId).await()
                            true to ""
                        } catch (error: FirebaseFirestoreException) {
                            if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                                false to "Kode ini sudah terdaftar di perangkat lain. Hubungi WhatsApp 085113151791 untuk bantuan."
                            } else {
                                throw error
                            }
                        }
                    }
                }
            }
        }
    } catch (_: Exception) {
        false to "Tidak dapat memeriksa kode. Pastikan internet tersedia lalu coba lagi."
    }
}
