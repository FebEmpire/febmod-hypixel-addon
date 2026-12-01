package com.feb.addon.pathfinder

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.sqrt

class AStarPathfinder {

    private data class Node(
        val pos: BlockPos,
        val g: Double,
        val f: Double
    )

    private val maxSearchDistance = 64
    private val maxNodes = 30_000
    private val maxDrop = 3

    fun findPath(world: Level, start: BlockPos, goal: BlockPos): List<BlockPos> {
        if (start == goal) return listOf(start)

        val open = PriorityQueue<Node>(compareBy<Node> { it.f }.thenBy { it.g })
        val cameFrom = mutableMapOf<BlockPos, BlockPos>()
        val gScore = mutableMapOf(start to 0.0)
        val closed = mutableSetOf<BlockPos>()

        open.add(Node(start, 0.0, heuristic(start, goal)))

        var visited = 0

        while (open.isNotEmpty() && visited < maxNodes) {
            val currentNode = open.poll()
            val current = currentNode.pos

            if (current in closed) continue
            if (currentNode.g > (gScore[current] ?: Double.MAX_VALUE)) continue

            if (current == goal) {
                return reconstructPath(cameFrom, current)
            }

            closed.add(current)
            visited++

            for (neighbor in getNeighbors(world, current)) {
                if (neighbor in closed) continue

                val dx = abs(neighbor.x - start.x)
                val dz = abs(neighbor.z - start.z)

                if (dx > maxSearchDistance || dz > maxSearchDistance) continue

                val tentativeG = currentNode.g + movementCost(current, neighbor)

                if (tentativeG >= (gScore[neighbor] ?: Double.MAX_VALUE)) continue

                cameFrom[neighbor] = current
                gScore[neighbor] = tentativeG

                open.add(
                    Node(
                        neighbor,
                        tentativeG,
                        tentativeG + heuristic(neighbor, goal)
                    )
                )
            }
        }

        return emptyList()
    }

    private fun getNeighbors(world: Level, pos: BlockPos): List<BlockPos> {
        val result = mutableListOf<BlockPos>()

        val directions = listOf(
            0 to -1,
            0 to 1,
            -1 to 0,
            1 to 0,
            -1 to -1,
            -1 to 1,
            1 to -1,
            1 to 1
        )

        for ((dx, dz) in directions) {
            val diagonal = dx != 0 && dz != 0

            for (dy in listOf(1, 0, -1, -2, -3)) {
                val candidate = pos.offset(dx, dy, dz)

                if (!isWalkable(world, candidate)) continue

                if (diagonal) {
                    val sideA = pos.offset(dx, dy, 0)
                    val sideB = pos.offset(0, dy, dz)

                    if (!isWalkable(world, sideA) || !isWalkable(world, sideB)) {
                        continue
                    }
                }

                if (dy < 0 && abs(dy) > maxDrop) continue

                result.add(candidate)
                break
            }
        }

        return result
    }

    private fun isWalkable(world: Level, pos: BlockPos): Boolean {
        val feet = world.getBlockState(pos)
        val head = world.getBlockState(pos.above())
        val floor = world.getBlockState(pos.below())

        if (feet.blocksMotion() || head.blocksMotion()) return false
        if (!feet.fluidState.isEmpty || !head.fluidState.isEmpty) return false
        if (!floor.blocksMotion()) return false

        return true
    }

    private fun movementCost(from: BlockPos, to: BlockPos): Double {
        val dx = abs(to.x - from.x)
        val dz = abs(to.z - from.z)
        val dy = to.y - from.y

        val horizontal = if (dx == 1 && dz == 1) sqrt(2.0) else 1.0

        return horizontal + when {
            dy > 0 -> 1.2
            dy < 0 -> 1.0 + abs(dy) * 0.15
            else -> 0.0
        }
    }

    private fun heuristic(a: BlockPos, b: BlockPos): Double {
        val dx = abs(a.x - b.x)
        val dz = abs(a.z - b.z)
        val dy = abs(a.y - b.y)

        val diagonal = minOf(dx, dz)
        val straight = maxOf(dx, dz) - diagonal

        return diagonal * sqrt(2.0) + straight + dy
    }

    private fun reconstructPath(
        cameFrom: Map<BlockPos, BlockPos>,
        current: BlockPos
    ): List<BlockPos> {
        val path = mutableListOf(current)
        var node = current

        while (node in cameFrom) {
            node = cameFrom[node] ?: break
            path.add(node)
        }

        return path.reversed()
    }
}