package net.ookasamoti.submerged.mixin.statement;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Block.class)
public interface BlockDefaultStateInvoker {
    @Invoker("registerDefaultState")
    void submerged$invokeRegisterDefaultState(BlockState state);
}