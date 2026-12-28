package net.justmili.mcl.v1.client.events

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Function

object BlockRenderEvents {

    @JvmField
    val MODIFY_BATCHED_MODEL: Event<ModifyBatchedModel> = EventFactory.createArrayBacked(ModifyBatchedModel::class.java) { callbacks -> { blockGetter, state, pos, originalModel ->
        callbacks.fold(originalModel) { model, event -> event.onModifyBatchedModel(blockGetter, state, pos, model) } }
    }

    fun interface ModifyBatchedModel {
        fun onModifyBatchedModel(blockGetter: BlockAndTintGetter, state: BlockState, pos: BlockPos, originalModel: BakedModel): BakedModel
    }
}