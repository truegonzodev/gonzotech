package com.gonzotech.mixin;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the vanilla non-thread-safe eager-save set on its owner thread; do not swallow save failures. */
@Mixin(ChunkMap.class)
public abstract class ChunkSaveThreadGuardMixin {
    @Shadow @Final private ServerLevel level;
    @Shadow private void setChunkUnsaved(ChunkPos pos) { throw new AssertionError(); }
    @Unique private final Set<Long> gonzotech$pendingDirty = ConcurrentHashMap.newKeySet();
    @Unique private final AtomicBoolean gonzotech$dirtyScheduled = new AtomicBoolean();
    @Unique private final AtomicBoolean gonzotech$dirtyWarning = new AtomicBoolean();

    @Inject(method="setChunkUnsaved", at=@At("HEAD"), cancellable=true)
    private void gonzotech$ownDirtyQueue(ChunkPos pos, CallbackInfo ci) {
        if (level.getServer().isSameThread()) return;
        ci.cancel();
        if (gonzotech$dirtyWarning.compareAndSet(false,true))
            com.mojang.logging.LogUtils.getLogger().warn("[GT-CHUNK-SAVE] Off-thread dirty notification deferred: {} in {}",
                pos, level.dimension().location(), new IllegalStateException("Caller trace; not a swallowed save error"));
        gonzotech$pendingDirty.add(pos.toLong());
        gonzotech$scheduleDirty();
    }
    @Unique private void gonzotech$scheduleDirty() {
        if (gonzotech$dirtyScheduled.compareAndSet(false,true))
            level.getServer().schedule(new net.minecraft.server.TickTask(level.getServer().getTickCount(), this::gonzotech$drainDirty));
    }
    @Unique private void gonzotech$drainDirty() {
        // Snapshot bounds this task even if producers keep sending notifications.
        for (Long packed : gonzotech$pendingDirty.toArray(Long[]::new))
            if (gonzotech$pendingDirty.remove(packed)) setChunkUnsaved(new ChunkPos(packed));
        gonzotech$dirtyScheduled.set(false);
        if (!gonzotech$pendingDirty.isEmpty()) gonzotech$scheduleDirty();
    }
}
