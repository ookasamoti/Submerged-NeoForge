package net.ookasamoti.submerged.mixin;

import net.minecraft.world.level.block.*;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
        StonecutterBlock.class,
        EnchantingTableBlock.class,
        AnvilBlock.class
})
public abstract class BlockWaterloggedInterfaceMixin implements SimpleWaterloggedBlock {
}