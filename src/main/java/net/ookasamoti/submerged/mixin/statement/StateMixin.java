package net.ookasamoti.submerged.mixin.statement;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.ookasamoti.submerged.statement.util.SubmergedStateExtensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

@Mixin(StateHolder.class)
public abstract class StateMixin<S> implements SubmergedStateExtensions<S> {
    @Shadow
    @Final
    @Mutable
    private Reference2ObjectArrayMap<Property<?>, Comparable<?>> values;

    @Shadow
    @Mutable
    private Map<Property<?>, S[]> neighbours;

    @Shadow
    @Final
    @Mutable
    protected MapCodec<S> propertiesCodec;

    @Shadow
    public abstract void populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S> possibleStateMap);

    @Shadow
    public abstract <T extends Comparable<T>, V extends T> S setValue(Property<@org.jetbrains.annotations.NotNull T> property, V value);

    @Override
    public <T extends Comparable<T>> boolean submerged$addEntry(Property<@org.jetbrains.annotations.NotNull T> property, T value) {
        if (this.values.containsKey(property)) {
            return false;
        }

        Reference2ObjectArrayMap<Property<?>, Comparable<?>> newValues = new Reference2ObjectArrayMap<>(this.values);
        newValues.put(property, value);
        this.submerged$setEntries(newValues);
        return true;
    }

    @Override
    public boolean submerged$removeEntry(Property<?> property) {
        if (!this.values.containsKey(property)) {
            return false;
        }

        Reference2ObjectArrayMap<Property<?>, Comparable<?>> newValues = new Reference2ObjectArrayMap<>(this.values);
        newValues.remove(property);
        this.submerged$setEntries(newValues);
        return true;
    }

    @Override
    public void submerged$setEntries(Map<Property<?>, Comparable<?>> entries) {
        this.values = new Reference2ObjectArrayMap<>(entries);
    }

    @Override
    public void submerged$createWithTable(Map<Map<Property<?>, Comparable<?>>, S> states) {
        this.neighbours = null;
        this.populateNeighbours(states);
    }

    @Override
    public Object submerged$getCodec() {
        return this.propertiesCodec;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void submerged$setCodec(Object codec) {
        this.propertiesCodec = (MapCodec<S>) codec;
    }

    @Override
    public Map<Property<?>, Comparable<?>> submerged$getEntries() {
        return this.values;
    }

    @Override
    public <T extends Comparable<T>> S submerged$with(Property<@org.jetbrains.annotations.NotNull T> property, T value) {
        return this.setValue(property, value);
    }
}