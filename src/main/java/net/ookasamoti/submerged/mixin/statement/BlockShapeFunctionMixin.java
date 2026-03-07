package net.ookasamoti.submerged.mixin.statement;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mixin(Block.class)
public abstract class BlockShapeFunctionMixin {
    @Inject(
            method = "getShapeForEachState(Ljava/util/function/Function;)Ljava/util/function/Function;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void submerged$wrapShapeFunction(
            Function<BlockState, VoxelShape> shapeGetter,
            CallbackInfoReturnable<Function<BlockState, VoxelShape>> cir
    ) {
        Block self = (Block) (Object) this;
        List<Property<?>> originalProperties = List.copyOf(self.getStateDefinition().getProperties());

        Map<Map<Property<?>, Comparable<?>>, VoxelShape> lookup = self.getStateDefinition()
                .getPossibleStates()
                .stream()
                .collect(Collectors.toMap(
                        state -> submerged$extractKey(state, originalProperties),
                        shapeGetter
                ));

        cir.setReturnValue(state -> lookup.get(submerged$extractKey(state, originalProperties)));
    }

    @Inject(
            method = "getShapeForEachState(Ljava/util/function/Function;[Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/util/function/Function;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void submerged$wrapShapeFunctionWithProperties(
            Function<BlockState, VoxelShape> shapeGetter,
            Property<?>[] properties,
            CallbackInfoReturnable<Function<BlockState, VoxelShape>> cir
    ) {
        Block self = (Block) (Object) this;
        List<Property<?>> originalProperties = List.copyOf(self.getStateDefinition().getProperties());

        Map<Property<?>, Comparable<?>> fixedValues = Arrays.stream(properties)
                .collect(Collectors.toMap(
                        Function.identity(),
                        BlockShapeFunctionMixin::submerged$getFirstValue
                ));

        Map<Map<Property<?>, Comparable<?>>, VoxelShape> lookup = self.getStateDefinition()
                .getPossibleStates()
                .stream()
                .filter(state -> submerged$matchesFixedValues(state, fixedValues))
                .collect(Collectors.toMap(
                        state -> submerged$extractKey(state, originalProperties),
                        shapeGetter
                ));

        cir.setReturnValue(state -> {
            BlockState canonical = state;
            for (Map.Entry<Property<?>, Comparable<?>> entry : fixedValues.entrySet()) {
                canonical = submerged$setValueUnchecked(canonical, entry.getKey(), entry.getValue());
            }
            return lookup.get(submerged$extractKey(canonical, originalProperties));
        });
    }

    @Unique
    private static Map<Property<?>, Comparable<?>> submerged$extractKey(BlockState state, List<Property<?>> properties) {
        Map<Property<?>, Comparable<?>> key = new LinkedHashMap<>();
        for (Property<?> property : properties) {
            key.put(property, submerged$getValueUnchecked(state, property));
        }
        return key;
    }

    @Unique
    private static boolean submerged$matchesFixedValues(BlockState state, Map<Property<?>, Comparable<?>> fixedValues) {
        for (Map.Entry<Property<?>, Comparable<?>> entry : fixedValues.entrySet()) {
            Comparable<?> value = submerged$getValueUnchecked(state, entry.getKey());
            if (!Objects.equals(value, entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private static Comparable<?> submerged$getFirstValue(Property<?> property) {
        return property.getPossibleValues().getFirst();
    }

    @Unique
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Comparable<?> submerged$getValueUnchecked(BlockState state, Property<?> property) {
        return state.getValue((Property) property);
    }

    @Unique
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState submerged$setValueUnchecked(BlockState state, Property<?> property, Comparable<?> value) {
        return submerged$setValueTyped(state, (Property) property, value);
    }

    @Unique
    private static <T extends Comparable<T>> BlockState submerged$setValueTyped(
            BlockState state,
            Property<@org.jetbrains.annotations.NotNull T> property,
            Comparable<?> value
    ) {
        return state.setValue(property, property.getValueClass().cast(value));
    }
}