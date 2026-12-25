package com.pavnguoc.gamma;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Random;

public final class VirtualTierRoller {
    public static final List<Item> TIERS = List.of(
        Items.DIRT,              // 1 - Đất
        Items.IRON_INGOT,        // 2 - Sắt
        Items.GOLD_INGOT,        // 3 - Vàng
        Items.EMERALD_BLOCK,     // 4 - Block Emerald
        Items.GOLD_BLOCK,        // 5 - Block Vàng
        Items.DIAMOND_BLOCK,     // 6 - Block Kim Cương
        Items.GILDED_BLACKSTONE, // 7 - Gilded Blackstone
        Items.MACE,              // 8 - Mace
        Items.TRIDENT            // 9 - Trident
    );

    public enum Mode { LEFT_WINS, RIGHT_WINS }

    public static Mode currentMode = Mode.LEFT_WINS;
    private static final Random RANDOM = new Random();

    public record PairResult(ItemStack left, int leftRank, ItemStack right, int rightRank) {}

    public static PairResult rollPair() {
        int a = RANDOM.nextInt(TIERS.size());
        int b = RANDOM.nextInt(TIERS.size());
        while (a == b) b = RANDOM.nextInt(TIERS.size());

        int high = Math.max(a, b);
        int low = Math.min(a, b);

        int leftIdx = (currentMode == Mode.LEFT_WINS) ? high : low;
        int rightIdx = (currentMode == Mode.LEFT_WINS) ? low : high;

        return new PairResult(
            new ItemStack(TIERS.get(leftIdx)), leftIdx + 1,
            new ItemStack(TIERS.get(rightIdx)), rightIdx + 1
        );
    }
}
