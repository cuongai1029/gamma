package com.pavnguoc.gamma;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class GammaRenderer {
    public static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || VirtualPairState.boundLever == null) return;

        PoseStack matrices = context.matrixStack();
        MultiBufferSource consumers = context.consumers();
        if (matrices == null || consumers == null) return;

        Vec3 camPos = context.camera().getPosition();
        drawSlot(client, matrices, consumers, camPos, VirtualPairState.leftAnchor, VirtualPairState.leftItem);
        drawSlot(client, matrices, consumers, camPos, VirtualPairState.rightAnchor, VirtualPairState.rightItem);
    }

    private static void drawSlot(
        Minecraft client, PoseStack matrices, MultiBufferSource consumers,
        Vec3 camPos, BlockPos anchor, ItemStack stack
    ) {
        if (anchor == null || stack == null || stack.isEmpty()) return;

        matrices.pushPose();
        matrices.translate(
            anchor.getX() + 0.5 - camPos.x,
            anchor.getY() + 0.5 - camPos.y,
            anchor.getZ() + 0.5 - camPos.z
        );
        matrices.scale(0.65f, 0.65f, 0.65f);

        client.getItemRenderer().renderStatic(
            stack, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY, matrices, consumers, client.level, 0
        );
        matrices.popPose();
    }
}
