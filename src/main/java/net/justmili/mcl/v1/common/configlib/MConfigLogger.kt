package net.justmili.mcl.v1.common.configlib

import net.justmili.mcl.config.Config
import net.justmili.mcl.v1.common.configlib.options.ConfigOption
import net.justmili.mcl.v1.common.util.Platform
import net.minecraft.resources.ResourceLocation
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.nio.file.Path

internal object MConfigLogger {
    var LOGGER: Logger = LoggerFactory.getLogger(MConfigLoader::class.java)
    val IS_DEBUG: Boolean get() = Platform.IS_DEV_ENV || Config.enableDebug?.get() == true

    fun reloaded(count: Int) = info("Reloaded {} config(s)", false, count)
    fun encodeFail(option: ConfigOption<*>, reason: String) = warn("Could not encode option '{}' of '{}': {}", false, option.key, getName(option.path), reason)
    fun deleteFail(path: Path, reason: String? = "invalid") = warn("Could not delete file '{}': {}", false, getName(path), reason)
    fun invalidValue(option: ConfigOption<*>, key: String? = option.key) = warn("Invalid value for option '{}' in '{}'", false, key, getName(option.path))
    fun missingHolder(option: ConfigOption<*>, type: String, id: String) = warn("Missing {} '{}' for option '{}' of '{}'", false, type, id, option.key, getName(option.path))
    fun pathInUse(path: Path) = warn("File name '{}' already in use by a different file. They will overwrite eachother.", false, getName(path))
    fun readFail(path: Path, reason: String? = "invalid") = err("Could not read from file '{}': {}", false, getName(path), reason)
    fun syncFail(id: ResourceLocation, reason: String?) = err("Could not synchronize config '{}': {}", false, id, reason)

    private fun info(message: String, debugOnly: Boolean, vararg arguments: Any?) {
        if (!debugOnly || IS_DEBUG) LOGGER.info(message, *arguments)
    }

    private fun warn(message: String, debugOnly: Boolean, vararg arguments: Any?) {
        if (!debugOnly || IS_DEBUG) LOGGER.warn(message, *arguments)
    }

    private fun err(message: String, debugOnly: Boolean, vararg arguments: Any?) {
        if (!debugOnly || IS_DEBUG) LOGGER.error(message, *arguments)
    }

    private fun getName(path: Path): Path = Platform.CONFIG_DIR.relativize(path)
}