package com.gonzotech.core.registry;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.chalkboard.ChalkboardBlock;
import com.gonzotech.core.block.HeavyDoorBlock;
import com.gonzotech.core.block.GunpowderBlock;
import com.gonzotech.core.block.IndustrialTntBlock;
import com.gonzotech.core.block.NobleMossPillarBlock;
import com.gonzotech.core.block.TunnelTntBlock;
import com.gonzotech.core.block.TungstenAbsorberBlock;
import com.gonzotech.core.fluid.LiquidFireBlock;
import com.gonzotech.core.fluid.ModFluids;
import com.gonzotech.core.fluid.MoltenCoriumBlock;
import com.gonzotech.core.ore.CesiumOreBlock;
import com.gonzotech.core.ore.IodineOreBlock;
import com.gonzotech.core.ore.OreDefinition;
import com.gonzotech.core.ore.OreDefinition.Host;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SlimeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
        DeferredRegister.createBlocks(GonzoTechMod.MOD_ID);

    public static final DeferredBlock<com.gonzotech.core.block.CompostSoilBlock> CUTE_SOIL =
        BLOCKS.registerBlock("cute_soil", props -> new com.gonzotech.core.block.CompostSoilBlock(
            com.gonzotech.core.block.CompostSoilBlock.Kind.CUTE, props), BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    public static final DeferredBlock<com.gonzotech.core.block.CompostSoilBlock> VICIOUS_SOIL =
        BLOCKS.registerBlock("vicious_soil", props -> new com.gonzotech.core.block.CompostSoilBlock(
            com.gonzotech.core.block.CompostSoilBlock.Kind.VICIOUS, props), BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    public static final DeferredBlock<com.gonzotech.core.block.CompostSoilBlock> ACTIVE_SOIL =
        BLOCKS.registerBlock("active_soil", props -> new com.gonzotech.core.block.CompostSoilBlock(
            com.gonzotech.core.block.CompostSoilBlock.Kind.ACTIVE, props), BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    public static final DeferredBlock<com.gonzotech.core.block.CompostSoilBlock> ABSOLUTE_TERRITORY =
        BLOCKS.registerBlock("absolute_territory", props -> new com.gonzotech.core.block.CompostSoilBlock(
            com.gonzotech.core.block.CompostSoilBlock.Kind.ABSOLUTE, props), BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));

    public static final DeferredBlock<net.minecraft.world.level.block.FlowerBlock> CREEPER_ROSE =
        BLOCKS.registerBlock("creeper_rose", props -> new net.minecraft.world.level.block.FlowerBlock(
            new net.minecraft.world.item.component.SuspiciousStewEffects(java.util.List.of()), props),
            BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY));
    public static final DeferredBlock<net.minecraft.world.level.block.FlowerPotBlock> POTTED_CREEPER_ROSE =
        BLOCKS.registerBlock("potted_creeper_rose", props -> new net.minecraft.world.level.block.FlowerPotBlock(
            () -> (net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT,
            CREEPER_ROSE, props), BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_POPPY));

    /** ore id -> (host -> зарегистрированный блок этого host-варианта). */
    public static final Map<String, Map<Host, DeferredBlock<? extends Block>>> ORE_BLOCKS = new LinkedHashMap<>();

    /** One compressed raw-ore block per OreDefinition, keyed by ore id and kept in declaration order. */
    public static final Map<String, DeferredBlock<Block>> RAW_ORE_BLOCKS = new LinkedHashMap<>();

    /**
     * Фаза 3 — «драгоценные» блоки-хранилища из 9 слитков (по одному на КАЖДЫЙ
     * слиток из {@link ModItems#INGOT_IDS}, без исключений). Ключ карты — id блока
     * вида {@code <metal>_block} (у {@code *_ingot} убираем суффикс {@code _ingot}).
     * Все блоки — beacon base (тег {@code minecraft:beacon_base_blocks}).
     */
    public static final Map<String, DeferredBlock<? extends Block>> METAL_BLOCKS = new LinkedHashMap<>();

    /** A normal tungsten block becomes a hidden GTH absorber only when heat plumbing touches it. */
    public static final DeferredBlock<TungstenAbsorberBlock> TUNGSTEN_ABSORBER = BLOCKS.registerBlock(
        "tungsten_block", TungstenAbsorberBlock::new, metalBlockProperties("tungsten"));

    /**
     * Доска резонанса (com.gonzotech.chalkboard): ставится, ПКМ открывает экран
     * конструктора формул. Дерево/мел — не руда, не требует инструмента, ломается
     * быстро. Дизайн-док автора лежит вне репозитория ({@code info/} в .gitignore).
     */
    public static final DeferredBlock<ChalkboardBlock> CHALKBOARD = BLOCKS.registerBlock(
        "chalkboard",
        ChalkboardBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .sound(SoundType.WOOD)
            .strength(2.5f, 3.0f)
    );

    /**
     * Фаза 3 — тестовый размещаемый блок «лунный грунт» (вкладка «Блоки»).
     * Просто ставится; копает лопата, как ванильный dirt-подобный блок.
     */
    public static final DeferredBlock<Block> LUNAR_DIRT = BLOCKS.registerSimpleBlock(
        "lunar_dirt",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(SoundType.GRAVEL)
            .strength(1.1f, 1.6f)
    );

    // ─────────────────────── Материалы переработки: строительные блоки ───────────────────────
    // Свойства уже соответствуют утверждённой таблице. Требуемый вид/тир кирки
    // задаётся ресурсными тегами minecraft:mineable/pickaxe и minecraft:needs_*_tool.
    public static final DeferredBlock<Block> ARMOR_CONCRETE = BLOCKS.registerSimpleBlock(
        "armor_concrete", constructionMaterialProperties(SoundType.STONE, 12.0f, 14.0f, 0.59f));
    public static final DeferredBlock<Block> REINFORCED_ARMOR_CONCRETE = BLOCKS.registerSimpleBlock(
        "reinforced_armor_concrete", constructionMaterialProperties(SoundType.HEAVY_CORE, 20.0f, 24.0f, 0.57f));
    public static final DeferredBlock<Block> DURABLE_CONCRETE = BLOCKS.registerSimpleBlock(
        "durable_concrete", constructionMaterialProperties(SoundType.STONE, 8.0f, 46.0f, 0.58f));
    public static final DeferredBlock<Block> PORCELAIN = BLOCKS.registerSimpleBlock(
        "porcelain", constructionMaterialProperties(SoundType.STONE, 1.0f, 3.0f, 0.60f));
    public static final DeferredBlock<Block> SLAG_CONCRETE = BLOCKS.registerSimpleBlock(
        "slag_concrete", constructionMaterialProperties(SoundType.TUFF, 3.0f, 3.0f, 0.60f));
    public static final DeferredBlock<Block> INDUSTRIAL_CONCRETE = BLOCKS.registerSimpleBlock(
        "industrial_concrete", constructionMaterialProperties(SoundType.STONE, 5.0f, 6.0f, 0.60f));
    public static final DeferredBlock<Block> REINFORCED_INDUSTRIAL_CONCRETE = BLOCKS.registerSimpleBlock(
        "reinforced_industrial_concrete", constructionMaterialProperties(SoundType.STONE, 10.0f, 8.0f, 0.60f));
    /**
     * Бариевый бетон (автор 21.09) — радиационный экран из экранирующего замеса:
     * тяжёлый бетон, самый плотный из строительных. Экранирование задаётся
     * пресетом в {@code RadMaterials} (предмет ×0.03, стена контура ×0.01).
     */
    public static final DeferredBlock<Block> BARIUM_CONCRETE = BLOCKS.registerSimpleBlock(
        "barium_concrete", constructionMaterialProperties(SoundType.STONE, 8.0f, 12.0f, 0.60f));

    // Компонентные блоки тир-3: крафт свободный, показ рецепта — после открытия 3.
    public static final DeferredBlock<Block> SHEATHING = BLOCKS.registerSimpleBlock(
        "sheathing", componentBlockProperties());
    public static final DeferredBlock<Block> ALUMINUM_HOUSING = BLOCKS.registerSimpleBlock(
        "aluminum_housing", componentBlockProperties());
    /** Литография (автор 28.09.2026): резиновый блок — упаковка 9 резины. */
    public static final DeferredBlock<Block> RUBBER_BLOCK = BLOCKS.registerSimpleBlock(
        "rubber_block", componentBlockProperties());
    /** Блок-упаковка: 9 предметов графита в верстаке. */
    public static final DeferredBlock<Block> GRAPHITE_BLOCK = BLOCKS.registerSimpleBlock(
        "graphite_block", BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_BLOCK));
    /** Упакованный порох: загорается от TNT-подобных источников и взрывается мгновенно. */
    public static final DeferredBlock<GunpowderBlock> GUNPOWDER_BLOCK = BLOCKS.registerBlock(
        "gunpowder_block", GunpowderBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TNT));
    /** Промышленный TNT: ванильный фитиль удвоенной длительности и усиленный взрыв. */
    public static final DeferredBlock<IndustrialTntBlock> INDUSTRIAL_TNT = BLOCKS.registerBlock(
        "industrial_tnt", IndustrialTntBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TNT));
    /** Направленный TNT с промышленным фитилём и взрывом вдоль FACING. */
    public static final DeferredBlock<TunnelTntBlock> TUNNEL_TNT = BLOCKS.registerBlock(
        "tunnel_tnt", TunnelTntBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.TNT));
    /** Литография (автор 28.09.2026): фабрика — контроллер многоблока 3×3×2 (верхний центр). */
    public static final DeferredBlock<com.gonzotech.machines.litho.SiliconFactoryBlock> THIRD_SILICON_FACTORY =
        BLOCKS.registerBlock("third_silicon_factory", com.gonzotech.machines.litho.SiliconFactoryBlock::new,
            componentBlockProperties());
    /**
     * Техническая оболочка сформированной литографии: 18 срезов × 3 варианта.
     * Не добывается — распад структуры возвращает оригинальные блоки.
     */
    public static final DeferredBlock<com.gonzotech.machines.litho.SiliconFactoryShellBlock>
        THIRD_SILICON_FACTORY_SHELL = BLOCKS.registerBlock("third_silicon_factory_shell",
            com.gonzotech.machines.litho.SiliconFactoryShellBlock::new,
            BlockBehaviour.Properties.of().strength(0.3f, 3.0f).sound(SoundType.STONE));

    /** Эпоха III: вертикальный редстоун-очиститель воздуха. */
    public static final DeferredBlock<com.gonzotech.cleanroom.AirCleanerBlock> AIR_CLEANER = BLOCKS.registerBlock(
        "third_air_cleaner", com.gonzotech.cleanroom.AirCleanerBlock::new, componentBlockProperties());
    /** Эпоха III: фильтр чистой комнаты, GTU + уголь + Pt/Pd catalyst. */
    public static final DeferredBlock<com.gonzotech.cleanroom.AirFilterBlock> AIR_FILTER = BLOCKS.registerBlock(
        "third_air_filter", com.gonzotech.cleanroom.AirFilterBlock::new, componentBlockProperties());

    private static BlockBehaviour.Properties componentBlockProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(3.0f, 6.0f)
            .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties constructionMaterialProperties(
        SoundType sound, float hardness, float explosionResistance, float friction
    ) {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(sound)
            .strength(hardness, explosionResistance)
            .friction(friction)
            .requiresCorrectToolForDrops();
    }

    // ─────────────────────── Декорации для данжей: «саспенс» ───────────────────────
    // Обычные кубы и ванильные формы кирпичей: специальные модели/BE не нужны.
    public static final DeferredBlock<TransparentBlock> LEAD_STAINED_GLASS = BLOCKS.registerBlock(
        "lead_stained_glass", TransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS));
    /**
     * Борное стекло (автор 21.09) — прозрачный экран контура из боросиликатного
     * замеса. Как и свинцовое стекло, ломается любым инструментом и дропается
     * только с шёлковым касанием. Экранирование — {@code RadMaterials}
     * (предмет ×0.08, стена контура ×0.05).
     */
    public static final DeferredBlock<TransparentBlock> BORE_STAINED_GLASS = BLOCKS.registerBlock(
        "bore_stained_glass", TransparentBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS));

    /**
     * Тяжёлая свинцовая дверь (автор 22.09.2026) — первый элемент чистой комнаты.
     * Два блока в высоту (1×2), раздвижная: закрытая — стенка, ПКМ/редстоун открывают проём.
     * Числа автора: hardness 25, взрывостойкость 8. Хитбокс — габарит модели (6×16×16).
     *
     * <p>Префикс {@code third_} — по правилу «id = Открытие»: и показ рецепта, и крафт гейтятся
     * «Открытием 3» ({@code TierThreeCrafting}). Экранирование — как у свинца (0.02): задаётся
     * одной строкой в {@code RadMaterials} — этим и будут отличаться следующие двери.
     * В теге {@code gonzotech:contour_seal}: закрытая дверь замыкает контур радиации,
     * открытая — дырка. См. {@link com.gonzotech.core.block.HeavyDoorBlock}.</p>
     */
    public static final DeferredBlock<HeavyDoorBlock> THIRD_HEAVY_DOOR_LEAD = BLOCKS.registerBlock(
        "third_heavy_door_lead", HeavyDoorBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(25.0f, 8.0f)
            .noOcclusion()
            .dynamicShape()
            .pushReaction(PushReaction.BLOCK)
            .requiresCorrectToolForDrops());

    /**
     * Тяжёлая вольфрамовая дверь (автор 22.09) — «по такому же аналогу», но сильнее:
     * свинец заменён вольфрамом, свинцовый витраж — борным стеклом. Экранирование —
     * вольфрамовое (0.003). Питч ниже свинцовой: 0.1–0.3.
     */
    public static final DeferredBlock<HeavyDoorBlock> THIRD_HEAVY_DOOR_TUNGSTEN = BLOCKS.registerBlock(
        "third_heavy_door_tungsten", props -> new HeavyDoorBlock(props, 0.1F, 0.2F),
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(25.0f, 8.0f)
            .noOcclusion()
            .dynamicShape()
            .pushReaction(PushReaction.BLOCK)
            .requiresCorrectToolForDrops());

    /**
     * Гермодверь (автор 22.09) — элемент ЧИСТОЙ КОМНАТЫ: алюминиевый корпус, целлулоидная
     * прокладка, железная основа. Защита от фона слабее радиационных дверей — фактор
     * «×0.33», зато именно она годится для чистого контура (сама механика чистой комнаты
     * — через эффект, ждём описания автора). Питч: 1.2–1.4.
     */
    public static final DeferredBlock<HeavyDoorBlock> THIRD_HERMETIC_DOOR = BLOCKS.registerBlock(
        "third_hermetic_door", props -> new HeavyDoorBlock(props, 1.2F, 0.2F),
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(25.0f, 8.0f)
            .noOcclusion()
            .dynamicShape()
            .pushReaction(PushReaction.BLOCK)
            .requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CRIMSON_OBSIDIAN = BLOCKS.registerSimpleBlock(
        "crimson_obsidian", BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN));
    public static final DeferredBlock<Block> SCULK_BRICKS = BLOCKS.registerSimpleBlock(
        "sculk_bricks", sculkBrickProperties());
    public static final DeferredBlock<Block> CHISELED_SCULK_BRICKS = BLOCKS.registerSimpleBlock(
        "chiseled_sculk_bricks", sculkBrickProperties());
    public static final DeferredBlock<Block> SMOOTH_SCULK_BRICKS = BLOCKS.registerSimpleBlock(
        "smooth_sculk_bricks", sculkBrickProperties());
    public static final DeferredBlock<StairBlock> SCULK_BRICK_STAIRS = BLOCKS.registerBlock(
        "sculk_brick_stairs",
        properties -> new StairBlock(SCULK_BRICKS.get().defaultBlockState(), properties),
        sculkBrickProperties());
    public static final DeferredBlock<SlabBlock> SCULK_BRICK_SLAB = BLOCKS.registerBlock(
        "sculk_brick_slab", SlabBlock::new, sculkBrickProperties());
    /** «Ограда» следует vanilla-логике stone-brick wall, а не деревянного fence. */
    public static final DeferredBlock<WallBlock> SCULK_BRICK_WALL = BLOCKS.registerBlock(
        "sculk_brick_wall", WallBlock::new, sculkBrickProperties());

    // Снеговой слой не может опираться на блоки семейства благородного мха (vanilla tag + snowfall hook).
    public static final DeferredBlock<Block> NOBLE_MOSS = BLOCKS.registerSimpleBlock(
        "noble_moss", nobleMossProperties());
    public static final DeferredBlock<Block> SMOOTH_NOBLE_MOSS = BLOCKS.registerSimpleBlock(
        "smooth_noble_moss", nobleMossProperties());
    public static final DeferredBlock<Block> POLISHED_NOBLE_MOSS = BLOCKS.registerSimpleBlock(
        "polished_noble_moss", nobleMossProperties());
    public static final DeferredBlock<Block> CHISELED_NOBLE_MOSS = BLOCKS.registerSimpleBlock(
        "chiseled_noble_moss", nobleMossProperties());
    public static final DeferredBlock<SlabBlock> NOBLE_MOSS_SLAB = BLOCKS.registerBlock(
        "noble_moss_slab", SlabBlock::new, nobleMossProperties());
    public static final DeferredBlock<StairBlock> NOBLE_MOSS_STAIRS = BLOCKS.registerBlock(
        "noble_moss_stairs",
        properties -> new StairBlock(NOBLE_MOSS.get().defaultBlockState(), properties),
        nobleMossProperties());
    public static final DeferredBlock<NobleMossPillarBlock> NOBLE_MOSS_PILLAR = BLOCKS.registerBlock(
        "noble_moss_pillar", NobleMossPillarBlock::new, nobleMossProperties());

    // ───────────────────────────── Декорации радиации ─────────────────────────────
    public static final DeferredBlock<Block> DEAD_DIRT = BLOCKS.registerSimpleBlock(
        "dead_dirt", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .sound(SoundType.GRAVEL).strength(1.05f, 6.0f));
    public static final DeferredBlock<com.gonzotech.space.block.GonzoFallingBlock> DEAD_SAND = BLOCKS.registerBlock(
        "dead_sand", com.gonzotech.space.block.GonzoFallingBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).sound(SoundType.GRAVEL).strength(0.5f, 0.5f));
    public static final DeferredBlock<Block> DEAD_STONE = BLOCKS.registerSimpleBlock(
        "dead_stone", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(2.55f, 6.0f));
    /** Ванильный pillar-state нужен: копируемые свойства OAK_LOG считывают AXIS. */
    public static final DeferredBlock<RotatedPillarBlock> DEAD_LOG = BLOCKS.registerBlock(
        "dead_log", RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG));
    /** Опалённая растительность (cross-модель, без age): саженец и три размера пучка. */
    public static final DeferredBlock<com.gonzotech.core.block.DeadVegetationBlock> CHARRED_SAPLING = BLOCKS.registerBlock(
        "charred_sapling", com.gonzotech.core.block.DeadVegetationBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<com.gonzotech.core.block.DeadVegetationBlock> SCORCHED_TUFT = BLOCKS.registerBlock(
        "scorched_tuft", com.gonzotech.core.block.DeadVegetationBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<com.gonzotech.core.block.DeadVegetationBlock> SCORCHED_TUFT_MEDIUM = BLOCKS.registerBlock(
        "scorched_tuft_medium", com.gonzotech.core.block.DeadVegetationBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ));
    public static final DeferredBlock<com.gonzotech.core.block.DeadVegetationBlock> SCORCHED_TUFT_LARGE = BLOCKS.registerBlock(
        "scorched_tuft_large", com.gonzotech.core.block.DeadVegetationBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.SHORT_GRASS)
            .offsetType(BlockBehaviour.OffsetType.XZ));
    /** Застывший кориум — результат реакции расплавленного кориума с водой (аналог обсидиана). */
    public static final DeferredBlock<Block> CORIUM = BLOCKS.registerSimpleBlock(
        "corium", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.STONE));
    /** Gray lava-like fluid block produced by Nuclear Firebox meltdown. */
    public static final DeferredBlock<LiquidBlock> MOLTEN_CORIUM = BLOCKS.registerBlock(
        "molten_corium", properties -> new MoltenCoriumBlock(ModFluids.MOLTEN_CORIUM.get(), properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA));
    /** Этанол (ректификат) — чистый спирт в мире. */
    public static final DeferredBlock<LiquidBlock> ETHANOL = BLOCKS.registerBlock(
        "ethanol", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.ETHANOL, com.gonzotech.core.fluid.ModFluidBlock.Kind.ETHANOL, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Формальдегид — едкая жидкость в мире. */
    public static final DeferredBlock<LiquidBlock> FORMALDEHYDE = BLOCKS.registerBlock(
        "formaldehyde", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.FORMALDEHYDE, com.gonzotech.core.fluid.ModFluidBlock.Kind.FORMALDEHYDE, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Поверхностный огонь этанола/ректификата; не имеет предмета блока. */
    public static final DeferredBlock<LiquidFireBlock> RECTIFICATE_FIRE = BLOCKS.registerBlock(
        "rectificate_fire", properties -> new LiquidFireBlock(ModFluids.ETHANOL,
            ModParticles.ETHANOL_FIRE_DUST, ModParticles.ETHANOL_FIRE_DUST_LARGE, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.FIRE)
            .lightLevel(state -> state.getValue(LiquidFireBlock.ACTIVE) ? 12 : 0).noLootTable());
    /** Поверхностный голубой огонь формальдегида; не имеет предмета блока. */
    public static final DeferredBlock<LiquidFireBlock> FORMALDEHYDE_FIRE = BLOCKS.registerBlock(
        "formaldehyde_fire", properties -> new LiquidFireBlock(ModFluids.FORMALDEHYDE,
            ModParticles.FORMALDEHYDE_FIRE_DUST, ModParticles.FORMALDEHYDE_FIRE_DUST_LARGE, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.FIRE)
            .lightLevel(state -> state.getValue(LiquidFireBlock.ACTIVE) ? 11 : 0).noLootTable());
    /** Серная кислота — едкая кислота в мире. */
    public static final DeferredBlock<LiquidBlock> SULFURIC_ACID = BLOCKS.registerBlock(
        "sulfuric_acid", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.SULFURIC_ACID, com.gonzotech.core.fluid.ModFluidBlock.Kind.SULFURIC_ACID, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Дистиллят — промежуточный спиртовой продукт в мире. */
    public static final DeferredBlock<LiquidBlock> DISTILLATE = BLOCKS.registerBlock(
        "distillate", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.DISTILLATE, com.gonzotech.core.fluid.ModFluidBlock.Kind.DISTILLATE, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Брага — густая бродящая масса в мире. */
    public static final DeferredBlock<LiquidBlock> MASH = BLOCKS.registerBlock(
        "mash", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.MASH, com.gonzotech.core.fluid.ModFluidBlock.Kind.MASH, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Сусло — охлаждённое охмелённое сусло в мире. */
    public static final DeferredBlock<LiquidBlock> WORT = BLOCKS.registerBlock(
        "wort", properties -> new com.gonzotech.core.fluid.ModFluidBlock(ModFluids.WORT, com.gonzotech.core.fluid.ModFluidBlock.Kind.WORT, properties),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    /** Канистра: ёмкость под любые жидкости (8000 mB). */
    public static final DeferredBlock<com.gonzotech.core.block.CanisterBlock> CANISTER = BLOCKS.registerBlock(
        "canister", com.gonzotech.core.block.CanisterBlock::new,
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.METAL).strength(2.0f, 6.0f).noOcclusion());
    /**
     * Будущий схрон реакторных шлаков и блок природных структур (автор 27.09).
     * Простой Block без BE; пресеты 0.7 mZt/s и 2.3 mTx/s, защита выброшенного
     * предмета/отсеивателя через item-tag non_disposable. Не контейнер с GUI.
     */
    public static final DeferredBlock<Block> WASTE_BARREL = BLOCKS.registerSimpleBlock(
        "waste_barrel", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
            .sound(SoundType.METAL).strength(2.0f, 6.0f));
    /** Мёртвая жижа: зыбкость рыхлого снега + пружинность слизи (см. DeadSlimeBlock). */
    public static final DeferredBlock<com.gonzotech.core.block.DeadSlimeBlock> DEAD_SLIME_BLOCK = BLOCKS.registerBlock(
        "dead_slime_block", com.gonzotech.core.block.DeadSlimeBlock::new,
        // noCollission() в свойствах НЕ ставим: он обнуляет blocksMotion(), а вода
        // через FlowingFluid.canHoldFluid смотрит именно его — входила в клетку и
        // ломала жижу с дропом (автор 2026-09-19: «вода не должна её смывать»).
        // Проходимость сущностей даёт сам класс — getCollisionShape() = empty().
        BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK));
    public static final DeferredBlock<SlimeBlock> RADIOACTIVE_SLIME_BLOCK = BLOCKS.registerBlock(
        "radioactive_slime_block", SlimeBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.SLIME_BLOCK));
    /** Миска для питомцев (автор 2026-09-19, «ЖИРНЫЕ КОТЫ»): см. swag/PetBowlBlock. */
    public static final DeferredBlock<com.gonzotech.swag.PetBowlBlock> PET_BOWL = BLOCKS.registerBlock(
        "pet_bowl", com.gonzotech.swag.PetBowlBlock::new,
        BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.METAL).noOcclusion());

    // ─────────────────── Декорации метеоров и старых механизмов ───────────────────
    public static final DeferredBlock<Block> WEATHERED_PLATING = BLOCKS.registerSimpleBlock(
        "weathered_plating", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).sound(SoundType.COPPER));
    public static final DeferredBlock<Block> DEBRIS = BLOCKS.registerSimpleBlock(
        "debris", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.STONE));
    public static final DeferredBlock<Block> WEATHERED_DEBRIS = BLOCKS.registerSimpleBlock(
        "weathered_debris", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).sound(SoundType.COPPER));
    /** Единственный анимированный куб: textures/block/desolation/mechanisms.png.mcmeta. */
    public static final DeferredBlock<Block> MECHANISMS = BLOCKS.registerSimpleBlock(
        "mechanisms", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.STONE));
    public static final DeferredBlock<Block> WEATHERED_MECHANISMS = BLOCKS.registerSimpleBlock(
        "weathered_mechanisms", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).sound(SoundType.COPPER));
    /** Будущий источник кремния в структурах; лут кремния уже есть, это не контейнер с BE. */
    public static final DeferredBlock<Block> SILICON_CACHE = BLOCKS.registerSimpleBlock(
        "silicon_cache", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.STONE));
    public static final DeferredBlock<Block> PLASTIC_WASTE = BLOCKS.registerSimpleBlock(
        "plastic_waste", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).sound(SoundType.GRAVEL));

    private static BlockBehaviour.Properties sculkBrickProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).sound(SoundType.SCULK);
    }

    private static BlockBehaviour.Properties nobleMossProperties() {
        // Vanilla stone hardness/resistance; correct drops require a pickaxe (mineable/pickaxe tag).
        return BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
            .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties rawOreBlockProperties() {
        // Deepslate hardness ×1.5; stone blast resistance ×1.8. Any stone-tier
        // or better pickaxe is a valid drop tool; higher tiers only mine faster.
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            // Minecraft 1.21.4 exposes iron's shared sound family as METAL.
            .sound(SoundType.METAL)
            .strength(4.5f, 10.8f)
            .requiresCorrectToolForDrops();
    }

    // ─────────────────────────── Фаза 4: блоки космоса ───────────────────────────
    // Плейсхолдер-текстуры (см. textures/block/*.png). Балансы прочности пока
    // грубые: породы — как камень, грунты/песок — как земля/песок. Все блоки
    // копаются киркой (породы) / лопатой (грунты, песок) — теги ниже в data/.

    /**
     * Свойства блока-хранилища: normal = 5.0/6.0, soft = −30%/−40%, hard =
     * +75%/+50%. Серный блок задан отдельно, согласно утверждённой таблице.
     */
    private static BlockBehaviour.Properties metalBlockProperties(String metalId) {
        if (metalId.equals("sulfur")) {
            return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_YELLOW)
                .sound(SoundType.NETHERRACK)
                .strength(3.0f, 1.0f)
                .friction(0.70f)
                .requiresCorrectToolForDrops();
        }

        float hardness = 5.0f;
        float explosionResistance = 6.0f;
        if (Metals.hasSoftStorageBlock(metalId)) {
            hardness *= 0.70f;
            explosionResistance *= 0.60f;
        } else if (Metals.hasHardStorageBlock(metalId)) {
            hardness *= 1.75f;
            explosionResistance *= 1.50f;
        }
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .sound(SoundType.METAL)
            .strength(hardness, explosionResistance)
            .requiresCorrectToolForDrops();
    }

    /** Луна: базовая порода недр (аналог камня). */
    public static final DeferredBlock<Block> LUNAR_STONE = BLOCKS.registerSimpleBlock(
        "lunar_stone",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .strength(3.2f, 5.0f)
            .requiresCorrectToolForDrops()
    );

    /** Луна: «богатая» порода — жилы/вкрапления в недрах. */
    public static final DeferredBlock<Block> RICH_LUNAR_STONE = BLOCKS.registerSimpleBlock(
        "rich_lunar_stone",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(SoundType.STONE)
            .strength(4.0f, 5.0f)
            .requiresCorrectToolForDrops()
    );

    /** Луна: поверхностный «лунный песок» — падает как ванильный песок. */
    public static final DeferredBlock<com.gonzotech.space.block.GonzoFallingBlock> LUNAR_SAND =
        BLOCKS.registerBlock(
            "lunar_sand",
            com.gonzotech.space.block.GonzoFallingBlock::new,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .sound(SoundType.SAND)
                .strength(1.1f, 0.5f)
        );

    /** Марс: базовая порода недр. */
    public static final DeferredBlock<Block> MARTIAN_STONE = BLOCKS.registerSimpleBlock(
        "martian_stone",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.STONE)
            .strength(3.2f, 5.0f)
            .requiresCorrectToolForDrops()
    );

    /** Марс: «богатая» порода — жилы/вкрапления. */
    public static final DeferredBlock<Block> RICH_MARTIAN_STONE = BLOCKS.registerSimpleBlock(
        "rich_martian_stone",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.STONE)
            .strength(4.0f, 5.0f)
            .requiresCorrectToolForDrops()
    );

    /** Марс: поверхностный грунт (как земля, не падает). */
    public static final DeferredBlock<Block> MARTIAN_DIRT = BLOCKS.registerSimpleBlock(
        "martian_dirt",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE)
            .sound(SoundType.GRAVEL)
            .strength(1.6f, 1.2f)
    );

    /** Европа: «сверхплотный лёд» глубинного панциря (не тает, скользкий). */
    public static final DeferredBlock<Block> SUPERDENSE_ICE = BLOCKS.registerSimpleBlock(
        "superdense_ice",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .sound(SoundType.STONE)
            .strength(70.0f, 10.0f)
            .friction(0.9938f)
            .requiresCorrectToolForDrops()
    );

    /** Европа: верхний «европианский лёд» корки/глыб (не тает). */
    public static final DeferredBlock<Block> EUROPAN_ICE = BLOCKS.registerSimpleBlock(
        "europan_ice",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE)
            .sound(SoundType.GLASS)
            .strength(1.0f, 1.0f)
            .friction(0.94f)
            .requiresCorrectToolForDrops()
    );

    /** Метеорит: тёмная космическая порода парящих глыб (орбиты/открытый космос). */
    public static final DeferredBlock<Block> METEOR = BLOCKS.registerSimpleBlock(
        "meteor",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .sound(SoundType.DEEPSLATE)
            .strength(9.0f, 8.0f)
            .requiresCorrectToolForDrops()
    );

    static {
        for (OreDefinition ore : OreDefinition.ALL) {
            Map<Host, DeferredBlock<? extends Block>> byHost = new EnumMap<>(Host.class);
            // Каждый host-вариант руды — самостоятельный блок СО СВОИМ loot table
            // файлом (data/gonzotech/loot_table/blocks/<host_prefix><id>_ore.json,
            // подхватывается по умолчанию по имени блока). Раньше здесь была
            // попытка сэкономить на файлах через lootFrom(), но: (1) она не
            // компилировалась в этой версии BlockBehaviour.Properties, и (2) даже
            // если бы скомпилировалась — она была бы концептуально неверной:
            // глубиносланцевый вариант должен дропать СЕБЯ (или свой raw_-предмет),
            // а не item канонического (например, каменного) варианта. Поэтому
            // никакого lootFrom(...) — просто обычная регистрация, лут берётся
            // автоматически по имени блока из уже существующего per-host файла.
            for (Host host : ore.hosts()) {
                // Звук по host'у: камень и кальцит — обычный STONE (у кальцита нет
                // отдельного "рудного" звука, решили не выделять), сланец — свой
                // DEEPSLATE (раньше по ошибке тоже попадал в ветку STONE), незер —
                // NETHER_ORE как и было (звук устраивает, не трогаем).
                SoundType sound = switch (host) {
                    case NETHER -> SoundType.NETHER_ORE;
                    case DEEPSLATE -> SoundType.DEEPSLATE;
                    case STONE, CALCITE -> SoundType.STONE;
                };
                BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .mapColor(host == Host.NETHER ? MapColor.NETHER : MapColor.STONE)
                    .sound(sound)
                    .strength(ore.hardness(host), ore.resistance())
                    .requiresCorrectToolForDrops();

                DeferredBlock<? extends Block> block;
                if (ore.id().equals("iodine")) {
                    // Йод: опыт (DropExperienceBlock) + фиолетовые reddust-партиклы
                    // при ударе/ПКМ — см. IodineOreBlock (как у редстоуна, без LIT).
                    block = BLOCKS.registerBlock(ore.blockId(host), p -> new IodineOreBlock(ore.experience(), p), props);
                } else if (ore.id().equals("cesium")) {
                    // Цезий: маленький «взрыв» (урон + частицы, без разрушения) при
                    // взаимодействии, если руда открыта воздуху/воде; КД 8 тиков per-block.
                    block = BLOCKS.registerBlock(ore.blockId(host), CesiumOreBlock::new, props);
                } else if (ore.dropsExperience()) {
                    // Опыт как у ванильных руд (уголь/лазурит/редстоун): блок регистрируется
                    // как DropExperienceBlock, XP вычисляется в NeoForge-потоке
                    // BlockDropsEvent -> getExpDrop -> EnchantmentHelper.processBlockExperience,
                    // а шёлковое касание гасит его ванильным эффектом block_experience (set 0).
                    block = BLOCKS.registerBlock(ore.blockId(host), p -> new DropExperienceBlock(ore.experience(), p), props);
                } else {
                    block = BLOCKS.registerSimpleBlock(ore.blockId(host), props);
                }
                byHost.put(host, block);
            }
            ORE_BLOCKS.put(ore.id(), byHost);
            String rawBlockId = ore.rawItemId() + "_block";
            RAW_ORE_BLOCKS.put(ore.id(), BLOCKS.registerSimpleBlock(rawBlockId, rawOreBlockProperties()));
        }

        // Блоки-хранилища из слитков: мягкие/обычные/прочные материалы имеют
        // разные утверждённые значения hardness и blast resistance; серный блок
        // намеренно особый. Все остаются базой маяка (тег beacon_base_blocks).
        for (String ingotId : Metals.INGOT_IDS) {
            String metalId = Metals.base(ingotId);
            String blockId = metalId + "_block";
            if (metalId.equals("tungsten")) {
                METAL_BLOCKS.put(blockId, TUNGSTEN_ABSORBER);
            } else {
                METAL_BLOCKS.put(blockId, BLOCKS.registerSimpleBlock(blockId, metalBlockProperties(metalId)));
            }
        }
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {
    }
}