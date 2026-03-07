package net.ookasamoti.submerged.mixin.statement;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.ookasamoti.submerged.statement.api.MutableStateManager;
import net.ookasamoti.submerged.statement.api.RefreshableStateManager;
import net.ookasamoti.submerged.statement.util.SubmergedStateExtensions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Mixin(StateDefinition.class)
public abstract class StateManagerMixin<O, S extends StateHolder<O, S>>
        implements MutableStateManager<O, S>, RefreshableStateManager<O, S> {

    @Shadow
    @Final
    @Mutable
    private ImmutableSortedMap<String, Property<?>> propertiesByName;

    @Shadow
    @Final
    @Mutable
    private ImmutableList<S> states;

    @Shadow
    public abstract O getOwner();

    @Unique
    private Function<O, S> submerged$stateValueFunction;

    @Unique
    private StateDefinition.Factory<O, S> submerged$valueFunction;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void submerged$captureConstructorArgs(
            Function<O, S> stateValueFunction,
            O owner,
            StateDefinition.Factory<O, S> valueFunction,
            Map<String, Property<?>> propertiesByName,
            CallbackInfo ci
    ) {
        this.submerged$stateValueFunction = stateValueFunction;
        this.submerged$valueFunction = valueFunction;
    }

    @Override
    public Map<String, Property<?>> submerged$getProperties() {
        return this.propertiesByName;
    }

    @Override
    public void submerged$setProperties(Map<String, Property<?>> properties) {
        this.propertiesByName = ImmutableSortedMap.copyOf(properties);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Unique
    private static boolean submerged$addEntryUnchecked(
            SubmergedStateExtensions<?> state,
            Property<?> property,
            Comparable<?> value
    ) {
        return ((SubmergedStateExtensions) state).submerged$addEntry((Property) property, value);
    }

    @Override
    public boolean submerged$addProperty(Property<?> property) {
        String name = property.getName();
        if (this.propertiesByName.containsKey(name)) {
            return false;
        }

        Map<String, Property<?>> newProperties = new LinkedHashMap<>(this.propertiesByName);
        newProperties.put(name, property);
        this.submerged$setProperties(newProperties);

        for (S state : this.states) {
            Comparable<?> defaultValue = property.getPossibleValues().iterator().next();
            submerged$addEntryUnchecked(
                    SubmergedStateExtensions.submerged$cast(state),
                    property,
                    defaultValue
            );
        }

        return true;
    }

    @Override
    public boolean submerged$removeProperty(Property<?> property) {
        String name = property.getName();
        if (!this.propertiesByName.containsKey(name)) {
            return false;
        }

        Map<String, Property<?>> newProperties = new LinkedHashMap<>(this.propertiesByName);
        newProperties.remove(name);
        this.submerged$setProperties(newProperties);

        for (S state : this.states) {
            SubmergedStateExtensions.<S>submerged$cast(state).submerged$removeEntry(property);
        }

        return true;
    }

    @Override
    public Map<Map<Property<?>, Comparable<?>>, S> submerged$getStateMap() {
        Map<Map<Property<?>, Comparable<?>>, S> result = new LinkedHashMap<>();
        for (S state : this.states) {
            result.put(SubmergedStateExtensions.<S>submerged$cast(state).submerged$getEntries(), state);
        }
        return result;
    }

    @Override
    public void submerged$setStateMap(Map<Map<Property<?>, Comparable<?>>, S> states) {
        this.states = ImmutableList.copyOf(states.values());
    }

    @Override
    public void submerged$reconstructStateList() {
        Supplier<S> supplier = () -> this.submerged$stateValueFunction.apply(this.getOwner());
        MapCodec<S> codec = MapCodec.of(Encoder.empty(), Decoder.unit(supplier));

        for (Property<?> property : this.propertiesByName.values()) {
            codec = submerged$appendPropertyCodec(codec, supplier, property.getName(), property);
        }

        final MapCodec<S> finalCodec = codec;
        Map<Map<Property<?>, Comparable<?>>, S> stateMap = Maps.newLinkedHashMap();
        List<S> stateList = Lists.newArrayList();
        Stream<List<Pair<Property<?>, Comparable<?>>>> stream = Stream.of(Collections.emptyList());

        for (Property<?> property : this.propertiesByName.values()) {
            stream = stream.flatMap(existing ->
                    property.getPossibleValues().stream().map(value -> {
                        List<Pair<Property<?>, Comparable<?>>> list = Lists.newArrayList(existing);
                        list.add(Pair.of(property, value));
                        return list;
                    })
            );
        }

        stream.forEach(entries -> {
            Reference2ObjectArrayMap<Property<?>, Comparable<?>> values = new Reference2ObjectArrayMap<>(entries.size());

            for (Pair<Property<?>, Comparable<?>> pair : entries) {
                values.put(pair.getFirst(), pair.getSecond());
            }

            S state = this.submerged$valueFunction.create(this.getOwner(), values, finalCodec);
            stateMap.put(values, state);
            stateList.add(state);
        });

        for (S state : stateList) {
            state.populateNeighbours(stateMap);
            SubmergedStateExtensions.<S>submerged$cast(state).submerged$initShapeCache();
        }

        this.states = ImmutableList.copyOf(stateList);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Unique
    private static <O, S extends StateHolder<O, S>, T extends Comparable<T>> MapCodec<S> submerged$appendPropertyCodec(
            MapCodec<S> propertyCodec,
            Supplier<S> holderSupplier,
            String fieldName,
            Property<@org.jetbrains.annotations.NotNull T> property
    ) {
        return com.mojang.serialization.Codec.mapPair(
                propertyCodec,
                property.valueCodec()
                        .fieldOf(fieldName)
                        .orElseGet((ops) -> {}, () -> property.value(holderSupplier.get()))
        ).xmap(
                pair -> (S) ((StateHolder<?, ?>) pair.getFirst()).setValue(property, ((Property.Value<@org.jetbrains.annotations.NotNull T>) pair.getSecond()).value()),
                state -> Pair.of(state, property.value(state))
        );
    }
}