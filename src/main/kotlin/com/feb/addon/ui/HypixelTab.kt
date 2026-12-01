package com.feb.addon.ui

import com.feb.addon.HypixelConfig
import com.feb.addon.ui.categories.*
import com.feb.mod.addon.AddonConfig
import com.feb.mod.addon.AddonContext
import com.feb.mod.ui.gui.FebModGui
import com.feb.mod.ui.gui.components.FebButton
import com.feb.mod.ui.gui.tabs.FebTab
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component

class HypixelTab(
    private val config: AddonConfig<HypixelConfig>,
    private val context: AddonContext
) : FebTab {
    override val displayName = "Hypixel Addon"

    private lateinit var screen: FebModGui
    private val buttons = mutableListOf<FebButton>()

    override fun init(screen: FebModGui) {
        this.screen = screen
        buttons.clear()

        addCategory("General", 10) {
            screen.openSubScreen(GeneralTab(screen))
        }

        addCategory("Dungeons", 36) {
            screen.openSubScreen(DungeonsTab(screen))
        }

        addCategory("Mining", 62) {
            screen.openSubScreen(MiningTab(screen))
        }

        addCategory("Settings", 88) {
            screen.openSubScreen(SettingsTab(screen, config, context))
        }

        addCategory("Failsafes", 114) {
            screen.openSubScreen(FailsafeTab(screen))
        }

        addCategory("Hunting", 140) {
            screen.openSubScreen(HuntingTab(screen))
        }
    }

    private fun addCategory(
        name: String,
        y: Int,
        onPress: () -> Unit
    ) {
        val button = FebButton(
            FebModGui.CONTENT_X_ADDONS + 10,
            FebModGui.TOP_BAR_HEIGHT + y,
            160,
            20,
            Component.literal(name),
            screen.font,
            onPress = onPress
        )

        buttons.add(button)
        screen.addWidget(button)
    }

    override fun render(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        delta: Float
    ) {
    }

    override fun clear() {
        buttons.forEach { screen.removeWidget(it) }
        buttons.clear()
    }
}
