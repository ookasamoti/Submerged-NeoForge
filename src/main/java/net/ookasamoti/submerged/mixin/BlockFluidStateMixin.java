package net.ookasamoti.submerged.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.ookasamoti.submerged.SubmergedTargetBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
public abstract class BlockFluidStateMixin {
    @ModifyReturnValue(method = "getFluidState", at = @At("RETURN"))
    private FluidState submerged$returnWaterIfWaterlogged(FluidState original, BlockState state) {
        Object self = this;
        if (!(self instanceof Block block)) {
            return original;
        }

        if (!SubmergedTargetBlocks.shouldHaveWaterlogged(block)) {
            return original;
        }

        if (state.hasProperty(BlockStateProperties.WATERLOGGED)
                && state.getValue(BlockStateProperties.WATERLOGGED)) {
            return Fluids.WATER.defaultFluidState();
        }

        return original;
    }
}