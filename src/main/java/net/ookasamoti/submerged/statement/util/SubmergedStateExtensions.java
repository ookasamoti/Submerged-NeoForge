package net.ookasamoti.submerged.statement.util;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Map;

public interface SubmergedStateExtensions<S> {
    default <T extends Comparable<T>> boolean submerged$addEntry(Property<@org.jetbrains.annotations.NotNull T> property, T value) {
        return false;
    }

    default boolean submerged$removeEntry(Property<?> property) {
        return false;
    }

    default void submerged$setEntries(Map<Property<?>, Comparable<?>> entries) {
    }

    default void submerged$createWithTable(Map<Map<Property<?>, Comparable<?>>, S> states) {
    }

    default Object submerged$getCodec() {
        return null;
    }

    default void submerged$setCodec(Object codec) {
    }

    default Map<Property<?>, Comparable<?>> submerged$getEntries() {
        return Map.of();
    }

    default <T extends Comparable<T>> S submerged$with(Property<@org.jetbrains.annotations.NotNull T> property, T value) {
        return null;
    }

    default void submerged$initShapeCache() {
    }

    @SuppressWarnings("unchecked")
    static <S> SubmergedStateExtensions<S> submerged$cast(StateHolder<?, ?> state) {
        return (SubmergedStateExtensions<S>) state;
    }
}