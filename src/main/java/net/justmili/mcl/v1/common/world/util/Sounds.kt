package net.justmili.mcl.v1.common.world.util

import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block./*? if < 26.4 {*/SoundType/*?} else {*//*sounds.BlockSoundSet as SoundType*//*?}*/
import net.minecraft.world.level.block.state.BlockState

/**
 * Shorthand helpers for sounds.
 */
@Suppress("UNUSED")
object Sounds {

    /**
     * Gets the sound type of a block state.
     *
     * @param state state of the block
     * @param level level to read the sounds from
     *
     * @return sound type of the block
     */
    @JvmStatic
    fun of(state: BlockState, level: LevelReader): SoundType = /*? if < 26.4 {*/state.soundType/*?} else {*//*state.getSounds(level)*//*?}*/

    /**
     * Gets the break sound of a sound type.
     *
     * @param sound sound type of the block
     *
     * @return holder of the break sound, or `null` if there is none
     */
    @JvmStatic
    fun getBreakSound(sound: SoundType): Holder<SoundEvent>? = /*? if < 26.4 {*/BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound.breakSound)/*?} else {*//*sound.breakSound.orElse(null)*//*?}*/

    /**
     * Calculates a random pitch for a block sound. Mirrors vanilla game.
     *
     * @param sound sound type of the block
     *
     * @return float value of the pitch
     */
    @JvmStatic
    fun getBlockPch(sound: SoundType) = sound.pitch * 0.8f

    /**
     * Calculates a random volume for a block sound. Mirrors vanilla game.
     *
     * @param sound sound type of the block
     *
     * @return float value of the volume
     */
    @JvmStatic
    fun getBlockVol(sound: SoundType) = (sound.volume + 1f) / 2f
}