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

    @JvmField
    val MODIFY_RESOLVED_MODEL: Event<ModifyResolvedModel> = EventFactory.createArrayBacked(ModifyResolvedModel::class.java) { callbacks -> { level, entity, stack, originalModel ->
        callbacks.fold(originalModel) { model, event -> event.onModifyResolvedModel(level, entity, stack, model) } }
    }

    @JvmField
    val MODIFY_MODEL: Event<ModifyModel> = EventFactory.createArrayBacked(ModifyModel::class.java) { callbacks -> { stack, originalModel, pose, context ->
        callbacks.fold(originalModel) { model, event -> event.onModifyModel(stack, model, pose, context) } }
    }

    @JvmField
    val MODIFY_ENTITY_ROTATION: Event<ModifyEntityRotation> = EventFactory.createArrayBacked(ModifyEntityRotation::class.java) { callbacks -> { entity, originalRot, partialTick ->
        callbacks.fold(originalRot) { rot, event -> event.onModifyRotation(entity, rot, partialTick) } }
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