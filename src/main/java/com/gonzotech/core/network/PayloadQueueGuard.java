package com.gonzotech.core.network;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.config.GonzoServerConfig;
import com.gonzotech.core.validation.ServerValidation;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.Map;
import java.util.WeakHashMap;

/** NETWORK-thread admission for non-transactional C2S. Bounds queued AND running
 * tasks per connection, across routes. Does not replace main-thread validation,
 * rate limits or the separate ordered Plotnick/Fence guard. No world reads. */
@EventBusSubscriber(modid = GonzoTechMod.MOD_ID)
public final class PayloadQueueGuard {
    private static final Map<Connection, Window> WINDOWS = new WeakHashMap<>();
    private static volatile int limit = GonzoServerConfig.DEFAULT_PENDING_REQUEST_LIMIT;

    private static final class Window {
        private int pending;
        private boolean closed;
        synchronized int acquire(int max) {
            if (closed) return -1;
            if (pending >= max) { closed = true; return 0; }
            pending++;
            return 1;
        }
        synchronized void release() {
            if (pending <= 0) throw new IllegalStateException("Unbalanced C2S admission");
            pending--;
        }
        synchronized boolean closed() { return closed; }
        synchronized void close() { closed = true; }
    }

    public static void enqueue(IPayloadContext context, String route, Runnable work) {
        Connection connection = context.connection();
        if (!connection.isConnected()) return;
        Window window;
        synchronized (WINDOWS) { window = WINDOWS.computeIfAbsent(connection, c -> new Window()); }
        int max = limit;
        int admitted = window.acquire(max);
        ServerValidation.queue(admitted);
        if (admitted == 0) {
            context.disconnect(Component.translatable("disconnect.gonzotech.payload_queue", max));
            return;
        }
        if (admitted < 0) return;
        try {
            context.enqueueWork(ServerValidation.wrap(route, () -> {
                if (!window.closed() && connection.isConnected()) work.run();
            })).whenComplete((unused, failure) -> window.release());
        } catch (RuntimeException | Error failure) {
            window.release();
            throw failure;
        }
    }

    public static void onConfigLoading(ModConfigEvent.Loading event) { publish(event); }
    public static void onConfigReloading(ModConfigEvent.Reloading event) { publish(event); }
    public static void onConfigUnloading(ModConfigEvent.Unloading event) {
        if (event.getConfig().getSpec() == GonzoServerConfig.SPEC)
            limit = GonzoServerConfig.DEFAULT_PENDING_REQUEST_LIMIT;
    }
    private static void publish(ModConfigEvent event) {
        if (event.getConfig().getSpec() == GonzoServerConfig.SPEC)
            limit = GonzoServerConfig.PENDING_REQUEST_LIMIT.get();
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        synchronized (WINDOWS) {
            Window window = WINDOWS.get(player.connection.getConnection());
            if (window != null) window.close();
        }
    }
    @SubscribeEvent public static void stop(ServerStoppedEvent event) {
        synchronized (WINDOWS) {
            WINDOWS.values().forEach(Window::close);
            WINDOWS.clear();
        }
        limit = GonzoServerConfig.DEFAULT_PENDING_REQUEST_LIMIT;
    }
    private PayloadQueueGuard() {}
}
