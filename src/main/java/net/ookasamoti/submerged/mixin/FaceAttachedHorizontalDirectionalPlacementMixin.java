package net.ookasamoti.submerged.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.ookasamoti.submerged.SubmergedTargetBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FaceAttachedHorizontalDirectionalBlock.class)
public abstract class FaceAttachedHorizontalDirectionalPlacementMixin {
    @ModifyReturnValue(method = "getStateForPlacement", at = @At("RETURN"))
    private BlockState submerged$applyWaterlogged(BlockState original, BlockPlaceContext context) {
        if (!((Object) this instanceof Block block) || !SubmergedTargetBlocks.shouldHaveWaterlogged(block)) {
            return original;
        }

        if (original == null || !original.hasProperty(BlockStateProperties.WATERLOGGED)) {
            return original;
        }

        boolean waterlogged = context.getLevel()
                .getFluidState(context.getClickedPos())
                .getType() == Fluids.WATER;

        return original.setValue(BlockStateProperties.WATERLOGGED, waterlogged);
    }
}