package net.justmili.mcl.v1.common.configlib

import net.justmili.mcl.v1.common.configlib.converter.OldConfigLoader
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.serializers.*
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync
import net.justmili.mcl.v1.common.events.MConfigEvents
import net.justmili.mcl.v1.common.resources.util.IdUtil
import net.justmili.mcl.v1.common.util.Platform
import net.minecraft.server.MinecraftServer
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.io.path.exists
import kotlin.io.path.nameWithoutExtension

class MConfigLoader(val modId: String, val environment: ConfigEnv, val format: ConfigFormat, val customFileName: String?, val createSubDirectory: Boolean) {
    private val serializer = getSerializer(format)
    private var convertLoader: OldConfigLoader? = null
    val root = CategoryItem("root", null)
    val path: Path
    val sync: MConfigSync?

    init {
        val configDir = Platform.CONFIG_DIR
        val directory = if (createSubDirectory) configDir.resolve(modId) else configDir
        val usesSuffix = customFileName != null || !createSubDirectory
        val fileName = customFileName ?: modId

        this.path = getPath(directory, fileName, environment.get(), format.get(), usesSuffix)
        if (!CLAIMED_PATHS.add(path)) MConfigLogger.pathInUse(path)

        // The id is the same on both sides as long as both have the same mod and file name
        this.sync = if (environment == ConfigEnv.COMMON_PREFER_SERVER) MConfigSync(IdUtil.asIdOf(modId, path.nameWithoutExtension), root, path) else null
        LOADERS.add(this)
    }

    internal fun reloadFile(server: MinecraftServer?): Boolean {
        val success = if (path.exists()) tryRead() else tryWrite()
        if (success) sync?.sendToAll(server)
        return success
    }

    internal fun tryWrite(): Boolean {
        val success = synchronized(path) { serializer.write(path, root) }
        MConfigEvents.WRITE_POST.invoker().onWrite(this, success)
        return success
    }

    internal fun tryRead(): Boolean {
        val success = synchronized(path) { serializer.read(path, root) }
        MConfigEvents.READ_POST.invoker().onRead(this, success)
        return success
    }

    internal fun buildOrLoad() {
        serializer.validate(path, root)
        if (path.exists()) {
            if (tryRead()) tryWrite()
        } else {
            convertLoader?.importInto(root)
            if (tryWrite()) convertLoader?.deleteConverted()
        }
        convertLoader = null
        MConfigEvents.LOAD_POST.invoker().onLoad(this)
    }

    internal fun addForConversion(oldPath: Path, deleteOldFile: Boolean) {
        val oldConfigs = convertLoader ?: OldConfigLoader().also { this.convertLoader = it }
        oldConfigs.add(oldPath, deleteOldFile)
    }

    private fun getSerializer(format: ConfigFormat): ConfigIO {
        return when (format) {
            ConfigFormat.JSON -> JsonIO
            ConfigFormat.JSON5 -> Json5IO
            ConfigFormat.PROPERTIES -> PropertiesIO
            ConfigFormat.TOML -> TomlIO
        }
    }

    private fun getPath(directory: Path, fileName: String, envSuffix: String, extension: String, usesSuffix: Boolean): Path {
        val file = if (usesSuffix) "$fileName-$envSuffix" else envSuffix
        return directory.resolve(file + extension)
    }

    companion object {
        private val CLAIMED_PATHS = HashSet<Path>()
        private val LOADERS = CopyOnWriteArrayList<MConfigLoader>()

        internal fun reloadFiles(server: MinecraftServer) = reloadFiles(server, LOADERS.filter { it.environment != ConfigEnv.CLIENT })

        internal fun reloadFiles(server: MinecraftServer?, loaders: List<MConfigLoader>): Int {
            val successCount = loaders.count { it.reloadFile(server) }
            if (successCount > 0) MConfigLogger.reloaded(successCount)
            MConfigEvents.RELOAD_ALL_POST.invoker().onReload(server, loaders, successCount)
            return successCount
        }
    }
}