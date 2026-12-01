package com.feb.addon.pathfinder

import com.feb.mod.api.render.RenderApi
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import java.awt.Color

object PathHighlighter {

    private var path = emptyList<BlockPos>()

    private val PATH_COLOR = Color(65, 165, 255, 200)

    fun setPath(nodes: List<BlockPos>) {
        path = nodes.toList()
    }

    fun clear() {
        path = emptyList()
    }

    fun render(esp: Boolean = false) {
        if (path.isEmpty()) return

        path.forEach { pos ->
            RenderApi.drawBlockPos(pos.below(), PATH_COLOR, esp)
        }

        path.zipWithNext().forEach { (a, b) ->
            RenderApi.drawLine(
                Vec3(a.x + 0.5, a.y - 0.5, a.z + 0.5),
                Vec3(b.x + 0.5, b.y - 0.5, b.z + 0.5),
                PATH_COLOR,
                esp,
                2f
            )
        }
    }
}
