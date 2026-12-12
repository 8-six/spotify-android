package com.quackify.compose.bans

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.quackify.backend.core.store.AppPrefs

/**
 * The "allow explicit content" switch. When it is off, explicit tracks are
 * dimmed and cannot be started from a list, the way a banned artist's are.
 */
object ContentFilter {

    private const val PREFS = "quackify.client"
    private const val KEY_HIDE_EXPLICIT = "hideExplicitContent"

    var hideExplicit by mutableStateOf(false)
        private set

    fun load(context: Context) {
        hideExplicit = AppPrefs.prefs(context, PREFS).getBoolean(KEY_HIDE_EXPLICIT, false)
    }

    fun setHideExplicit(context: Context, value: Boolean) {
        hideExplicit = value
        AppPrefs.edit(context, PREFS).putBoolean(KEY_HIDE_EXPLICIT, value).apply()
    }

    fun blocks(isExplicit: Boolean): Boolean = hideExplicit && isExplicit
}
