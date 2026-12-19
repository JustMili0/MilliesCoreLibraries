package net.justmili.mcl.v2.lib.util.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.justmili.mcl.v1.lib.util.client.GameUtil;
import net.justmili.mcl.v2.lib.util.common.Maths;
import net.justmili.mcl.v2.lib.util.common.search.SearchAlgorithms;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

import java.util.function.Predicate;

//? if < 1.21.11 {
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
//?} elif < 26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
*///?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
*///?}
//? if >= 26.2 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
*///?} else {
import com.mojang.blaze3d.vertex.VertexConsumer;
//?}
//? if < 1.21.11 {
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
//?} else {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
*///?}
//? if >= 1.21.11 < 26.2 {
/*import net.minecraft.client.renderer.ShapeRenderer;
*///?}

/**
 * Outlines a whole group of connected blocks instead of just the one the player is looking at.
 * Does not outline every single block individually in group, only the group as a whole.
 * Call {@link #render} from the block outline event and return what it gives back.
 * <p>
 * The group is cached per instance and refreshed every 10 ticks or when the targeted block changes.
 */
@SuppressWarnings("unused")
@Environment(EnvType.CLIENT)
public class BlockGroupOutlineRenderer {
    private Predicate<BlockState> stateTest;
    private float a, r, g, b;
    private int maxRadius, maxSize;
    private boolean shouldRenderOriginal;
    private BlockPos originCache;
    private long tickBucketCache;
    private VoxelShape shapeCache;

    /**
     * Creates an outliner of every block connected to the targeted one that passes stateTest.
     * <p>
     * maxRadius and maxSize are passed to the search, color and opacity go from 0 to 1.
     */
    public BlockGroupOutlineRenderer(Predicate<BlockState> stateTest, float a, float r, float g, float b, int maxRadius, int maxSize, boolean shouldRenderOriginal) {
        this.stateTest = stateTest;
        this.a = a;
        this.r = r;
        this.g = g;
        this.b = b;
        this.maxRadius = maxRadius;
        this.maxSize = maxSize;
        this.shouldRenderOriginal = shouldRenderOriginal;
    }

    /**
     * Creates an outliner with default outline color and opacity. See the constructor with color.
     */
    public BlockGroupOutlineRenderer(Predicate<BlockState> stateTest, int maxRadius, int maxSize, boolean shouldRenderOriginal) {
        this(stateTest, 0.4f, 0f, 0f, 0f, maxRadius, maxSize, shouldRenderOriginal);
    }

    /**
     * Outlines the group of the targeted block. Callers decide if it should show at all, this only draws.
     * <p>
     * If the targeted block is on its own and there is nothing to group, only the vanilla block outline is rendered.
     *
     * @return true to let vanilla draw its own outline, false to cancel it.
     */
    public boolean render(/*? if >= 26.1 {*//*LevelRenderContext*//*?} else {*/WorldRenderContext/*?}*/ context, /*? if >= 1.21.11 {*//*BlockOutlineRenderState*//*?} else {*/WorldRenderContext.BlockOutlineContext/*?}*/ outline) {
        var player = GameUtil.getPlayer();
        var level = GameUtil.getLevel();
        if (level == null || player == null) return true;

        var pose = context./*? if >= 26.1 {*//*poseStack()*//*?} elif >= 1.21.11 {*//*matrices()*//*?} else {*/matrixStack()/*?}*/;
        var pos = outline./*? if >= 1.21.11 {*//*pos()*//*?} else {*/blockPos()/*?}*/;
        var camera = /*? if >= 26.1 {*//*context.levelState().cameraRenderState.pos*//*?} elif >= 1.21.11 {*//*context.worldState().cameraRenderState.pos*//*?} else {*/new Vec3(outline.cameraX(), outline.cameraY(), outline.cameraZ())/*?}*/;
        //? if >= 26.2 {
        /*var collector = context.submitNodeCollector();
        var lines = RenderTypes.lines();
        *///?} else {
        var source = context./*? if >= 26.1 {*//*bufferSource()*//*?} else {*/consumers()/*?}*/;
        //? if < 1.21.11 {
        if (pose == null || source == null) return true;
        //?}
        var lines = source.getBuffer(/*? if >= 1.21.11 {*//*RenderTypes*//*?} else {*/RenderType/*?}*/.lines());
        //?}

        var shape = getCachedShape(level, player, pos, level.getBlockState(pos));
        if (shape == null) return true; // single block, vanilla outline is fine

        renderOutlineShape(pose, lines, /*? if >= 26.2 {*//*collector, *//*?}*/shape, -camera.x, -camera.y, -camera.z);
        return shouldRenderOriginal;
    }

