package com.bluedragonmc.interactions.rules.base

import com.bluedragonmc.interactions.BlockSet
import com.bluedragonmc.interactions.PlacementRule
import com.bluedragonmc.interactions.plus
import com.bluedragonmc.interactions.util.*
import net.minestom.server.coordinate.BlockVec
import net.minestom.server.instance.Instance
import net.minestom.server.instance.block.Block
import net.minestom.server.utils.Direction

/**
 * Base for face-attached crystal clusters (amethyst buds/clusters and ice crystals).
 * Populates a `facing` property pointing away from the clicked face, `waterlogged`,
 * and requiring support from a connected solid block with a full face.
 */
abstract class CrystalClusterPlacementRule(blocks: BlockSet) : PlacementRule(blocks) {
    init {
        onPlace {
            val facing = blockFace.toDirection()
            if (!canSurvive(instance, blockPosition, facing)) {
                isCancelled = true
                return@onPlace
            }
            block = Waterlogged.apply(
                block.withProperty(States.FACING, facing.name.lowercase()),
                instance,
                blockPosition,
            )
        }

        onUpdate {
            val facing = directionOf(block.getProperty(States.FACING)!!)
            if (fromFace == facing.opposite().blockFace && !canSurvive(instance, blockPosition, facing)) {
                destroy()
            }
        }
    }

    private fun canSurvive(instance: Instance, position: BlockVec, facing: Direction): Boolean {
        val supportPosition = position.relative(facing.opposite().blockFace)
        val support = instance.getBlockOrAir(supportPosition)
        if (support in EXCLUDED_SUPPORTS) return false
        return Support.canSupportRigidBlock(instance, supportPosition, facing.blockFace)
    }

    private companion object {
        // These blocks cannot support crystal blocks even though their collision shapes would otherwise qualify.
        val EXCLUDED_SUPPORTS: BlockSet =
            BlockSet.from(Block.BIG_DRIPLEAF, Block.CHORUS_FLOWER, Block.LIGHT) +
                BlockSet.fromTag("minecraft:leaves")
    }
}
