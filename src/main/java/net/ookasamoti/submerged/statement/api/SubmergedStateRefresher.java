package net.ookasamoti.submerged.statement.api;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.ookasamoti.submerged.statement.impl.SubmergedStateRefresherImpl;

import java.util.Collection;
import java.util.Collections;

public interface SubmergedStateRefresher {
    SubmergedStateRefresher INSTANCE = new SubmergedStateRefresherImpl();

    default <V extends Comparable<V>> Collection<BlockState> addBlockProperty(
            Block owner,
            Property<@org.jetbrains.annotations.NotNull V> property,
            V defaultValue
    ) {
        return Collections.emptyList();
    }

    default Collection<BlockState> removeBlockProperty(
            Block owner,
            Property<?> property
    ) {
        return Collections.emptyList();
    }

    default void reorderBlockStates() {
    }
}