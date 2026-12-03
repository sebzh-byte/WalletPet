package com.example.walletpet.core.common

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * VERSIONADO: lee la versión de la app (versionName) que está en app/build.gradle.kts.
 * Así, si cambian la versión ahí, el splash y la app la muestran solos sin tocar más código.
 */
fun Context.versionApp(): String = try {
    packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
} catch (e: Exception) {
    "?"
}

/** Versión lista para usarse dentro de un Composable (ej. "2.0.0"). */
@Composable
fun rememberVersionApp(): String {
    val context = LocalContext.current
    return remember { context.versionApp() }
}
