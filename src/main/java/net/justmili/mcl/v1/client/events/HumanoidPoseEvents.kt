package net.justmili.mcl.v1.client.events

import com.mojang.blaze3d.vertex.PoseStack
import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack

import net.minecraft./*? if >= 1.21.2 {*//*client.renderer.entity.state.HumanoidRenderState*//*?} else {*/world.entity.LivingEntity/*?}*/ as ArmState

object HumanoidPoseEvents {

    @JvmField
    val POSE_ARM: Event<PoseArm> = EventFactory.createArrayBacked(PoseArm::class.java) { callbacks -> { model, state, armModel, arm ->
            for (event in callbacks) event.onPoseArm(model, state, armModel, arm)
        }
    }

    @JvmField
    val POSE_HELD_ITEM: Event<PoseItem> = EventFactory.createArrayBacked(PoseItem::class.java) { callbacks -> { pose, entity, stack, arm ->
            for (event in callbacks) event.onPoseItem(pose, entity, stack, arm)
        }
    }

    //? if < 1.21.2 {
    @JvmStatic
    fun ArmState.getItemHeldByArm(arm: HumanoidArm): ItemStack =
        if (this.mainArm == arm) this.mainHandItem else this.offhandItem
    //?}

    fun interface PoseArm {
        fun onPoseArm(model: HumanoidModel<*>, state: ArmState, armModel: ModelPart, arm: HumanoidArm)
    }

    fun interface PoseItem {
        fun onPoseItem(pose: PoseStack, entity: LivingEntity, stack: ItemStack, arm: HumanoidArm)
    }
}