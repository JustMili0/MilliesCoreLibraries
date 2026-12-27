package net.justmili.mcl.v1.common.components.util

import com.mojang.datafixers.util.Either
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

/**
 * Shorthand helpers for text components.
 */
@Suppress("UNUSED")
object Text {

    /**
     * Creates a literal text component.
     *
     * Formats [string] with [args] if any are given.
     *
     * @param string text, can contain `%s` style format specifiers
     * @param args   values for the format specifiers
     */
    @JvmStatic
    fun text(string: String, vararg args: Any?): MutableComponent = Component.literal(parseArgs(string, *args))

    /**
     * Creates a literal text component with the obfuscated style. See [text].
     *
     * @param string text, can contain `%s` style format specifiers
     * @param args   values for the format specifiers
     */
    @JvmStatic
    fun obfuscate(string: String, vararg args: Any?): MutableComponent = text(string, *args).withStyle(ChatFormatting.OBFUSCATED)

    /**
     * Joins strings into one, separated by `, `.
     *
     * @param list strings to join
     */
    @JvmStatic
    fun listToString(list: List<String>) = list.joinToString(", ")

    /**
     * Creates a translatable text component.
     *
     * @param string translation key
     * @param args   values to fill into the translation
     */
    @JvmStatic
    fun translate(string: String, vararg args: Any?): MutableComponent = Component.translatable(string, *args)

    //? if >= 1.20.3 {
    /*/**
     * Creates a translatable text component. See [translate].
     *
     * The arguments are escaped by the game.
     *
     * @param string translation key
     * @param args   values to fill into the translation
     */
    @JvmStatic
    fun safeTranslate(string: String, vararg args: Any?): MutableComponent = Component.translatableEscape(string, *args)
    *///?}

    /**
     * Creates a translatable text component that uses [fallback] if the key has no translation.
     *
     * @param string   translation key
     * @param fallback text to use if the key has no translation
     * @param args     values to fill into the translation
     */
    @JvmStatic
    fun translateWithFallback(string: String, fallback: String, vararg args: Any?): MutableComponent = Component.translatableWithFallback(string, fallback, *args)

    /**
     * Converts [text] to a string if provided a component, otherwise returns the string.
     */
    @JvmStatic
    fun toString(text: Either<MutableComponent, String>): String = text.map({ it.string }, { it })

    /**
     * Converts [text] to a literal component if provided a string, otherwise returns the component.
     */
    @JvmStatic
    fun toLiteral(text: Either<MutableComponent, String>): MutableComponent = text.map({ it }, { Component.literal(it) })

    /**
     * Converts [text] to a translatable component if provided a string, otherwise returns the component.
     */
    @JvmStatic
    fun toLang(text: Either<MutableComponent, String>): MutableComponent = text.map({ it }, { Component.translatable(it) })

    private fun parseArgs(string: String, vararg args: Any?) = if (args.isEmpty()) string else string.format(*args)
}