package com.feb.addon.ui.categories

import com.feb.addon.HypixelConfig
import com.feb.addon.ui.ESPConfigSubScreen
import com.feb.addon.ui.hud.DebugHud
import com.feb.mod.addon.AddonConfig
import com.feb.mod.addon.AddonContext
import com.feb.mod.ui.gui.FebModGui
import com.feb.mod.ui.gui.components.FebButton
import com.feb.mod.ui.gui.subscreens.AbstractSubScreen
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component

class SettingsTab(
    parent: FebModGui,
    private val config: AddonConfig<HypixelConfig>,
    private val context: AddonContext
) : AbstractSubScreen(parent) {

    private var debugHudButton: FebButton? = null

    override fun getTitle() = "Settings"

    override val contentX: Int
        get() = FebModGui.CONTENT_X_ADDONS

    override fun initializeContent() {
        val espButton = FebButton(
            contentX + 10,
            FebModGui.TOP_BAR_HEIGHT + 44,
            160,
            20,
            Component.literal("ESP"),
            parent.font
        ) {
            parent.openSubScreen(ESPConfigSubScreen(parent))
        }

        addWidget(espButton)

        debugHudButton = FebButton(
            contentX + 10,
            FebModGui.TOP_BAR_HEIGHT + 70,
            160,
            20,
            Component.literal("Debug HUD"),
            parent.font,
            onPress = {
                val enabled = !config.current.debugHudEnabled

                config.update {
                    it.debugHudEnabled = enabled
                }

                DebugHud.setEnabled(context, enabled)
                debugHudButton?.toggled = enabled
            }
        ).also {
            it.toggled = config.current.debugHudEnabled
        }

        addWidget(debugHudButton!!)
    }

    override fun renderContent(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        delta: Float
    ) {
    }

    override fun onClose() {
        debugHudButton = null
    }
}
