package net.ookasamoti.submerged.mixin.statement;

import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.core.IdMapper;
import net.ookasamoti.submerged.statement.api.ClearableIdList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(IdMapper.class)
public abstract class IdListMixin implements ClearableIdList {
    @Shadow
    protected int nextId;

    @Shadow
    @Final
    protected Reference2IntMap<Object> tToId;

    @Shadow
    @Final
    protected List<Object> idToT;

    @Override
    public void submerged$clear() {
        this.nextId = 0;
        this.tToId.clear();
        this.idToT.clear();
    }
}