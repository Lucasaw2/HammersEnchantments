package io.github.lucasaw2.hammersenchantments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import io.github.lucasaw2.hammersenchantments.mining.HammerAoe;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Draws the outline of every extra block the hammer / Excavator shovel will break.
 * Forked from Just Hammers (ErrorMikey / Nanite, GPLv3).
 */
public class SelectionOutlineRender {

    public static void render(ClientLevel world, Camera camera, PoseStack poseStack, MultiBufferSource buffers) {
        if (world == null) {
            return;
        }

        var player = Minecraft.getInstance().player;
        if (player == null || player.isShiftKeyDown()) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        int radius;
        int depth;
        if (tool.getItem() instanceof HammerItem hammer) {
            radius = hammer.getRadius();
            depth = hammer.getDepth();
        } else if (EnchantUtil.level(tool, ModEnchantments.EXCAVATOR) > 0) {
            radius = 3;
            depth = 1;
        } else {
            return;
        }

        HitResult hitResult = Minecraft.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult blockHit) || hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos origin = blockHit.getBlockPos();
        BlockState originState = world.getBlockState(origin);
        var targets = HammerAoe.targets(world, origin, originState, blockHit.getDirection(), tool, radius, depth);
        if (targets.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(-camera.getPosition().x(), -camera.getPosition().y(), -camera.getPosition().z());

        var lines = buffers.getBuffer(RenderType.lines());
        for (BlockPos pos : targets) {
            BlockState blockState = world.getBlockState(pos);
            VoxelShape renderShape = blockState.getVisualShape(world, pos, CollisionContext.empty());

            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
            LevelRenderer.renderVoxelShape(poseStack, lines, renderShape, 0, 0, 0, 0.0F, 0.0F, 0.0F, 0.4F, true);
            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
