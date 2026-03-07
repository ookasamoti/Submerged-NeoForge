package net.ookasamoti.submerged.statement.api;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.Collection;
import java.util.Map;

public interface MutableStateManager<O, S> {
    default Map<String, Property<?>> submerged$getProperties() {
        return Map.of();
    }

    default void submerged$setProperties(Map<String, Property<?>> properties) {
    }

    default boolean submerged$addProperty(Property<?> property) {
        return false;
    }

    default boolean submerged$removeProperty(Property<?> property) {
        return false;
    }

    default Collection<Property<?>> submerged$getPropertyValues() {
        return this.submerged$getProperties().values();
    }
}