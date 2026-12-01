package com.feb.addon.ui

import com.feb.addon.config.ESPConfig
import com.feb.mod.api.render.ColorUtils
import com.feb.mod.ui.gui.FebModGui
import com.feb.mod.ui.gui.components.FebButton
import com.feb.mod.ui.gui.components.FebTextField
import com.feb.mod.ui.gui.subscreens.AbstractSubScreen
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component

class ESPConfigSubScreen(screen: FebModGui) : AbstractSubScreen(screen) {

    private var customColorField: FebTextField? = null
    private var useCustomColorButton: FebButton? = null
    private val presetButtons = mutableListOf<Pair<FebButton, Any>>()
    private var customMode = false

    override fun getTitle() = "ESP Color"

    override val contentX: Int
        get() = FebModGui.CONTENT_X_ADDONS

    private fun refreshSelection() {
        val active: Any = ESPConfig.activeColor
        var presetMatched = false

        presetButtons.forEach { (button, color) ->
            val isActive = !customMode && !presetMatched && color == active
            button.selected = isActive
            if (isActive) presetMatched = true
        }

        useCustomColorButton?.selected = customMode || !presetMatched
    }

    override fun initializeContent() {
        presetButtons.clear()

        val colorOptions = listOf(
            "Blue" to ESPConfig.blue,
            "FebColor" to ESPConfig.Februari10Color,
            "Th3w4rd3ns" to ESPConfig.th3w4rd3nscolor,
            "Diego" to ESPConfig.diegocolor,
            "OblongbootColor" to ESPConfig.oblongbootcolor,
            "Maik" to ESPConfig.maikcolor,
        )

        customMode = colorOptions.none { it.second == ESPConfig.activeColor }

        colorOptions.forEachIndexed { index, (name, color) ->
            val button = FebButton(
                x = contentX + 10 + (index % 2) * 92,
                y = FebModGui.TOP_BAR_HEIGHT + 56 + (index / 2) * 24,
                width = 88,
                height = 20,
                message = Component.literal(name),
                font = parent.font,
                onPress = {
                    customMode = false
                    ESPConfig.setColor(color)
                    refreshSelection()
                }
            )
            presetButtons.add(button to color)
            addWidget(button)
        }

        customColorField = FebTextField(
            x = contentX + 10,
            y = FebModGui.TOP_BAR_HEIGHT + 150,
            width = 180,
            height = 22,
            placeholder = "#RRGGBB or #RRGGBBAA",
            initialValue = ColorUtils.toHex(ESPConfig.activeColor, true),
            maxLength = 9
        )

        addWidget(customColorField!!)

        useCustomColorButton = FebButton(
            x = contentX + 10,
            y = FebModGui.TOP_BAR_HEIGHT + 178,
            width = 180,
            height = 22,
            message = Component.literal("Use your own!"),
            font = parent.font,
            onPress = {
                val value = customColorField?.getValue().orEmpty()

                runCatching {
                    ColorUtils.fromHex(value)
                }.onSuccess { color ->
                    customMode = true
                    ESPConfig.setColor(color)
                    refreshSelection()
                }
            }
        )

        addWidget(useCustomColorButton!!)

        refreshSelection()
    }

    override fun renderContent(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        delta: Float
    ) {
        renderSubtitle(
            graphics,
            "Select Color",
            FebModGui.TOP_BAR_HEIGHT + 44
        )

        renderSubtitle(
            graphics,
            "Custom HEX Color",
            FebModGui.TOP_BAR_HEIGHT + 130
        )
    }

    override fun onClose() {
        customColorField = null
        useCustomColorButton = null
        presetButtons.clear()
    }
}