package net.ookasamoti.submerged.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({
        StonecutterBlock.class,
        AnvilBlock.class
})
public abstract class OverridePlacementMixin {
    @ModifyReturnValue(method = "getStateForPlacement", at = @At("RETURN"))
    private BlockState submerged$applyWaterlogged(BlockState original, BlockPlaceContext context) {
        if (original == null || !original.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return original;
        }

        boolean waterlogged = context.getLevel()
                .getFluidState(context.getClickedPos())
                .getType() == Fluids.WATER;

        return original.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
    }
}