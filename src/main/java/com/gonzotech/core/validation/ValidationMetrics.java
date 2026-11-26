package com.gonzotech.core.validation;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Bounded, per-session counters. No player, position, payload, world or item data. */
public final class ValidationMetrics {
    private static final String[] ROUTES = {
        "cesium", "ledger", "board_sync", "board_presence", "board_save", "board_submit",
        "notes_favorite", "notes_sync", "pipe_flow", "pipe_all",
        "pipe_item", "pipe_filter", "pipe_tungsten", "pipe_area_throttle", "guard_plotnick_fence"
    };
    private static final int MAX_TICKS = 6000;
    private final Map<String, Route> routes = new LinkedHashMap<>();
    private final long[] ticks = new long[MAX_TICKS];
    private int tickSamples;
    private long tickDropped, lastTick, pipeTarget, pipeTargetUnloaded, pipeArea, pipeAreaUnloaded;
    private long queueAccepted, queueExceeded, queueClosed;
    private long guardAccepted, guardExceeded, guardClosed, errorsLogged, diagnosticsFailed;
    private final long started = System.nanoTime();
    private static final class Route {
        long received, started, completed, errors, pending, maxPending, waitNanos, maxWaitNanos, runNanos, maxRunNanos, throttleAllowed, throttleRejected;
        long second = Long.MIN_VALUE, inSecond, peakSecond;
    }
    public ValidationMetrics() { for (String route : ROUTES) routes.put(route, new Route()); }
    public synchronized boolean received(String key, long now) {
        Route r = routes.get(key);
        if (r == null) return false;
        r.received++; r.pending++; r.maxPending = Math.max(r.maxPending, r.pending);
        long second = (now - started) / 1_000_000_000L;
        if (r.second != second) { r.second = second; r.inSecond = 0; }
        r.peakSecond = Math.max(r.peakSecond, ++r.inSecond);
        return true;
    }
    public synchronized void begin(String key, long received, long now) {
        Route r = routes.get(key); if (r == null) return;
        r.started++; long wait = Math.max(0, now - received); r.waitNanos += wait; r.maxWaitNanos = Math.max(r.maxWaitNanos, wait);
    }
    public synchronized void finish(String key, long begin, long now, boolean error) {
        Route r = routes.get(key); if (r == null) return;
        r.completed++; if (error) r.errors++; if (r.pending > 0) r.pending--;
        long elapsed = Math.max(0, now - begin); r.runNanos += elapsed; r.maxRunNanos = Math.max(r.maxRunNanos, elapsed);
    }
    public synchronized void throttle(String key, boolean allowed) {
        Route r = routes.get(key); if (r != null) { if (allowed) r.throttleAllowed++; else r.throttleRejected++; }
    }
    public synchronized boolean logFailure() { return ++errorsLogged <= 8; }
    public synchronized boolean diagnosticFailure() { return ++diagnosticsFailed == 1; }
    public synchronized void guard(String result) {
        switch (result) { case "ACCEPTED" -> guardAccepted++; case "EXCEEDED" -> guardExceeded++; default -> guardClosed++; }
    }
    public synchronized void queue(int admission) {
        if (admission > 0) queueAccepted++; else if (admission == 0) queueExceeded++; else queueClosed++;
    }
    public synchronized void pipeRead(boolean area, boolean loaded) {
        if (area) { pipeArea++; if (!loaded) pipeAreaUnloaded++; }
        else { pipeTarget++; if (!loaded) pipeTargetUnloaded++; }
    }
    public synchronized void tickPre(long now) { if (lastTick != 0) { if (tickSamples < ticks.length) ticks[tickSamples++] = Math.max(0, now - lastTick); else tickDropped++; } lastTick = now; }
    public synchronized String[] report(long now, String reason) {
        String[] lines = new String[6 + routes.size()]; int i = 0;
        lines[i++] = "reason=" + reason + " elapsed_s=" + String.format(Locale.ROOT, "%.3f", Math.max(0, now - started) / 1e9);
        long[] sorted = Arrays.copyOf(ticks, tickSamples); Arrays.sort(sorted);
        lines[i++] = "tick_start_interval_ms samples=" + tickSamples + " dropped=" + tickDropped + " p50=" + percentile(sorted, 50) + " p95=" + percentile(sorted, 95) + " p99=" + percentile(sorted, 99) + " max=" + (sorted.length == 0 ? "n/a" : ms(sorted[sorted.length - 1])) + " (interval, not full tick execution/TPS)";
        lines[i++] = "guard accepted=" + guardAccepted + " exceeded=" + guardExceeded + " closed=" + guardClosed + " (only Plotnick/Fence; decoded before guard)";
        lines[i++] = "pipe_read target=" + pipeTarget + " target_unloaded=" + pipeTargetUnloaded + " area=" + pipeArea + " area_unloaded=" + pipeAreaUnloaded + " diagnostic_failures=" + diagnosticsFailed + " (pre-read hasChunkAt; not proof of forced loading)";
        lines[i++] = "queue accepted=" + queueAccepted + " exceeded=" + queueExceeded + " closed=" + queueClosed + " (non-Plotnick/Fence; before enqueue, after decode)";
        lines[i++] = "security_bounds crisis=VANILLA_SERVER_SWING_PER_PLAYER_TICK decode=NOT_MEASURED hostile_inputs=NOT_TESTED";
        for (var e : routes.entrySet()) {
            Route r = e.getValue();
            lines[i++] = "route=" + e.getKey() + " observed=" + r.received + " started=" + r.started + " finished=" + r.completed + " error=" + r.errors + " throttle_allow=" + r.throttleAllowed + " throttle_reject=" + r.throttleRejected + " in_flight=" + r.pending + " max_in_flight=" + r.maxPending + " peak_fixed_second=" + r.peakSecond + " wait_avg_ms=" + mean(r.waitNanos, r.started) + " wait_max_ms=" + ms(r.maxWaitNanos) + " work_avg_ms=" + mean(r.runNanos, r.completed) + " work_max_ms=" + ms(r.maxRunNanos) + " status=" + (r.received == 0 && r.throttleAllowed == 0 && r.throttleRejected == 0 ? "NOT_OBSERVED" : "OBSERVED_NOT_PROVEN_SAFE");
        }
        return lines;
    }
    private static String percentile(long[] a, int p) { return a.length == 0 ? "n/a" : ms(a[(int)Math.ceil(a.length * p / 100.0) - 1]); }
    private static String mean(long value, long n) { return n == 0 ? "n/a" : ms(value / n); }
    private static String ms(long nanos) { return String.format(Locale.ROOT, "%.3f", nanos / 1_000_000.0); }
}
