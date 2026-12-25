package com.pavnguoc.gamma;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.LeverBlock;
import org.lwjgl.glfw.GLFW;

public final class GammaClient implements ClientModInitializer {
    private static KeyMapping keyLeftWins;
    private static KeyMapping keyRightWins;

    private static final KeyMapping.Category CATEGORY =
        KeyMapping.Category.register(Identifier.fromNamespaceAndPath("gamma", "main"));

    @Override
    public void onInitializeClient() {
        keyLeftWins = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.gamma.left_wins", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY
        ));
        keyRightWins = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.gamma.right_wins", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (keyLeftWins.consumeClick()) {
                VirtualTierRoller.currentMode = VirtualTierRoller.Mode.LEFT_WINS;
                VirtualPairState.armingLever = true;
                client.player.sendOverlayMessage(Component.literal("[Gamma] G: Trái > Phải"));
            }
            while (keyRightWins.consumeClick()) {
                VirtualTierRoller.currentMode = VirtualTierRoller.Mode.RIGHT_WINS;
                VirtualPairState.armingLever = true;
                client.player.sendOverlayMessage(Component.literal("[Gamma] H: Phải > Trái"));
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide() || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            if (!(world.getBlockState(pos).getBlock() instanceof LeverBlock)) return InteractionResult.PASS;

            if (VirtualPairState.armingLever || VirtualPairState.boundLever == null) {
                Direction right = player.getDirection().getClockWise();
                VirtualPairState.bindLever(pos, new BlockPos(right.getStepX(), 0, right.getStepZ()));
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

        LevelRenderEvents.COLLECT_SUBMITS.register(GammaRenderer::render);
    }
}
