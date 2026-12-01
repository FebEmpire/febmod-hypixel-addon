package com.feb.addon.ui.hud

import com.feb.addon.utils.LocationUtils
import com.feb.mod.addon.AddonContext

object DebugHud {
    private const val HUD_ID = "debug-hud"

    fun initialize(context: AddonContext, enabled: Boolean) {
        if (enabled) register(context)
    }

    fun setEnabled(context: AddonContext, enabled: Boolean) {
        if (enabled) {
            register(context)
        } else {
            context.hud.unregister(HUD_ID)
        }
    }

    private fun register(context: AddonContext) {
        context.hud.register(HUD_ID, "Debug HUD") {
            text { "Location: ${LocationUtils.location ?: "Unknown"}" }
        }
    }
}
