package net.ookasamoti.submerged.statement.impl;

import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.ookasamoti.submerged.statement.api.ClearableIdList;
import net.ookasamoti.submerged.statement.api.MutableStateManager;
import net.ookasamoti.submerged.statement.api.RefreshableStateManager;
import net.ookasamoti.submerged.statement.api.SubmergedStateRefresher;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class SubmergedStateRefresherImpl implements SubmergedStateRefresher {
    @Override
    @SuppressWarnings("unchecked")
    public <V extends Comparable<V>> Collection<BlockState> addBlockProperty(
            Block owner,
            Property<@org.jetbrains.annotations.NotNull V> property,
            V defaultValue
    ) {
        StateDefinition<Block, @org.jetbrains.annotations.NotNull BlockState> stateDefinition = owner.getStateDefinition();
        MutableStateManager<Block, BlockState> mutable =
                (MutableStateManager<Block, BlockState>) stateDefinition;
        RefreshableStateManager<Block, BlockState> refreshable =
                (RefreshableStateManager<Block, BlockState>) stateDefinition;

        // ここは BlockState の参照ではなく、値をコピーして退避する
        Map<Property<?>, Comparable<?>> oldDefaultValues = new java.util.LinkedHashMap<>(owner.defaultBlockState().getValues());

        boolean changed = mutable.submerged$addProperty(property);
        if (!changed) {
            return Collections.emptyList();
        }

        refreshable.submerged$reconstructStateList();

        BlockState newDefaultState = null;
        for (BlockState candidate : owner.getStateDefinition().getPossibleStates()) {
            boolean matches = true;

            for (Map.Entry<Property<?>, Comparable<?>> entry : oldDefaultValues.entrySet()) {
                Property<?> p = entry.getKey();
                Comparable<?> v = entry.getValue();

                if (!candidate.hasProperty(p)) {
                    matches = false;
                    break;
                }

                Comparable<?> candidateValue = candidate.getValues().get(p);
                if (!v.equals(candidateValue)) {
                    matches = false;
                    break;
                }
            }

            if (matches) {
                Comparable<?> newPropertyValue = candidate.getValues().get(property);
                if (defaultValue.equals(newPropertyValue)) {
                    newDefaultState = candidate;
                    break;
                }
            }
        }

        if (newDefaultState == null) {
            throw new IllegalStateException("Failed to locate reconstructed default state for " + owner);
        }

        ((net.ookasamoti.submerged.mixin.statement.BlockDefaultStateInvoker) owner)
                .submerged$invokeRegisterDefaultState(newDefaultState);

        return Collections.emptyList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Collection<BlockState> removeBlockProperty(Block owner, Property<?> property) {
        StateDefinition<Block, @org.jetbrains.annotations.NotNull BlockState> stateDefinition = owner.getStateDefinition();
        MutableStateManager<Block, BlockState> mutable =
                (MutableStateManager<Block, BlockState>) stateDefinition;
        RefreshableStateManager<Block, BlockState> refreshable =
                (RefreshableStateManager<Block, BlockState>) stateDefinition;

        boolean changed = mutable.submerged$removeProperty(property);
        if (!changed) {
            return Collections.emptyList();
        }

        refreshable.submerged$reconstructStateList();
        return Collections.emptyList();
    }

    @Override
    public void reorderBlockStates() {
        ((ClearableIdList) Block.BLOCK_STATE_REGISTRY).submerged$clear();

        IdMapper<BlockState> neoForgeMap = submerged$getNeoForgeBlockStateIdMap();
        submerged$clearNeoForgeBlockStateIdMap(neoForgeMap);

        for (Block block : BuiltInRegistries.BLOCK) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                Block.BLOCK_STATE_REGISTRY.add(state);
                neoForgeMap.add(state);
            }
        }

        for (Block block : BuiltInRegistries.BLOCK) {
            block.getStateDefinition().getPossibleStates().forEach(state -> {
                if (state instanceof net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase base) {
                    base.initCache();
                }
            });
        }

        DebugLevelSource.initValidStates();
    }

    @SuppressWarnings("unchecked")
    private static IdMapper<BlockState> submerged$getNeoForgeBlockStateIdMap() {
        try {
            Class<?> callbacksClass = Class.forName(
                    "net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks$BlockCallbacks"
            );
            Field field = callbacksClass.getDeclaredField("BLOCKSTATE_TO_ID_MAP");
            field.setAccessible(true);
            return (IdMapper<BlockState>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to access NeoForge blockstate id map", e);
        }
    }

    private static void submerged$clearNeoForgeBlockStateIdMap(IdMapper<BlockState> map) {
        try {
            Method clear = map.getClass().getDeclaredMethod("clear");
            clear.setAccessible(true);
            clear.invoke(map);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to clear NeoForge blockstate id map", e);
        }
    }
}