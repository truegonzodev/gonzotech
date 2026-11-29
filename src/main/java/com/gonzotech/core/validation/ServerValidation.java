package com.gonzotech.core.validation;

import com.gonzotech.GonzoTechMod;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/** Opt-in, bounded diagnostic only; never modifies, rejects or reorders a packet. */
@EventBusSubscriber(modid = GonzoTechMod.MOD_ID)
public final class ServerValidation {
    private static final Logger LOG = LogUtils.getLogger();
    private static final long DURATION = 300_000_000_000L;
    private static volatile ValidationMetrics active;
    private static long deadline, nextReport;
    private ServerValidation() {}

    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("gonzotech")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("validate-03341")
                        .executes(c -> start(c.getSource()))
                        .then(Commands.literal("stop").executes(c -> stopCommand(c.getSource())))));
    }
    private static int start(CommandSourceStack source) {
        if (active != null) {
            source.sendFailure(Component.literal("[GT validate] Профиль уже идёт. Завершить: /gonzotech validate-03341 stop"));
            return 0;
        }
        active = new ValidationMetrics(); long now = System.nanoTime(); deadline = now + DURATION; nextReport = now + 60_000_000_000L;
        LOG.info("[GT-VALIDATE-03341] START version=0.3.343 duration=300s; no payloads or player IDs; security coverage is observation only");
        source.sendSuccess(() -> Component.literal("[GT validate] Профиль запущен на 5 минут. Остановить: /gonzotech validate-03341 stop"), false);
        source.sendSuccess(() -> Component.literal("[GT validate] 1. Постойте 30 секунд в обычном месте, затем поиграйте как обычно."), false);
        source.sendSuccess(() -> Component.literal("[GT validate] 2. Наводите ключ на трубы/узлы и фильтр, откройте доску и заметки, при переключении избранного верните прежнее состояние."), false);
        source.sendSuccess(() -> Component.literal("[GT validate] 3. Откройте и закройте меню Плотника, обычными кликами двигайте предметы; нажмите ЛКМ и ПКМ. Не создавайте стресс искусственно."), false);
        source.sendSuccess(() -> Component.literal("[GT validate] 4. Пройдите к границе чанков и обратно. Второй игрок при наличии может играть рядом и отдельно; отсутствие игрока не ошибка."), false);
        source.sendSuccess(() -> Component.literal("[GT validate] 5. Дождитесь 5 минут или stop; пришлите logs/latest.log целиком после проверки. Лог может содержать личные данные."), false);
        return 1;
    }
    private static int stopCommand(CommandSourceStack source) {
        if (active == null) { source.sendFailure(Component.literal("[GT validate] Профиль не запущен.")); return 0; }
        finish("manual"); source.sendSuccess(() -> Component.literal("[GT validate] Готово: отправьте logs/latest.log (серверный лог; для одиночной игры — клиентский)."), false); return 1;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Pre event) {
        ValidationMetrics m = active; if (m == null) return;
        long now = System.nanoTime(); m.tickPre(now);
        if (now - deadline >= 0) {
            finish("timeout");
            for (var player : event.getServer().getPlayerList().getPlayers()) {
                if (player.hasPermissions(2)) player.sendSystemMessage(Component.literal("[GT validate] 5 минут завершены. Отправьте logs/latest.log."));
            }
        } else if (now - nextReport >= 0) {
            logReport(m, now, "progress"); nextReport = now + 60_000_000_000L;
        }
    }
    @SubscribeEvent public static void serverStop(ServerStoppedEvent event) { finish("server_stop"); }
    private static void finish(String reason) {
        ValidationMetrics m = active; if (m == null) return; active = null;
        logReport(m, System.nanoTime(), reason);
    }
    private static void logReport(ValidationMetrics m, long now, String reason) {
        LOG.info("[GT-VALIDATE-03341] BEGIN report; handler observation happens after framework dispatch/decode, not raw incoming traffic");
        for (String line : m.report(now, reason)) LOG.info("[GT-VALIDATE-03341] {}", line);
        LOG.info("[GT-VALIDATE-03341] END report; not a security proof, TPS benchmark or radiation allocation profile");
    }
    public static Runnable wrap(String route, Runnable work) {
        ValidationMetrics m = active; if (m == null) return work;
        long received = System.nanoTime(); if (!m.received(route, received)) return work;
        return () -> {
            long begin = System.nanoTime(); m.begin(route, received, begin); boolean failed = false;
            try { work.run(); }
            catch (RuntimeException | Error e) { failed = true; if (m.logFailure()) LOG.error("[GT-VALIDATE-03341] handler exception route=" + route + " (rethrown; first 8 per session)", e); throw e; }
            finally { m.finish(route, begin, System.nanoTime(), failed); }
        };
    }
    public static void queue(int admission) { ValidationMetrics m = active; if (m != null) m.queue(admission); }
    public static void guard(String result) { ValidationMetrics m = active; if (m != null) m.guard(result); }
    public static void throttle(String key, boolean allowed) {
        ValidationMetrics m = active; if (m == null) return;
        String route = switch (key) {
            case "cesiumBlast" -> "cesium"; case "boardSync" -> "board_sync";
            case "boardPresence" -> "board_presence"; case "boardSave" -> "board_save";
            case "boardSubmit" -> "board_submit"; case "notesFavorite" -> "notes_favorite";
            case "notesSync" -> "notes_sync"; case "pipeFlow" -> "pipe_flow";
            case "pipeFlowAll" -> "pipe_all"; case "pipePortArea" -> "pipe_area_throttle"; case "pipeItemFlow" -> "pipe_item";
            case "pipeFilter" -> "pipe_filter"; case "pipeTungsten" -> "pipe_tungsten";
            default -> null;
        };
        if (route != null) m.throttle(route, allowed);
    }
    public static void pipeRead(ServerLevel level, BlockPos pos, boolean area) {
        ValidationMetrics m = active; if (m == null) return;
        try { m.pipeRead(area, level.hasChunkAt(pos)); }
        catch (RuntimeException e) { if (m.diagnosticFailure()) LOG.warn("[GT-VALIDATE-03341] diagnostic chunk observation failed; gameplay continues", e); }
    }
}
