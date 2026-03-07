package net.ookasamoti.submerged.statement.api;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.Map;

public interface RefreshableStateManager<O, S> {
    default void submerged$reconstructStateList() {
    }

    default Map<Map<Property<?>, Comparable<?>>, S> submerged$getStateMap() {
        return Map.of();
    }

    default void submerged$setStateMap(Map<Map<Property<?>, Comparable<?>>, S> states) {
    }
}