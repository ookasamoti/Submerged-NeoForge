package net.ookasamoti.submerged.mixin.statement;

import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(StateDefinition.Builder.class)
public abstract class StateManagerBuilderMixin {
    @ModifyConstant(
            method = "validateProperty",
            constant = @Constant(intValue = 1, ordinal = 0)
    )
    private int submerged$allowSingleValueProperty(int original) {
        return 0;
    }
}