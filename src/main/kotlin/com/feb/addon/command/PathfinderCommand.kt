package com.feb.addon.command

import com.feb.addon.pathfinder.AStarPathfinder
import com.feb.addon.pathfinder.PathHighlighter
import com.feb.mod.api.command.CommandApi
import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos

object PathfinderCommand {

    private val pathfinder = AStarPathfinder()

    fun register(commands: CommandApi) {
        commands.register("pathfind") {
            val args = it.args

            if (args.size < 3) {
                println("Usage: .pathfind <x> <y> <z>")
                return@register
            }

            val x = args[0].toIntOrNull()
            val y = args[1].toIntOrNull()
            val z = args[2].toIntOrNull()

            if (x == null || y == null || z == null) {
                println("Invalid coordinates. Use integers.")
                return@register
            }

            execute(BlockPos(x, y, z))
        }
    }

    private fun execute(goal: BlockPos) {
        val mc = Minecraft.getInstance()
        val player = mc.player
        val world = mc.level

        if (player == null || world == null) {
            println("[Pathfinder] Player or world is null")
            return
        }

        val start = player.blockPosition()

        println("[Pathfinder] Starting search")
        println("[Pathfinder] Start: $start")
        println("[Pathfinder] Goal: $goal")

        PathHighlighter.clear()

        val path = pathfinder.findPath(world, start, goal)

        println("[Pathfinder] Returned ${path.size} nodes")

        if (path.isEmpty()) {
            println("[Pathfinder] No path found")
            return
        }

        println("[Pathfinder] Actual endpoint: ${path.last()}")
        PathHighlighter.setPath(path)

        println("[Pathfinder] Path set in highlighter")
    }
}