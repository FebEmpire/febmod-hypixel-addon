package com.feb.addon

import com.feb.addon.command.Commands
import com.feb.addon.command.WhereAmICommand
import com.feb.addon.feature.Features
import com.feb.addon.feature.dungeons.DungeonsRegister
import com.feb.addon.ui.HypixelTab
import com.feb.addon.utils.rotation.RotationTestRunner
import com.feb.addon.utils.rotation.RotationUtils
import com.feb.mod.addon.AddonConfig
import com.feb.mod.addon.AddonContext
import com.feb.mod.addon.FebAddon
import com.feb.mod.ui.gui.FebModGui
import com.feb.mod.ui.gui.tabs.FebTab
import com.feb.addon.command.failsafe.*
import com.feb.addon.config.Config
import com.feb.addon.ui.hud.DebugHud
import com.feb.addon.pathfinder.PathHighlighter
import com.feb.mod.api.event.events.RenderFrameEvent
import com.ibm.icu.impl.locale.LocaleValidityChecker

class HypixelAddon : FebAddon {
    private lateinit var context: AddonContext

    lateinit var config: AddonConfig<HypixelConfig>

    override fun initialize(context: AddonContext) {
        this.context = context
        config = context.config(HypixelConfig())
        Features.registerAll(config, context)
        DungeonsRegister.registerAll(context)
        RotationUtils.init(context)
        Config.registerAll()
        Commands.registerAll(context.commands)
        FailsafeCommands.register(context.commands)
        RotationTestRunner.init(context)
        DebugHud.initialize(context, config.current.debugHudEnabled)
        WhereAmICommand.register(context.commands)
        context.events.on<RenderFrameEvent> {
            PathHighlighter.render()
        }
        println("Hypixel addon loaded")
    }

    override fun unload() {
        println("Hypixel addon unloaded")
    }

    override fun createTab(screen: FebModGui): FebTab {
        return HypixelTab(config, context)
    }
}