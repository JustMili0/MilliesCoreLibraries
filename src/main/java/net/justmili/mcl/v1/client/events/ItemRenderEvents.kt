package net.justmili.mcl.v1.client.events

import com.mojang.blaze3d.vertex.PoseStack
import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import org.joml.Quaternionf

object ItemRenderEvents {

    @JvmField val MODIFY_RESOLVED_MODEL: Event<ModifyResolvedModel> = EventFactory.createArrayBacked(ModifyResolvedModel::class.java) { callbacks -> { level, entity, stack, originalModel ->
            var originalModel = originalModel
            for (event in callbacks) {
                originalModel = event.onModifyResolvedModel(level, entity, stack, originalModel)
            }
            originalModel
        }
    }

    @JvmField val MODIFY_MODEL: Event<ModifyModel> = EventFactory.createArrayBacked(ModifyModel::class.java) { callbacks -> { stack, originalModel, pose, context ->
            var originalModel = originalModel
            for (event in callbacks) {
                originalModel = event.onModifyModel(stack, originalModel, pose, context)
            }
            originalModel
        }
    }

    @JvmField val MODIFY_ENTITY_ROTATION: Event<ModifyEntityRotation> = EventFactory.createArrayBacked(ModifyEntityRotation::class.java) { callbacks -> { entity, originalRot, partialTick ->
            var originalRot = originalRot
            for (event in callbacks) {
                originalRot = event.onModifyRotation(entity, originalRot, partialTick)
            }
            originalRot
        }
    }

    fun interface ModifyResolvedModel {
        fun onModifyResolvedModel(level: Level?, entity: LivingEntity?, stack: ItemStack, originalModel: BakedModel): BakedModel
    }

    fun interface ModifyModel {
        fun onModifyModel(stack: ItemStack, originalModel: BakedModel, pose: PoseStack, context: ItemDisplayContext): BakedModel
    }

    fun interface ModifyEntityRotation {
        fun onModifyRotation(entity: ItemEntity, originalRot: Quaternionf, partialTick: Float): Quaternionf
    }
}