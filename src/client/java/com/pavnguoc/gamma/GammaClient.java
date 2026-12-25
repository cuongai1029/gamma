package com.pavnguoc.gamma;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class GammaClient implements ClientModInitializer {
    private static KeyMapping keyLeftWins;
    private static KeyMapping keyRightWins;

    @Override
    public void onInitializeClient() {
        keyLeftWins = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.gamma.left_wins", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.gamma"
        ));
        keyRightWins = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.gamma.right_wins", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.gamma"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (keyLeftWins.consumeClick()) {
                VirtualTierRoller.currentMode = VirtualTierRoller.Mode.LEFT_WINS;
                VirtualPairState.armingLever = true;
                client.player.displayClientMessage(Component.literal("[Gamma] G: Trái > Phải"), true);
            }
            while (keyRightWins.consumeClick()) {
                VirtualTierRoller.currentMode = VirtualTierRoller.Mode.RIGHT_WINS;
                VirtualPairState.armingLever = true;
                client.player.displayClientMessage(Component.literal("[Gamma] H: Phải > Trái"), true);
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide()) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            if (!(world.getBlockState(pos).getBlock() instanceof LeverBlock)) return InteractionResult.PASS;

            if (VirtualPairState.armingLever || VirtualPairState.boundLever == null) {
                Vec3 look = player.getLookAngle();
                int sx = Math.abs(look.x) > Math.abs(look.z) ? 0 : 1;
                int sz = sx == 0 ? 1 : 0;
                VirtualPairState.bindLever(pos, new BlockPos(sx, 0, sz));
            }

            if (pos.equals(VirtualPairState.boundLever)) {
                var rolled = VirtualTierRoller.rollPair();
                VirtualPairState.leftItem = rolled.left();
                VirtualPairState.leftRank = rolled.leftRank();
                VirtualPairState.rightItem = rolled.right();
                VirtualPairState.rightRank = rolled.rightRank();
            }
            return InteractionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(GammaRenderer::render);
    }
}
