package net.ookasamoti.submerged.mixin.statement;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.ookasamoti.submerged.statement.util.SubmergedBlockStateExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateMixin implements SubmergedBlockStateExtensions<BlockState> {
    @Shadow
    public abstract Block getBlock();

    @Shadow
    protected abstract void initCache();

    @Override
    public Block submerged$getBlock() {
        return this.getBlock();
    }

    @Override
    public void submerged$initShapeCache() {
        this.initCache();
    }
}