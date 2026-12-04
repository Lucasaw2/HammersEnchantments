package io.github.lucasaw2.hammersenchantments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import io.github.lucasaw2.hammersenchantments.mining.HammerAoe;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/**
 * Draws the outline of every extra block the hammer / Excavator shovel will break.
 * Forked from Just Hammers (ErrorMikey / Nanite, GPLv3).
 */
public class SelectionOutlineRender {

    public static void render(ClientLevel world, Camera camera, PoseStack poseStack, SubmitNodeCollector collector) {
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
        poseStack.translate(-camera.position().x(), -camera.position().y(), -camera.position().z());

        for (BlockPos pos : targets) {
            BlockState blockState = world.getBlockState(pos);
            VoxelShape renderShape = blockState.getVisualShape(world, pos, CollisionContext.empty());

            poseStack.pushPose();
            poseStack.translate(pos.getX(), pos.getY(), pos.getZ());
            // 26.1.2 has no submitShapeOutline: draw each edge of the shape as a line (black, width 4)
            collector.submitCustomGeometry(poseStack, RenderTypes.lines(), (pose, buffer) ->
                    renderShape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                        Vector3f normal = new Vector3f((float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1)).normalize();
                        buffer.addVertex(pose, (float) x1, (float) y1, (float) z1).setColor(0xFF000000).setNormal(pose, normal).setLineWidth(4f);
                        buffer.addVertex(pose, (float) x2, (float) y2, (float) z2).setColor(0xFF000000).setNormal(pose, normal).setLineWidth(4f);
                    }));
            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
