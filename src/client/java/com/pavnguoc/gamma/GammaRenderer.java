package com.pavnguoc.gamma;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class GammaRenderer {
    private static final int FULL_BRIGHT = 0xF000F0;

    public static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || VirtualPairState.boundLever == null) return;

        Vec3 camPos = context.levelState().cameraRenderState.pos;
        drawSlot(client, context, camPos, VirtualPairState.leftAnchor, VirtualPairState.leftItem);
        drawSlot(client, context, camPos, VirtualPairState.rightAnchor, VirtualPairState.rightItem);
    }

    private static void drawSlot(
        Minecraft client, LevelRenderContext context,
        Vec3 camPos, BlockPos anchor, ItemStack stack
    ) {
        if (anchor == null || stack == null || stack.isEmpty()) return;

        ItemStackRenderState state = new ItemStackRenderState();
        client.getItemModelResolver().updateForTopItem(
            state, stack, ItemDisplayContext.FIXED, client.level, null, 0
        );

        PoseStack matrices = context.poseStack();
        matrices.pushPose();
        matrices.translate(
            anchor.getX() + 0.5 - camPos.x,
            anchor.getY() + 0.5 - camPos.y,
            anchor.getZ() + 0.5 - camPos.z
        );
        matrices.scale(0.65f, 0.65f, 0.65f);
        state.submit(matrices, context.submitNodeCollector(), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        matrices.popPose();
    }
}
