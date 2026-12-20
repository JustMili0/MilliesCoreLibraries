package net.justmili.mcl.core.mixin.client.model;

import net.justmili.mcl.v1.client.events.HumanoidPoseEvents;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft./*? if >= 1.21.2 {*//*client.renderer.entity.state.HumanoidRenderState*//*?} else {*/world.entity.LivingEntity/*?}*/;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Final
    @Shadow
    public ModelPart rightArm;

    @Final
    @Shadow
    public ModelPart leftArm;

    @Inject(method = "poseRightArm", at = @At("RETURN"))
    private void corelibs$poseRightArm(/*? if >= 1.21.2 {*//*HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ state, CallbackInfo ci) {
        HumanoidPoseEvents.POSE_ARM.invoker().onPoseArm((HumanoidModel<?>) (Object) this, state, this.rightArm, HumanoidArm.RIGHT);
    }

    @Inject(method = "poseLeftArm", at = @At("RETURN"))
    private void corelibs$poseLeftArm(/*? if >= 1.21.2 {*//*HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ state, CallbackInfo ci) {
        HumanoidPoseEvents.POSE_ARM.invoker().onPoseArm((HumanoidModel<?>) (Object) this, state, this.leftArm, HumanoidArm.LEFT);
    }
}