package net.ookasamoti.submerged.statement.util;

import net.minecraft.world.level.block.Block;

public interface SubmergedBlockStateExtensions<S> extends SubmergedStateExtensions<S> {
    default Block submerged$getBlock() {
        return null;
    }
}