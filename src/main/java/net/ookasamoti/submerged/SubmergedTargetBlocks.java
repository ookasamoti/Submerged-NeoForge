package net.ookasamoti.submerged;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

public final class SubmergedTargetBlocks {
    private static final Set<Block> TARGET_BLOCKS = Set.of(
            Blocks.STONECUTTER,
            Blocks.ENCHANTING_TABLE,
            Blocks.ANVIL,
            Blocks.GRINDSTONE
    );

    private SubmergedTargetBlocks() {
    }

    public static boolean shouldHaveWaterlogged(Block block) {
        return TARGET_BLOCKS.contains(block);
    }

    public static Set<Block> blocks() {
        return TARGET_BLOCKS;
    }
}