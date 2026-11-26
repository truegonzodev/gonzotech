package com.gonzotech.chalkboard.network;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.chalkboard.core.Analysis;
import com.gonzotech.chalkboard.core.ChalkboardSubmissionValidator;
import com.gonzotech.chalkboard.core.ChalkboardWorldData;
import com.gonzotech.chalkboard.core.DimVec;
import com.gonzotech.chalkboard.core.DiscoveryDef;
import com.gonzotech.chalkboard.core.Expr;
import com.gonzotech.chalkboard.core.GameSolver;
import com.gonzotech.chalkboard.core.Quantities;
import com.gonzotech.chalkboard.core.Quantity;
import com.gonzotech.chalkboard.core.Serde;
import com.gonzotech.chalkboard.progress.ModAttachments;
import com.gonzotech.chalkboard.progress.PlayerChalkboardProgress;
import com.gonzotech.core.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ChalkboardNetwork {

    /** Bound client-controlled formula data before it can enter a persistent attachment. */
    public static final int MAX_EXPR_JSON_BYTES = Serde.MAX_JSON_CHARS;
    /** Chalk strokes are visual only; retain the pre-patch 256 KiB payload allowance. */
    public static final int MAX_DRAWING_JSON_BYTES = 256 * 1024;
    private static final int MAX_TEXT_BYTES = 512;

    // ───────────────────────── Payloads ─────────────────────────

    public record SyncRequestPayload() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SyncRequestPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "chalkboard_sync_request"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncRequestPayload> STREAM_CODEC =
                StreamCodec.unit(new SyncRequestPayload());

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /**
     * C2S: «интерфейс доски резонанса открыт» — сердечко раз в секунду, пока экран
     * жив. Сервер по нему считает +30 очков стресса в секунду (автор 22.09.2026).
     * Отдельного «закрыл» нет намеренно: если пинги пропали (экран закрыт, смерть,
     * релог), шкала сама перестаёт капать через {@code PsycheStress}.BOARD_PRESENCE_TTL.
     */
    public record BoardPresencePayload() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<BoardPresencePayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "board_presence"));

        public static final StreamCodec<RegistryFriendlyByteBuf, BoardPresencePayload> STREAM_CODEC =
                StreamCodec.unit(new BoardPresencePayload());

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SaveExprPayload(int discoveryIndex, String exprJson, String drawingJson) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SaveExprPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "chalkboard_save_expr"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SaveExprPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.INT, SaveExprPayload::discoveryIndex,
                        ByteBufCodecs.stringUtf8(MAX_EXPR_JSON_BYTES), SaveExprPayload::exprJson,
                        ByteBufCodecs.stringUtf8(MAX_DRAWING_JSON_BYTES), SaveExprPayload::drawingJson,
                        SaveExprPayload::new
                );

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SubmitPayload(int discoveryIndex, String exprJson) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SubmitPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "chalkboard_submit"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SubmitPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.INT, SubmitPayload::discoveryIndex,
                        ByteBufCodecs.stringUtf8(MAX_EXPR_JSON_BYTES), SubmitPayload::exprJson,
                        SubmitPayload::new
                );

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SyncDataPayload(
            int currentDiscoveryIndex,
            String titleRu,
            String titleEn,
            String targetId,
            String targetSymbol,
            String targetNameRu,
            String targetNameEn,
            String targetUnit,
            String exprJson,
            String drawingJson,
            int trayTier,
            List<String> unlockedSecrets,
            boolean cheatsEnabled
    ) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<SyncDataPayload> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "chalkboard_sync_data"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncDataPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, val) -> {
                            buf.writeVarInt(val.currentDiscoveryIndex());
                            buf.writeUtf(val.titleRu(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.titleEn(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.targetId(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.targetSymbol(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.targetNameRu(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.targetNameEn(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.targetUnit(), MAX_TEXT_BYTES);
                            buf.writeUtf(val.exprJson(), MAX_EXPR_JSON_BYTES);
                            buf.writeUtf(val.drawingJson(), MAX_DRAWING_JSON_BYTES);
                            buf.writeVarInt(val.trayTier());
                            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).encode(buf, val.unlockedSecrets());
                            buf.writeBoolean(val.cheatsEnabled());
                        },
                        buf -> new SyncDataPayload(
                                buf.readVarInt(),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_TEXT_BYTES),
                                buf.readUtf(MAX_EXPR_JSON_BYTES),
                                buf.readUtf(MAX_DRAWING_JSON_BYTES),
                                buf.readVarInt(),
                                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).decode(buf),
                                buf.readBoolean()
                        )
                );

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // Client-side listener handle
    public static volatile SyncDataPayload CLIENT_DATA = null;

    // ───────────────────────── Registration ─────────────────────────

    public static void register(PayloadRegistrar registrar) {
        // C2S Sync Request
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
                SyncRequestPayload.TYPE,
                SyncRequestPayload.STREAM_CODEC,
                (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "board_sync", () -> {
                    if (context.player() instanceof ServerPlayer player) {
                        if (!com.gonzotech.core.network.PayloadThrottle.allow(player, "boardSync", 4)) return;
                        sendSyncToPlayer(player);
                    }
                })
        );

        // C2S: сердечко «доска резонанса открыта» (шкала стресса).
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
                BoardPresencePayload.TYPE,
                BoardPresencePayload.STREAM_CODEC,
                (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "board_presence", () -> {
                    if (context.player() instanceof ServerPlayer player) {
                        if (!com.gonzotech.core.network.PayloadThrottle.allow(player, "boardPresence", 3)) return;
                        com.gonzotech.core.psyche.PsycheStress.seenBoard(player);
                    }
                })
        );

        // C2S Save Expr & Drawing.  A save is not a trusted shortcut around claim validation:
        // it is only accepted for the player's current server-owned discovery and legal board tree.
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
                SaveExprPayload.TYPE,
                SaveExprPayload.STREAM_CODEC,
                (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "board_save", () -> {
                    if (context.player() instanceof ServerPlayer player) {
                        if (!com.gonzotech.core.network.PayloadThrottle.allow(player, "boardSave", 4)) return;
                        handleSave(player, payload);
                    }
                })
        );

        // C2S Submit Solution
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
                SubmitPayload.TYPE,
                SubmitPayload.STREAM_CODEC,
                (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "board_submit", () -> {
                    if (context.player() instanceof ServerPlayer player) {
                        if (!com.gonzotech.core.network.PayloadThrottle.allow(player, "boardSubmit", 6)) return;
                        handleSubmission(player, payload.discoveryIndex(), payload.exprJson());
                    }
                })
        );

        // S2C Sync Data
        registrar.playToClient(
                SyncDataPayload.TYPE,
                SyncDataPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    CLIENT_DATA = payload;
                })
        );

        // S2C: анимация «выброса» открытия (как тотем) — только при реальной активации.
        registrar.playToClient(
                DiscoveryActivationPayload.TYPE,
                DiscoveryActivationPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.gonzotech.chalkboard.client.DiscoveryActivationClient.play(payload.discoveryNumber()))
        );

        // S2C: подсказка по доске резонанса (блок из решения) — клиент подсветит
        // его в лотке толстой белой рамкой.
        registrar.playToClient(
                CluePayload.TYPE,
                CluePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.gonzotech.chalkboard.client.ChalkboardClueClient.accept(payload.quantityId()))
        );
    }

    /** Отправить игроку подсказку: идентификатор блока из решения текущей задачи. */
    public static void sendClue(ServerPlayer player, String quantityId) {
        if (quantityId == null || quantityId.isEmpty()) return;
        PacketDistributor.sendToPlayer(player, new CluePayload(quantityId));
    }

    public static void sendSyncToPlayer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        PlayerChalkboardProgress progress = player.getData(ModAttachments.CHALKBOARD_PROGRESS);
        int discIdx = progress.getCurrentDiscoveryIndex();

        ChalkboardWorldData worldData = ChalkboardWorldData.get(level);
        GameSolver.Puzzle puzzle = worldData.getPuzzle(discIdx);

        String titleRu;
        String titleEn;
        if (discIdx < 16) {
            DiscoveryDef def = DiscoveryDef.get(discIdx);
            titleRu = "Открытие " + (discIdx + 1) + "/16: " + def.titleRu();
            titleEn = "Discovery " + (discIdx + 1) + "/16: " + def.titleEn();
        } else {
            int stage = discIdx + 1;
            titleRu = "Бесконечный резонанс (Стадия " + stage + ")";
            titleEn = "Infinite Resonance (Stage " + stage + ")";
        }

        String savedExpr = progress.getSavedExpr(discIdx);
        Expr savedTree = isUtf8Within(savedExpr, MAX_EXPR_JSON_BYTES) ? Serde.fromJson(savedExpr) : null;
        boolean validSavedTree = savedTree != null && ChalkboardSubmissionValidator.validateDraft(
                puzzle, savedTree, quantity -> canUseQuantity(player, progress, quantity)).accepted();
        String exprJson = validSavedTree ? savedExpr : Serde.toJson(puzzle.expr());

        // Older worlds may contain data saved before the C2S limits existed.
        // Never let such an attachment make a later sync packet exceed its codec bound.
        String savedDrawing = progress.getGlobalDrawingJson();
        String drawingJson = isUtf8Within(savedDrawing, MAX_DRAWING_JSON_BYTES) ? savedDrawing : "";

        Quantity target = puzzle.target();
        boolean cheats = player.isCreative() || player.hasPermissions(2);

        SyncDataPayload payload = new SyncDataPayload(
                discIdx,
                titleRu,
                titleEn,
                target.id(),
                target.symbol(),
                target.nameRu(),
                target.nameEn(),
                target.unit(),
                exprJson,
                drawingJson,
                progress.getTrayQuantityTier(),
                new ArrayList<>(progress.getUnlockedSecretQuantities()),
                cheats
        );

        PacketDistributor.sendToPlayer(player, payload);
    }

    private static void handleSave(ServerPlayer player, SaveExprPayload payload) {
        if (payload.discoveryIndex() < 0
                || payload.discoveryIndex() != player.getData(ModAttachments.CHALKBOARD_PROGRESS).getCurrentDiscoveryIndex()
                || payload.exprJson() == null
                || payload.exprJson().length() > MAX_EXPR_JSON_BYTES
                || payload.drawingJson() == null
                || payload.drawingJson().length() > MAX_DRAWING_JSON_BYTES) {
            return;
        }

        PlayerChalkboardProgress progress = player.getData(ModAttachments.CHALKBOARD_PROGRESS);
        Expr expr = Serde.fromJson(payload.exprJson());
        if (expr == null) return;

        GameSolver.Puzzle puzzle = ChalkboardWorldData.get(player.serverLevel())
                .getPuzzle(progress.getCurrentDiscoveryIndex());
        ChalkboardSubmissionValidator.Result result = ChalkboardSubmissionValidator.validateDraft(
                puzzle, expr, quantity -> canUseQuantity(player, progress, quantity));
        if (!result.accepted()) return;

        progress.setSavedExpr(progress.getCurrentDiscoveryIndex(), payload.exprJson());
        progress.setGlobalDrawingJson(payload.drawingJson());
        player.setData(ModAttachments.CHALKBOARD_PROGRESS, progress);
    }

    private static void handleSubmission(ServerPlayer player, int discoveryIndex, String exprJson) {
        if (exprJson == null || exprJson.length() > MAX_EXPR_JSON_BYTES) return;

        ServerLevel level = player.serverLevel();
        PlayerChalkboardProgress progress = player.getData(ModAttachments.CHALKBOARD_PROGRESS);
        int currentIndex = progress.getCurrentDiscoveryIndex();
        // Never parse or reward a stale/future client-selected board index.
        if (discoveryIndex < 0 || discoveryIndex != currentIndex) return;

        Expr expr = Serde.fromJson(exprJson);
        if (expr == null) return;

        GameSolver.Puzzle puzzle = ChalkboardWorldData.get(level).getPuzzle(currentIndex);
        boolean isInfiniteMode = progress.isInfiniteMode();
        ChalkboardSubmissionValidator.Result validation = ChalkboardSubmissionValidator.validateClaim(
                puzzle, expr, isInfiniteMode, quantity -> canUseQuantity(player, progress, quantity));
        if (!validation.accepted()) return;

        Analysis analysis = validation.analysis();
        int currentStage = currentIndex + 1;

        // Secret discoveries are a consequence of an already verified current puzzle,
        // never of an arbitrary client expression.
        checkSecretUnlocks(player, progress, analysis);
        progress.advanceDiscovery();
        player.setData(ModAttachments.CHALKBOARD_PROGRESS, progress);

        if (!isInfiniteMode && currentIndex == 15) {
            // Just completed Discovery 16! (0-indexed 15)
            // Award consumable Discovery item 16 ONCE
            int awardNum = 16;
            ItemStack awardStack = new ItemStack(ModItems.getDiscoveryItem(awardNum).get());
            if (!player.getInventory().add(awardStack)) {
                player.drop(awardStack, false);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);

            player.displayClientMessage(
                    Component.translatable("gui.gonzotech.chalkboard.discovery_prefix", awardNum)
                            .append(" ")
                            .append(Component.translatable("item.gonzotech.discovery_" + awardNum))
                            .withStyle(ChatFormatting.GREEN),
                    false
            );
        } else if (!isInfiniteMode) {
            // Completed Discovery 1..15
            int awardNum = currentIndex + 1;
            ItemStack awardStack = new ItemStack(ModItems.getDiscoveryItem(awardNum).get());
            if (!player.getInventory().add(awardStack)) {
                player.drop(awardStack, false);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);

            player.displayClientMessage(
                    Component.translatable("gui.gonzotech.chalkboard.discovery_prefix", awardNum)
                            .append(" ")
                            .append(Component.translatable("item.gonzotech.discovery_" + awardNum))
                            .withStyle(ChatFormatting.GREEN),
                    false
            );
        } else {
            // Infinite Mode completion (Stage 17+)!
            long xpSeed = level.getSeed() ^ ((long) currentStage * 0x5DEECE66DL);
            java.util.Random xpRng = new java.util.Random(xpSeed);
            int xpReward = 5000 + xpRng.nextInt(10001); // 5000 to 15000 XP

            player.giveExperiencePoints(xpReward);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);

            player.displayClientMessage(
                    Component.translatable("gui.gonzotech.chalkboard.infinite_xp_award", currentStage, xpReward)
                            .withStyle(ChatFormatting.GOLD),
                    false
            );
        }

        sendSyncToPlayer(player);
    }

    /** Creative/op board mode intentionally exposes every tray quantity, matching the server sync flag. */
    private static boolean canUseQuantity(ServerPlayer player, PlayerChalkboardProgress progress, Quantity quantity) {
        return player.isCreative() || player.hasPermissions(2) || progress.isQuantityUnlocked(quantity);
    }

    private static boolean isUtf8Within(String value, int maxBytes) {
        return value != null && value.getBytes(StandardCharsets.UTF_8).length <= maxBytes;
    }

    private static void checkSecretUnlocks(ServerPlayer player, PlayerChalkboardProgress progress, Analysis analysis) {
        boolean unlockedAny = false;
        if (analysis.leftVec != null) unlockedAny |= checkVecForSecret(progress, analysis.leftVec);
        if (analysis.rightVec != null) unlockedAny |= checkVecForSecret(progress, analysis.rightVec);
        for (Analysis.NodeEval nodeEval : analysis.evalById.values()) {
            if (nodeEval != null && nodeEval.vec() != null) {
                unlockedAny |= checkVecForSecret(progress, nodeEval.vec());
            }
        }
        if (unlockedAny) {
            player.setData(ModAttachments.CHALKBOARD_PROGRESS, progress);
        }
    }

    private static boolean checkVecForSecret(PlayerChalkboardProgress progress, DimVec vec) {
        boolean added = false;
        for (Quantity q : Quantities.ALL) {
            if ((q.tier() == 4 || q.tier() == 99) && q.vec().equals(vec)) {
                if (!progress.getUnlockedSecretQuantities().contains(q.id())) {
                    progress.unlockSecretQuantity(q.id());
                    added = true;
                }
            }
        }
        return added;
    }
}
