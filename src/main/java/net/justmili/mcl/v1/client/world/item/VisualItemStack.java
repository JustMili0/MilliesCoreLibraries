package net.justmili.mcl.v1.client.world.item;

import net.justmili.mcl.v1.common.world.util.ItemUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

//? if >= 26.1.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}

/**
 * A more version-compatible {@code ItemStackTemplate} for rendering item sprites.
 */
@SuppressWarnings("unused")
public final class VisualItemStack {
    private final ResourceLocation id;
    private final int seed;
    private final int count;
    private final Consumer<ItemUtil.CustomDataBuilder> data;
    private ItemStack stack = null;

    public VisualItemStack(ResourceLocation id) {
        this(id, 0, 1, null);
    }

    public VisualItemStack(ResourceLocation id, int seed, int count) {
        this(id, seed, count, null);
    }

    /**
     * @param data edits the rendered stack's data once when it is created. Can be {@code null}
     */
    public VisualItemStack(ResourceLocation id, int seed, int count, Consumer<ItemUtil.CustomDataBuilder> data) {
        this.id = id;
        this.seed = seed;
        this.count = count;
        this.data = data;
    }

    public void render(/*? if >= 26.1.2 {*//*GuiGraphicsExtractor*//*?} else {*/GuiGraphics/*?}*/ graphics, int x, int y) {
        //? if >= 26.1.2 {
        /*graphics.item(createItemStack(), x, y, this.seed);
         *///?} else {
        graphics.renderItem(createItemStack(), x, y, this.seed);
        //?}
    }

    private ItemStack createItemStack() {
        if (this.stack == null) {
            //? if >= 26.1.2 {
            /*this.stack = new ItemStack(Holder.direct(
                BuiltInRegistries.ITEM.getValue(this.id),
                DataComponentMap.builder()
                    .set(DataComponents.MAX_STACK_SIZE, 64)
                    .set(DataComponents.ITEM_MODEL, this.id)
                    .build()
            ),
                this.count,
                DataComponentPatch.EMPTY
            );
            *///?} else {
            this.stack = new ItemStack(BuiltInRegistries.ITEM./*? if >= 1.21.2 {*//*getValue*//*?} else {*/get/*?}*/(this.id), this.count);
            //?}

            if (this.data != null) this.data.accept(ItemUtil.customDataOf(this.stack));
        }

        return this.stack;
    }

    public ResourceLocation id() {
        return this.id;
    }
}