    // Draw group outlines
    private void renderOutlineShape(PoseStack pose, /*? if < 26.2 {*/VertexConsumer/*?} else {*//*RenderType*//*?}*/ lines, /*? if >= 26.2 {*//*SubmitNodeCollector collector, *//*?}*/VoxelShape shape, double cameraX, double cameraY, double cameraZ) {
        //? if >= 1.21.11 {
        /*var lineWidth = GameUtil.getWindow().getAppropriateLineWidth();
        var color = ARGB.colorFromFloat(a, r, g, b);
        *///?}

        //? if < 1.21.11 {
        LevelRenderer.renderShape(pose, lines, shape, cameraX, cameraY, cameraZ, r, g, b, a);
        //?} elif < 26.2 {
        /*ShapeRenderer.renderShape(pose, lines, shape, cameraX, cameraY, cameraZ, color, lineWidth);
        *///?} else {
        /*pose.pushPose();
        pose.translate(cameraX, cameraY, cameraZ);
        collector.submitShapeOutline(pose, shape, lines, color, lineWidth, false);
        pose.popPose();
        *///?}
    }

    // Get cached group shape, rebuild it every 10 ticks or if the targeted block changed
    private VoxelShape getCachedShape(ClientLevel level, LocalPlayer player, BlockPos origin, BlockState state) {
        long tickBucket = Maths.floorDiv(level.getGameTime(), 10); // refresh at most every 10 ticks
        if (!origin.equals(originCache) || tickBucket != tickBucketCache) {
            originCache = origin.immutable();
            tickBucketCache = tickBucket;
            shapeCache = buildOutlineShape(level, player, origin, state);
        }
        return shapeCache;
    }

    // Get shape of block group
    private VoxelShape buildOutlineShape(ClientLevel level, LocalPlayer player, BlockPos origin, BlockState state) {
        var found = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, origin, stateTest, maxRadius, maxSize);
        if (found.isEmpty()) return null;

        var collision = CollisionContext.of(player);
        var shape = state.getShape(level, origin, collision).move(origin.getX(), origin.getY(), origin.getZ());
        for (var pos : found) {
            shape = Shapes.or(shape, level.getBlockState(pos).getShape(level, pos, collision).move(pos.getX(), pos.getY(), pos.getZ()));
        }
        return shape;
    }

    public BlockGroupOutlineRenderer setStateTest(Predicate<BlockState> stateTest) {
        this.stateTest = stateTest;
        originCache = null;
        return this;
    }

    public BlockGroupOutlineRenderer setColor(float a, float r, float g, float b) {
        this.a = a;
        this.r = r;
        this.g = g;
        this.b = b;
        return this;
    }

    public BlockGroupOutlineRenderer setBounds(int maxRadius, int maxSize) {
        this.maxRadius = maxRadius;
        this.maxSize = maxSize;
        originCache = null;
        return this;
    }

    public BlockGroupOutlineRenderer shouldRenderOriginalOutline(boolean shouldRenderOriginal) {
        this.shouldRenderOriginal = shouldRenderOriginal;
        return this;
    }
}