package net.ookasamoti.submerged.mixin;

import net.minecraft.world.level.block.*;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
        StonecutterBlock.class,
        EnchantingTableBlock.class,
        AnvilBlock.class,
        GrindstoneBlock.class
})
public abstract class WaterloggedInterfaceMixin implements SimpleWaterloggedBlock {
}