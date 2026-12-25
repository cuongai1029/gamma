package com.pavnguoc.gamma;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public final class VirtualPairState {
    public static boolean armingLever = false;
    public static BlockPos boundLever = null;
    public static BlockPos leftAnchor = null;
    public static BlockPos rightAnchor = null;

    public static ItemStack leftItem = ItemStack.EMPTY;
    public static ItemStack rightItem = ItemStack.EMPTY;
    public static int leftRank = 0;
    public static int rightRank = 0;

    public static void bindLever(BlockPos leverPos, BlockPos sideOffset) {
        boundLever = leverPos.immutable();
        leftAnchor = leverPos.offset(-sideOffset.getX(), 1, -sideOffset.getZ());
        rightAnchor = leverPos.offset(sideOffset.getX(), 1, sideOffset.getZ());
        armingLever = false;
    }
}
