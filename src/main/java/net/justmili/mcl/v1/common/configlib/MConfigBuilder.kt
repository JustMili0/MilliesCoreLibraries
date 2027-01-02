package net.justmili.mcl.v1.common.configlib

import com.mojang.serialization.Codec
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.items.CommentItem
import net.justmili.mcl.v1.common.configlib.options.*
import net.justmili.mcl.v1.common.configlib.serializers.ConfigIO
import net.justmili.mcl.v1.common.events.MConfigEvents
import net.minecraft.core.Registry
import net.minecraft.server.MinecraftServer
import java.nio.file.Path
import java.util.function.Consumer

@Suppress("unused")
class MConfigBuilder @JvmOverloads constructor(val modId: String, val environment: ConfigEnv, val format: ConfigFormat, val customFileName: String? = null, val createSubDirectory: Boolean = false) {
    private val loader = MConfigLoader(modId, environment, format, customFileName, createSubDirectory)

    fun get() = this

    /**
     * Creates the root builder of this config.
     */
    fun create() = ConfigBuilder(loader, loader.root)

    /**
     * Creates the root builder of this config and passes it to [consumer].
     */
    fun create(consumer: Consumer<ConfigBuilder>): ConfigBuilder {
        val root = create()
        consumer.accept(root)
        return root
    }

    /**
     * Reloads the config values from file. Writes the file if it doesn't exist.
     *
     * Sends the config to all players if [environment] is [ConfigEnv.COMMON_PREFER_SERVER].
     *
     * Does nothing of sort if [server] is `null`.
     *
     * @return `true` if file was read or written successfully
     */
    fun reload(server: MinecraftServer?): Boolean {
        val success = loader.reloadFile(server)
        MConfigEvents.RELOAD_POST.invoker().onReload(server, success)
        return success
    }

    /**
     * TODO: write doc
     */
    @JvmOverloads
    fun tryConvertOldConfig(oldPath: String, deleteOldFile: Boolean = true): MConfigBuilder {
        loader.addForConversion(Path.of(oldPath), deleteOldFile)
        return this
    }

    open class ConfigBuilder(private val loader: MConfigLoader, private val category: CategoryItem) {

        open fun addComment(comment: String): ConfigBuilder {
            category.add(CommentItem(comment))
            return this
        }

        fun addCategory(name: String, content: Consumer<ConfigBuilder>): CategoryBuilder {
            val child = CategoryItem(name, null)
            category.add(child)
            content.accept(ConfigBuilder(loader, child))
            return CategoryBuilder(loader, category, child)
        }

        fun addBoolOption(key: String) = BooleanOptionBuilder(loader, category, key)
        fun addStringOption(key: String) = StringOptionBuilder(loader, category, key)
        fun addIntOption(key: String) = IntOptionBuilder(loader, category, key)
        fun addLongOption(key: String) = LongOptionBuilder(loader, category, key)
        fun addFloatOption(key: String) = FloatOptionBuilder(loader, category, key)
        fun addDoubleOption(key: String) = DoubleOptionBuilder(loader, category, key)
        fun <E : Enum<E>> addEnumOption(key: String, type: Class<E>) = EnumOptionBuilder(loader, category, key, type)
        fun addRgbColorOption(key: String) = RgbOptionBuilder(loader, category, key)
        fun addArgbColorOption(key: String) = ArgbOptionBuilder(loader, category, key)
        @JvmOverloads fun <E : Any> addListOption(key: String, codec: Codec<E>, collapse: Boolean = false) = ListOptionBuilder(loader, category, key, codec, collapse)
        fun <T : Any> addHolderSetOption(key: String, registry: Registry<T>) = HolderSetOptionBuilder(loader, category, key, registry)
        fun <T : Any> addOption(key: String, codec: Codec<T>) = CodecOptionBuilder(loader, category, key, codec)

        fun build() = loader.buildOrLoad()
    }

    class CategoryBuilder(loader: MConfigLoader, category: CategoryItem, private val child: CategoryItem) : ConfigBuilder(loader, category) {

        override fun addComment(comment: String): CategoryBuilder {
            child.comment = ConfigIO.joinComments(child.comment, comment)
            return this
        }
    }
}