package com.gonzotech;

import com.gonzotech.chalkboard.command.ChalkboardCommand;
import com.gonzotech.chalkboard.network.ChalkboardNetwork;
import com.gonzotech.chalkboard.progress.ModAttachments;
import com.gonzotech.core.network.CesiumBlastRequestPayload;
import com.gonzotech.core.ore.CesiumOreBlock;
import com.gonzotech.core.registry.ModBlocks;
import com.gonzotech.core.registry.ModCreativeTabs;
import com.gonzotech.core.registry.ModDataComponents;
import com.gonzotech.core.registry.ModFeatures;
import com.gonzotech.core.fluid.ModFluids;
import com.gonzotech.core.registry.ModItems;
import com.gonzotech.core.registry.ModRecipeSerializers;
import com.gonzotech.machines.registry.ModBlockEntities;
import com.gonzotech.machines.registry.ModMachines;
import com.gonzotech.machines.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(GonzoTechMod.MOD_ID)
public class GonzoTechMod {

    public static final String MOD_ID = "gonzotech";
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Максимальная дистанция (блоков) до цезиевой руды для запроса взрыва с клиента. */
    private static final double MAX_BLAST_REQUEST_DISTANCE = 5.0D;

    public GonzoTechMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER,
                com.gonzotech.core.config.GonzoServerConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT,
                com.gonzotech.core.config.GonzoClientConfig.SPEC);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerPayloads);
        modEventBus.addListener(com.gonzotech.core.network.PayloadFloodGuard::onConfigLoading);
        modEventBus.addListener(com.gonzotech.core.network.PayloadFloodGuard::onConfigReloading);
        modEventBus.addListener(com.gonzotech.core.network.PayloadFloodGuard::onConfigUnloading);
        modEventBus.addListener(com.gonzotech.core.network.PayloadQueueGuard::onConfigLoading);
        modEventBus.addListener(com.gonzotech.core.network.PayloadQueueGuard::onConfigReloading);
        modEventBus.addListener(com.gonzotech.core.network.PayloadQueueGuard::onConfigUnloading);

        // Жидкости регистрируются ДО блоков: LiquidBlock расплавленного кориума
        // берёт источник жидкости из уже заполненного регистра при своём событии.
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        com.gonzotech.core.registry.MonolithContent.register(modEventBus);
        com.gonzotech.core.registry.GreatswordContent.register(modEventBus);
        // Сущности (мобы): «альт-житель». Поставщик яйца призыва resolve'ит
        // EntityType при регистрации предметов, а в ванильном порядке реестров
        // ENTITY_TYPE замораживается РАНЬШЕ ITEM — поэтому порядок вызовов register()
        // здесь не важен, обе DeferredRegister подпишутся на свои события.
        com.gonzotech.core.registry.ModEntities.register(modEventBus);
        // Атрибуты «альт-жителя» — точь-в-точь как у вилладжера (ход 0.5).
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(
            com.gonzotech.core.registry.ModEntities.ALT.get(),
            com.gonzotech.core.entity.AltVillagerEntity.createAttributes().build()));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(
            com.gonzotech.core.registry.ModEntities.OG_CREEPER.get(),
            com.gonzotech.core.entity.OgCreeperEntity.createAttributes().build()));
        com.gonzotech.core.entity.Excremania.register(modEventBus);
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(
            com.gonzotech.core.registry.ModEntities.THELYPHONUS.get(),
            com.gonzotech.core.entity.ThelyphonusEntity.createAttributes().build()));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent event) -> event.register(
            com.gonzotech.core.registry.ModEntities.THELYPHONUS.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
            net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            net.minecraft.world.entity.monster.Monster::checkAnyLightMonsterSpawnRules,
            net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modEventBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) -> event.put(
            com.gonzotech.core.registry.ModEntities.BABY_CREEPER.get(),
            com.gonzotech.core.entity.BabyCreeperEntity.createAttributes().build()));
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(() ->
            ((net.minecraft.world.level.block.FlowerPotBlock) net.minecraft.world.level.block.Blocks.FLOWER_POT)
                .addPlant(ModBlocks.CREEPER_ROSE.getId(), ModBlocks.POTTED_CREEPER_ROSE)));
        com.gonzotech.core.registry.ModSounds.register(modEventBus);
        ModDataComponents.register(modEventBus);
        // Эффекты мода: радиация (некроз/очищение) + психика (тремор/сердечный приступ).
        com.gonzotech.core.registry.ModEffects.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        com.gonzotech.core.registry.GreatswordRecipeSerializers.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);
        com.gonzotech.core.registry.ModStructures.register(modEventBus);
        com.gonzotech.core.registry.ModPlacementModifiers.register(modEventBus);
        ModAttachments.register(modEventBus);
        com.gonzotech.core.psyche.ModPsycheAttachments.register(modEventBus);
        com.gonzotech.core.registry.ModParticles.PARTICLE_TYPES.register(modEventBus);

        // Фаза 2 — паровая ветка энергетики (машины, BlockEntity, меню).
        ModMachines.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);

        // 0.3.114: сшитые узлы восстанавливаются из dimension-data на старте сервера —
        // после перезахода клампы больше не исчезают (репорт автора, раунд 12).
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) -> {
            com.gonzotech.machines.network.PipeRoutingDiagnostics.warnIfEnabled();
            for (net.minecraft.server.level.ServerLevel lvl : e.getServer().getAllLevels()) {
                com.gonzotech.machines.network.NodeClumpSavedData.restore(lvl);
            }
        });

        // При остановке сервера сбросить транзитный учёт потока труб (держит ссылки на Level).
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            com.gonzotech.machines.network.ItemRouting.clearAll();
            com.gonzotech.machines.network.FlowTracker.clearAll();
            com.gonzotech.machines.network.ItemFlowTracker.clearAll();
            com.gonzotech.machines.network.UniversalNodeComparator.clearAll();
            com.gonzotech.machines.network.NodeClumpIndex.clearAll();
            com.gonzotech.machines.network.PipeFlowLedger.clearAll();
            com.gonzotech.machines.turbine.TurbineStructure.clearAll();
            com.gonzotech.machines.steamgen.SteamGenStructure.clearAll();
            com.gonzotech.machines.reactor.ReactorStructure.clearAll();
            com.gonzotech.machines.litho.SiliconFactoryStructure.clearAll();
        });

        // Реактор: размещение/слом любого блока перепроверяет только близкие контроллеры;
        // внутренняя вода и запрещённые клетки тоже меняют formed-состояние.
        NeoForge.EVENT_BUS.addListener(com.gonzotech.machines.reactor.ReactorStructure::onBlockPlace);
        NeoForge.EVENT_BUS.addListener(com.gonzotech.machines.reactor.ReactorStructure::onBlockBreak);

        // Литография: постановка игроком любого блока-участника может достроить структуру 3×3×2.
        NeoForge.EVENT_BUS.addListener(com.gonzotech.machines.litho.SiliconFactoryStructure::onBlockPlace);

        NeoForge.EVENT_BUS.addListener(ChalkboardCommand::onRegisterCommands);
        // (#41) троттл-состояние живёт по UUID — чистим на выходе.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) ->
            com.gonzotech.core.network.PayloadThrottle.forget(event.getEntity().getUUID()));
        // Радиационная диагностика: /gonzotech debug purge|getdose.
        NeoForge.EVENT_BUS.addListener(com.gonzotech.radiation.RadiationDebugCommand::onRegisterCommands);
        // Метки автошахтера: /gonzotech debug marker (0.3.256).
        NeoForge.EVENT_BUS.addListener(com.gonzotech.machines.miner.MarkerDebugCommand::onRegisterCommands);
        // Админ-команды психики: /gonzotech debug psyche add|remove|set|trigger (автор 22.09).
        NeoForge.EVENT_BUS.addListener(com.gonzotech.core.psyche.command.PsycheCommand::onRegisterCommands);

        // Фаза 4 — космос: отладочный телепорт /gonzotech tp <dimension>.
        NeoForge.EVENT_BUS.addListener(com.gonzotech.space.SpaceCommand::onRegisterCommands);
        // Фаза 4 — гравитация космических миров (атрибуты по измерению).
        NeoForge.EVENT_BUS.register(com.gonzotech.space.SpaceGravity.class);
        NeoForge.EVENT_BUS.register(com.gonzotech.space.SpaceSleep.class);
        NeoForge.EVENT_BUS.addListener(com.gonzotech.chalkboard.advancement.ModAdvancements::onPlayerLoggedIn);
        // Постоянные «Открытия» (тиры 1/2) должны доехать до клиента сразу при входе:
        // на них завязаны клиентские гейты (тултипы статов материалов, страницы заметок),
        // а не только события в мире.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
                com.gonzotech.chalkboard.network.NotesNetwork.sendToPlayer(sp);
                // Рецепты пройденного тира 1 «догоняют» обновления списка (тир 2 — в TierTwoCrafting).
                com.gonzotech.chalkboard.advancement.RecipeUnlocks.regrantOnLogin(sp);
                // 0.3.291: клиентские части дебаггера дюпа включаются серверным TOML.
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp,
                    new com.gonzotech.radiation.InventoryDebugGatePayload(
                        com.gonzotech.core.config.GonzoServerConfig.RADIATION_INVENTORY_DEBUG.get()));
            }
        });

        // Фаза 3 — «мелкие фишки»: гейт крафта, свинец в ванильных печах, эффекты в воде.
        NeoForge.EVENT_BUS.register(com.gonzotech.core.event.Phase3Events.class);
        // «Улучшение ванили» (0.3.254): генератор туфа и кальцит из костного блока.
        NeoForge.EVENT_BUS.register(com.gonzotech.core.event.VanillaPolishEvents.class);
        // Метки автошахтера (0.3.256): TTL, рассылка снапшотов, вход игроков.
        NeoForge.EVENT_BUS.register(com.gonzotech.machines.miner.MarkerEvents.class);
        NeoForge.EVENT_BUS.register(com.gonzotech.core.event.AchievementEvents.class);
        NeoForge.EVENT_BUS.register(com.gonzotech.core.event.ExplosiveEffects.class);
        NeoForge.EVENT_BUS.register(com.gonzotech.machines.blastfurnace.BlastFurnaceEvents.class);
        // Авария реактора (0.3.246): последовательность 10 000 °C живёт на уровне.
        NeoForge.EVENT_BUS.register(com.gonzotech.machines.reactor.ReactorAccident.class);
        // Радиация (спека 2026-09-20): доза шкалы, наведённый фон предметов,
        // динамический фон чанков, учёт поставленных радио-блоков.
        NeoForge.EVENT_BUS.register(com.gonzotech.radiation.RadiationSystem.class);
        // Психика (спека 2026-09-22): стресс и экзистенциальный кризис в очках.
        NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.PsycheStress.class);
        // Психика: событийные источники (урон, взрывы, смерти зверей, тотем, рычаг, скример).
        NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.PsycheStressEvents.class);
        // Психика: эффекты экзистенциального кризиса (каскад-чекпойнт, подмена предмета, сон).
        NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.PsycheCrisis.class);

        // «Вечные» эффекты не снимаются молоком (автор 22.09.2026).
        NeoForge.EVENT_BUS.register(com.gonzotech.core.event.UncurableEffects.class);

        // УФ шкала (в тик) и химическое заражение (в секунду) — автор 22.09.2026.
        NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.PsycheUltraviolet.class);
        NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.PsycheChemical.class);
        // Суневеты (багровые дни): драйвер + синк при заходе.
        NeoForge.EVENT_BUS.register(com.gonzotech.sunevent.SunEventServer.class);

        // Клиентская привязка экранов машин — только на физическом клиенте.
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            com.gonzotech.core.client.GateTooltips.registerConfigScreen(modContainer);
            modEventBus.addListener(com.gonzotech.machines.client.MachineClient::onRegisterScreens);
            // Клиентский рендер «альт-жителя» (ванильная меша вилладжера).
            modEventBus.addListener(com.gonzotech.core.client.AltVillagerClient::onRegisterRenderers);
            modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) ->
                event.registerEntityRenderer(com.gonzotech.core.registry.ModEntities.TUNNEL_TNT.get(),
                    com.gonzotech.core.client.TunnelTntRenderer::new));
            modEventBus.addListener(com.gonzotech.machines.client.AlloyClient::onRegisterItemTintSources);
            // Клиентские текстуры/тинт расплавленного кориума и жидкостей в мире.
            modEventBus.addListener(com.gonzotech.core.fluid.client.CoriumFluidClient::registerClientExtensions);
            modEventBus.addListener(com.gonzotech.core.fluid.client.CoriumFluidClient::onClientSetup);
            modEventBus.addListener(com.gonzotech.core.client.particle.ModParticleClient::onRegisterParticleProviders);
            // Развёртка и тинт надетой брони custom_alloy.
            modEventBus.addListener(com.gonzotech.machines.client.AlloyClient::onRegisterClientExtensions);
            // Тряска камеры от эффекта «Тремор» — только на клиенте.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.client.PsycheTremorClient.class);
            // Туман мёртвой жижи активен только когда камера находится внутри блока.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.client.DeadSlimeFogClient.class);
            // 0.3.283: спрайтовые экранные оверлеи сред (вода/лава/7 гонзо-жидкостей),
            // ramp 0→100 % по 1 %/тик, кадр-анимация из .mcmeta по образцу кризиса.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.fluid.client.FluidScreenOverlays.class);
            // 0.3.287 (автор, п.6): все гонзо-жижи, кроме кориума, — водные звуки
            // (всплеск при входе, луп-журчание и ENTER/EXIT под жидкостью).
            NeoForge.EVENT_BUS.register(com.gonzotech.core.fluid.client.GonzoFluidSounds.class);
            // 0.3.287 (автор, п.1-4): мокрый туман Оверворлда = точный горизонт купола
            // (правка пост-фактум, после ванильных множителей дождя/бури).
            NeoForge.EVENT_BUS.register(com.gonzotech.space.client.WetFogAligner.class);
            // Эффекты кризиса на клиенте: экранный эффект, фиксация камеры, ложная смерть.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.client.PsycheCrisisClient.class);
            // Texture-only Smart CTM корпусной оболочки турбины.
            modEventBus.addListener(com.gonzotech.machines.client.ctm.SmartCtmModelLoader::register);
            // HUD-подсказка гаечного ключа (тип+режим трубы, на которую смотришь).
            NeoForge.EVENT_BUS.register(com.gonzotech.machines.client.WrenchHud.class);
            // Три HUD-шкалы «психики» слева от хотбара.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.psyche.client.PsycheHud.class);
            // Спидометр измеряет клиентскую скорость и выводит её над хотбаром.
            NeoForge.EVENT_BUS.register(com.gonzotech.core.client.SpeedometerHud.class);
            // Единый порядок lore, радиации, токсичности, экранирования и F3+H.
            // Регистрируется через UniversalTooltip (@EventBusSubscriber).
            // Instruments belong to a real GUI layer, not Post at the restored root Z.
            modEventBus.addListener(com.gonzotech.core.client.InstrumentHud::registerLayers);
            modEventBus.addListener(com.gonzotech.chalkboard.client.NotesUnlockNotification::registerLayers);
            // Фаза 4 — скайбоксы космических измерений (Луна/Марс/Европа).
            modEventBus.addListener(com.gonzotech.space.client.SpaceClient::onRegisterDimensionEffects);
            // Фаза 4 — рендерер горизонта событий Чёрных Дыр.
            NeoForge.EVENT_BUS.register(com.gonzotech.space.client.BlackHoleRenderer.class);
            // Автошахтер (0.3.256): мировой рендер меток-вымпелов (как у Чёрных Дыр).
            NeoForge.EVENT_BUS.register(com.gonzotech.machines.client.MarkerRenderer.class);
            // Фаза 4 — авто-подтверждение ванильного предупреждения об
            // «экспериментальных настройках» (наши измерения = эксперим. датапак).
            NeoForge.EVENT_BUS.addListener(
                com.gonzotech.space.client.ExperimentalWarningSkip::onScreenOpening);
        }

        LOGGER.info("[Gonzo Tech] Mod class constructed, mod_id={}, {} руд зарегистрировано",
            MOD_ID, com.gonzotech.core.ore.OreDefinition.ALL.size());
    }

    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MOD_ID);
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
            CesiumBlastRequestPayload.TYPE,
            CesiumBlastRequestPayload.STREAM_CODEC,
            (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "cesium", () -> {
                if (context.player() instanceof ServerPlayer player) {
                    // (#41, 0.3.267) частотная отсечка: взрыв меняет мир —
                    // не больше пары запросов на окно.
                    if (!com.gonzotech.core.network.PayloadThrottle.allow(player, "cesiumBlast", 2)) return;
                    ServerLevel level = player.serverLevel();
                    BlockPos pos = payload.pos();
                    // 0.3.263 (#21): сначала лимиты, потом чтение мира — иначе
                    // клиент с произвольным pos заставляет генерировать чанк
                    // ещё до отказа.
                    if (!level.isOutsideBuildHeight(pos)
                        && pos.distToCenterSqr(player.getX(), player.getY(), player.getZ())
                           <= MAX_BLAST_REQUEST_DISTANCE * MAX_BLAST_REQUEST_DISTANCE
                        && level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)
                        && level.getBlockState(pos).getBlock() instanceof CesiumOreBlock) {
                        CesiumOreBlock.tryBlast(level, pos);
                    }
                }
            })
        );

        // Кнопки GUI Плотника (0.3.256) — C2S id кнопки.
        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
            com.gonzotech.machines.menu.PlotnickButtonPayload.TYPE,
            com.gonzotech.machines.menu.PlotnickButtonPayload.STREAM_CODEC,
            com.gonzotech.machines.menu.PlotnickButtonPayload::handle);

        // Снимок меток автошахтера (0.3.256) — S2C в клиентский кэш.
        registrar.playToClient(
            com.gonzotech.machines.miner.MarkerNetwork.MarkersPayload.TYPE,
            com.gonzotech.machines.miner.MarkerNetwork.MarkersPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(
                () -> com.gonzotech.machines.client.MarkerClient.accept(payload)));

        com.gonzotech.radiation.engine.RadiationViewNetwork.register(registrar);
        ChalkboardNetwork.register(registrar);
        com.gonzotech.core.tooltip.GateTooltipNetwork.register(registrar);

        // Sync для GUI «Заметок учёного» (наигранное время + tier 1).
        com.gonzotech.chalkboard.network.NotesNetwork.register(registrar);

        // Sync трёх HUD-шкал «психики» (зависимость/стресс/кризис).
        com.gonzotech.core.psyche.PsycheNetwork.register(registrar);

        // Эффекты кризиса: фиксация камеры, ложный экран смерти, ЛКМ-«использование предмета».
        com.gonzotech.core.psyche.PsycheCrisisNetwork.register(registrar);

        registrar.executesOn(net.neoforged.neoforge.network.registration.HandlerThread.NETWORK).playToServer(
            com.gonzotech.radiation.InventoryLedgerPayload.TYPE,
            com.gonzotech.radiation.InventoryLedgerPayload.STREAM_CODEC,
            (payload, context) -> com.gonzotech.core.network.PayloadQueueGuard.enqueue(context, "ledger", () -> {
                if (context.player() instanceof net.minecraft.server.level.ServerPlayer sender) {
                    com.gonzotech.radiation.RadiationSystem.acceptLedger(sender, payload.clientSum());
                }
            }));

        // 0.3.291: гейт клиентских частей дебаггера кликов ([SET-SLOT], [SLOT-WRITE][C]).
        registrar.playToClient(
            com.gonzotech.radiation.InventoryDebugGatePayload.TYPE,
            com.gonzotech.radiation.InventoryDebugGatePayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() ->
                com.gonzotech.radiation.InventoryDebugClientGate.set(payload.enabled())));

        registrar.playToClient(
            com.gonzotech.radiation.RadiationVisualPayload.TYPE,
            com.gonzotech.radiation.RadiationVisualPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() ->
                com.gonzotech.radiation.RadiationVisualClient.accept(payload))
        );

        // HUD живого потока труб (ключ ↔ сервер).
        com.gonzotech.machines.network.PipeFlowNetwork.register(registrar);

        com.gonzotech.space.SpaceSkyNetwork.register(registrar);
        com.gonzotech.music.MusicDebugNetwork.register(registrar);

        // Суневеты: nextEventDay/lastEventDay/suneventDays на клиент.
        com.gonzotech.sunevent.SunEventNetwork.register(registrar);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Дать пакету network ссылки на блоки труб (сборка/разборка связки).
        com.gonzotech.machines.network.ModCompositeAccess.set(
            com.gonzotech.machines.registry.ModMachines.COMPOSITE_PIPE.get());
        com.gonzotech.machines.network.ModCompositeAccess.setSecond(
            com.gonzotech.machines.registry.ModMachines.SECOND_COMPOSITE_PIPE.get());
        com.gonzotech.machines.network.ModCompositeAccess.setThird(
            com.gonzotech.machines.registry.ModMachines.THIRD_COMPOSITE_PIPE.get());
        com.gonzotech.machines.network.ModCompositeAccess.registerSingle(
            com.gonzotech.machines.network.PipeType.WIRE,
            com.gonzotech.machines.registry.ModMachines.WIRE.get());
        com.gonzotech.machines.network.ModCompositeAccess.registerSingle(
            com.gonzotech.machines.network.PipeType.HEAT,
            com.gonzotech.machines.registry.ModMachines.HEAT_PIPE.get());
        com.gonzotech.machines.network.ModCompositeAccess.registerSingle(
            com.gonzotech.machines.network.PipeType.WATER,
            com.gonzotech.machines.registry.ModMachines.WATER_PIPE.get());
        com.gonzotech.machines.network.ModCompositeAccess.registerSingle(
            com.gonzotech.machines.network.PipeType.STEAM,
            com.gonzotech.machines.registry.ModMachines.STEAM_PIPE.get());
        LOGGER.info("[Gonzo Tech] Common setup complete — core systems ready to attach.");
    }
}
