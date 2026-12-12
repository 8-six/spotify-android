package com.quackify.compose.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * True unless the system animator duration scale is 0 (reduced motion):
 * the platform reports ANIMATOR_DURATION_SCALE == 0f when animations are
 * turned off, and callers should then skip shrink/slide motion.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) != 0f
    }
}
