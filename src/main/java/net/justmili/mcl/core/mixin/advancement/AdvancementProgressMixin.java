package net.justmili.mcl.core.mixin.advancement;

import net.justmili.mcl.v1.common.events.AdvancementEvents;
import net.minecraft.advancements.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*? if < 1.21.1 {*/import java.util.Map;/*?}*/

@Mixin(AdvancementProgress.class)
public class AdvancementProgressMixin {

    @Inject(method = "update", at = @At("TAIL"))
    private void corelibs$updateProgress(/*? if >= 1.21.1 {*//*AdvancementRequirements*//*?} else {*/Map<String, Criterion> criteria, String[][]/*?}*/ requirements, CallbackInfo ci) {
        AdvancementEvents.UPDATE_PROGRESS.invoker().onUpdateProgress((AdvancementProgress) (Object) this, /*? if >= 1.21.1 {*//*requirements.names()*//*?} else {*/criteria/*?}*/, requirements);
    }
}