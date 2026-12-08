package com.gonzotech.core.registry;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.ore.OreDefinition.Host;
import com.gonzotech.core.fluid.ModFluids;
// «Приспособления» (автор 24.09): вёдра жидкостей, ампулы и канистра — сюда.
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GonzoTechMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ORES_TAB = CREATIVE_TABS.register(
        "ores",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.ores"))
            // uranium существует только как DEEPSLATE-вариант — берём его как иконку.
            .icon(() -> new ItemStack(ModItems.ORE_BLOCK_ITEMS.get("uranium").get(Host.DEEPSLATE).get()))
            .displayItems((params, output) -> {
                ModItems.ORE_BLOCK_ITEMS.values().forEach(byHost ->
                    byHost.values().forEach(item -> output.accept(item.get())));
                ModItems.RAW_ORE_ITEMS.values().forEach(item -> output.accept(item.get()));
                ModItems.RAW_ORE_BLOCK_ITEMS.values().forEach(item -> output.accept(item.get()));
                // Порядок во вкладке: слитки → блоки → пыль → самородки.
                ModItems.INGOT_ITEMS.values().forEach(item -> output.accept(item.get()));
                output.accept(ModItems.CUSTOM_ALLOY.get());
                ModItems.METAL_BLOCK_ITEMS.values().forEach(item -> output.accept(item.get()));
                ModItems.DUST_ITEMS.values().forEach(item -> output.accept(item.get()));
                ModItems.NUGGET_ITEMS.values().forEach(item -> output.accept(item.get()));
                output.accept(ModItems.SILICON.get());
            })
            .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FUNCTIONAL_TAB = CREATIVE_TABS.register(
        "functional",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.functional"))
            .icon(() -> new ItemStack(com.gonzotech.machines.registry.ModMachines.STIRLING_ITEM.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.CHALKBOARD_ITEM.get());
                // Заметки учёного — сразу за доской резонанса.
                output.accept(ModItems.SCHOLAR_NOTES.get());
                output.accept(ModItems.STRANGE_WRITING.get());
                // Инструменты: ключ сразу за заметками, затем измерительные приборы.
                output.accept(com.gonzotech.machines.registry.ModMachines.WRENCH.get());
                output.accept(ModItems.MAGNET.get());
                output.accept(ModItems.DOSIMETER.get());
                // Карта памяти — прибор шахтёра, в начале у дозиметра (0.3.261),
                // а не в хвосте блока машин.
                output.accept(com.gonzotech.machines.registry.ModMachines.MEMORY_CARD.get());
                // Пылемер и телифон — рядом с дозиметром как приборы контроля среды.
                output.accept(ModItems.DUST_METER.get());
                // Телифон — сразу за дозиметром (автор, 22.09): совмещает все приборы.
                output.accept(ModItems.TELIFON.get());
                // Солнечные часы — рядом с дозиметром (автор, 2026-09-18).
                output.accept(ModItems.SOLAR_WATCH.get());
                output.accept(ModItems.UV_METER.get());
                output.accept(ModItems.SPEEDOMETER.get());
                // Щипцы и ковш (0.3.79) — инструменты безопасного обращения с
                // опасными предметами/жидкостями: рядом с приборами безопасности.
                output.accept(ModItems.TONGS.get());
                output.accept(ModItems.LADLE.get());
                ModItems.DISCOVERY_ITEMS.forEach(item -> output.accept(item.get()));

                // Фаза 2 — паровая ветка энергетики.
                output.accept(com.gonzotech.machines.registry.ModMachines.FIREBOX_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.BOILER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.STIRLING_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_TURBINE_CASING_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_TURBINE_ROTOR_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_ELECTRIC_FURNACE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.CONDENSER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_PUMP_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_ACCUMULATOR_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_COBBLE_GENERATOR_ITEM.get());

                // Логистика — трубы энергосети + гаечный ключ.
                output.accept(com.gonzotech.machines.registry.ModMachines.WIRE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.HEAT_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.WATER_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.STEAM_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.ITEM_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.UNIVERSAL_FLUID_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.WIRE_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.HEAT_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.WATER_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.STEAM_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.ITEM_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.UNIVERSAL_FLUID_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.UNIVERSAL_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_ITEM_FILTER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRST_ITEM_SCAVENGER_ITEM.get());

                // Технологическая цепочка обработки руды завершает список машин.
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_CRUSHER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_CENTRIFUGE_ITEM.get());


                // Порядок фиксирует progression-витрину второго открытия.
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_WIRE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_HEAT_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_WATER_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_STEAM_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ITEM_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_UNIVERSAL_FLUID_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_WIRE_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_HEAT_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_WATER_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_STEAM_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ITEM_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_UNIVERSAL_FLUID_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_UNIVERSAL_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ACCUMULATOR_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ELECTRIC_FURNACE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ALLOY_FOUNDRY_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_GRINDER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_PRESS_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_LUMBER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ITEM_FILTER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_ITEM_SCAVENGER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_PUMP_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_COBBLE_GENERATOR_ITEM.get());
                // Продвинутый парогенератор — в витрине второго открытия.
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_STEAMGEN_CASING_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_STEAMGEN_CORE_ITEM.get());
                // Ядерная топка и первая стадия реактора — отдельные устройства/детали.
                output.accept(com.gonzotech.machines.registry.ModMachines.SECOND_NUCLEAR_FIREBOX_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_URANIUM_REACTOR_CASING_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_URANIUM_REACTOR_CONTROL_PANEL_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_URANIUM_REACTOR_FUEL_SHEATH_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_URANIUM_REACTOR_VALVE_ITEM.get());
                // Эпоха III (Открытие 3): линейка брожения
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_FERMENTATION_VAT_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_WORT_KETTLE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_DISTILLER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_RECTIFIER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_SNAKETYPE_CONDENSER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_FILLER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_CHEMICAL_PLANT_ITEM.get());
                // Экранированная семья эпохи 3 (0.3.110, автор: «возле химзавода»).
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_WIRE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_HEAT_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_FLUID_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_ITEM_PIPE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_WIRE_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_HEAT_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_FLUID_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_ITEM_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_NODE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_LEAD_PISTON_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_STICKY_LEAD_PISTON_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_LEAD_CHEST_ITEM.get());
                // Эпоха III — оборудование чистой комнаты.
                output.accept(ModItems.AIR_CLEANER_ITEM.get());
                output.accept(ModItems.AIR_FILTER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_DISPENSING_TAP_ITEM.get());
                // 0.3.308: переработка и автошахтер — группа открытия III, рядом с краном.
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_GRINDER_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_ACCUMULATOR_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.PLOTNICK_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.WORK_BLOCK_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SEISMIC_SOURCE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.GEOPHONE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.MINER_DRILL_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.BORE_PIPE_ITEM.get());
                // Литографическая фабрика (эпоха 3) — блок/машина подключаются следующим шагом.
                output.accept(ModItems.THIRD_SILICON_FACTORY.get());
                // ПЦФСОЗ (0.3.109, автор) — возле литографа, не возле ЦФ1УР.
                output.accept(com.gonzotech.machines.registry.ModMachines.PCFSOZ_ITEM.get());
                // Солнечная панель (открытие 4, тир 1) — строго в конце «функционала» (автор).
                output.accept(com.gonzotech.machines.registry.ModMachines.SOLAR_PANEL_ITEM.get());
            })
            .build()
    );

    // ─────────────────────────── Фаза 3: новые вкладки ───────────────────────────

    /** «Снаряжение Gonzo Tech» — сплавные инструменты/броня, хазмат и препараты. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EQUIPMENT_TAB = CREATIVE_TABS.register(
        "equipment",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.equipment"))
            .icon(() -> new ItemStack(ModItems.ALLOY_PICKAXE.get()))
            .displayItems((params, output) -> {
                // Расходники к шкале облучения — во вкладке снаряжения (автор 22.09).
                output.accept(ModItems.RAD_ABSORBENT.get());
                output.accept(ModItems.SEDATIVE.get());
                output.accept(ModItems.CYSTEAMINE.get());
                output.accept(ModItems.PENTACIN.get());
                output.accept(ModItems.DTPA.get());
                output.accept(ModItems.ALLOY_PICKAXE.get());
                output.accept(ModItems.ALLOY_SWORD.get());
                output.accept(ModItems.ALLOY_CHESTPLATE.get());
                output.accept(ModItems.ALLOY_HELMET.get());
                output.accept(ModItems.ALLOY_LEGGINGS.get());
                output.accept(ModItems.ALLOY_BOOTS.get());
                // Хазмат I — рабочий костюм (автор 22.09: вкладка «Снаряжение»).
                ModItems.HAZMAT_PIECES.forEach(item -> output.accept(item.get()));
            })
            .build()
    );

    /** «Блоки Gonzo Tech» — размещаемые декоративные/тестовые блоки. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOCKS_TAB = CREATIVE_TABS.register(
        "blocks",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.blocks"))
            .icon(() -> new ItemStack(ModItems.LUNAR_DIRT_ITEM.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.LUNAR_DIRT_ITEM.get());
                // Строительные материалы переработки — в согласованном порядке.
                output.accept(ModItems.ARMOR_CONCRETE_ITEM.get());
                output.accept(ModItems.REINFORCED_ARMOR_CONCRETE_ITEM.get());
                output.accept(ModItems.DURABLE_CONCRETE_ITEM.get());
                output.accept(ModItems.PORCELAIN_ITEM.get());
                // Резиновый и графитовый блоки — упаковки материалов.
                output.accept(ModItems.RUBBER_BLOCK_ITEM.get());
                output.accept(ModItems.GRAPHITE_BLOCK_ITEM.get());
                output.accept(ModItems.SLAG_CONCRETE_ITEM.get());
                output.accept(ModItems.INDUSTRIAL_CONCRETE_ITEM.get());
                output.accept(ModItems.REINFORCED_INDUSTRIAL_CONCRETE_ITEM.get());
                // Радиационный экран: бариевый бетон и борное стекло (автор 21.09).
                output.accept(ModItems.BARIUM_CONCRETE_ITEM.get());
                output.accept(ModItems.BORE_STAINED_GLASS_ITEM.get());
                // Эпоха III: три двери (автор 22.09, крафт — с «Открытия 3»): свинцовая (0.02),
                // вольфрамовая (0.003) и гермодверь (0.33 — она и для чистого контура).
                output.accept(ModItems.THIRD_HEAVY_DOOR_LEAD_ITEM.get());
                output.accept(ModItems.THIRD_HEAVY_DOOR_TUNGSTEN_ITEM.get());
                output.accept(ModItems.THIRD_HERMETIC_DOOR_ITEM.get());
                // Саспенс: скалковые руины/данжи.
                output.accept(ModItems.LEAD_STAINED_GLASS_ITEM.get());
                output.accept(ModItems.CRIMSON_OBSIDIAN_ITEM.get());
                output.accept(ModItems.SCULK_BRICKS_ITEM.get());
                output.accept(ModItems.CHISELED_SCULK_BRICKS_ITEM.get());
                output.accept(ModItems.SMOOTH_SCULK_BRICKS_ITEM.get());
                output.accept(ModItems.SCULK_BRICK_STAIRS_ITEM.get());
                output.accept(ModItems.SCULK_BRICK_SLAB_ITEM.get());
                output.accept(ModItems.SCULK_BRICK_WALL_ITEM.get());
                // Благородный мох и его классические строительные варианты.
                output.accept(ModItems.NOBLE_MOSS_ITEM.get());
                output.accept(ModItems.SMOOTH_NOBLE_MOSS_ITEM.get());
                output.accept(ModItems.POLISHED_NOBLE_MOSS_ITEM.get());
                output.accept(ModItems.CHISELED_NOBLE_MOSS_ITEM.get());
                output.accept(ModItems.NOBLE_MOSS_SLAB_ITEM.get());
                output.accept(ModItems.NOBLE_MOSS_STAIRS_ITEM.get());
                output.accept(ModItems.NOBLE_MOSS_PILLAR_ITEM.get());
                // Радиация: блоки радиоактивных зон и комплексов.
                output.accept(ModItems.DEAD_DIRT_ITEM.get());
                output.accept(ModItems.DEAD_SAND_ITEM.get());
                output.accept(ModItems.DEAD_STONE_ITEM.get());
                output.accept(ModItems.DEAD_LOG_ITEM.get());
                // Опалённая растительность пустошей (срез ножницами).
                output.accept(ModItems.CHARRED_SAPLING_ITEM.get());
                output.accept(ModItems.SCORCHED_TUFT_ITEM.get());
                output.accept(ModItems.SCORCHED_TUFT_MEDIUM_ITEM.get());
                output.accept(ModItems.SCORCHED_TUFT_LARGE_ITEM.get());
                output.accept(ModItems.CORIUM_ITEM.get());
                // (Вёдра кориума и мёртвой жижи перенесены во вкладку «Приспособления», автор 24.09.)
                output.accept(ModItems.WASTE_BARREL_ITEM.get());
                output.accept(ModItems.DEAD_SLIME_BLOCK_ITEM.get());
                output.accept(ModItems.RADIOACTIVE_SLIME_BLOCK_ITEM.get());
                // Метеоры и старые механизмы: строительные элементы руин.
                output.accept(ModItems.WEATHERED_PLATING_ITEM.get());
                output.accept(ModItems.DEBRIS_ITEM.get());
                output.accept(ModItems.WEATHERED_DEBRIS_ITEM.get());
                output.accept(ModItems.MECHANISMS_ITEM.get());
                output.accept(ModItems.WEATHERED_MECHANISMS_ITEM.get());
                output.accept(ModItems.SILICON_CACHE_ITEM.get());
                output.accept(ModItems.PLASTIC_WASTE_ITEM.get());
                // Фаза 4 — блоки космоса.
                output.accept(ModItems.LUNAR_STONE_ITEM.get());
                output.accept(ModItems.RICH_LUNAR_STONE_ITEM.get());
                output.accept(ModItems.LUNAR_SAND_ITEM.get());
                output.accept(ModItems.MARTIAN_STONE_ITEM.get());
                output.accept(ModItems.RICH_MARTIAN_STONE_ITEM.get());
                output.accept(ModItems.MARTIAN_DIRT_ITEM.get());
                output.accept(ModItems.SUPERDENSE_ICE_ITEM.get());
                output.accept(ModItems.EUROPAN_ICE_ITEM.get());
                output.accept(ModItems.METEOR_ITEM.get());
            })
            .build()
    );

    /** «Компоненты Gonzo Tech» — предметы-ингредиенты для крафтов. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> COMPONENTS_TAB = CREATIVE_TABS.register(
        "components",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.components"))
            .icon(() -> new ItemStack(ModItems.PSEUDO_COIL.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.PAPER_FABRIC.get());
                output.accept(ModItems.PSEUDO_COIL.get());
                output.accept(ModItems.COPPER_PLATE.get());
                output.accept(ModItems.COPPER_WIRE.get());
                output.accept(ModItems.SOUR_AMBER.get());
                output.accept(ModItems.THELYPHONUS_CHITIN.get());
                output.accept(ModItems.EKRAN.get());
                output.accept(ModItems.EKRANED_COPPER_WIRE.get());
                output.accept(ModItems.EKRANED_GOLD_WIRE.get());
                output.accept(ModItems.EKRANED_SILVER_WIRE.get());
                output.accept(ModItems.EKRANED_ALUMINUM_WIRE.get());
                output.accept(ModItems.ALUMINUM_PLATE.get());
                output.accept(ModItems.ALUMINUM_WIRE.get());
                output.accept(ModItems.IRON_PLATE.get());
                output.accept(ModItems.STEEL_PLATE.get());
                output.accept(ModItems.NICKEL_PLATE.get());
                output.accept(ModItems.STAINLESS_STEEL_PLATE.get());
                output.accept(ModItems.GOLD_PLATE.get());
                output.accept(ModItems.GOLD_WIRE.get());
                output.accept(ModItems.SILVER_WIRE.get());
                output.accept(ModItems.REDSTONE_PLATE.get());
                output.accept(ModItems.REDSTONE_CORE.get());
                output.accept(ModItems.TITANIUM_PLATE.get());
                output.accept(ModItems.ZIRCONIUM_PLATE.get());
                output.accept(ModItems.SEMICONDUCTOR_PLATE.get());
                output.accept(ModItems.SEMICONDUCTOR_CORE.get());
                output.accept(ModItems.FLAT_PUNCH.get());
                output.accept(ModItems.WEDGE_PUNCH.get());
                output.accept(ModItems.INGOT_FORM.get());
                output.accept(ModItems.PLATE_FORM.get());
                output.accept(ModItems.CORE_FORM.get());
                output.accept(ModItems.COIL.get());
                output.accept(ModItems.INDUCTIVE_MODULE.get());
                // Базовые компоненты тир-3: предметы и компонентные блоки, без рецептов.
                output.accept(ModItems.ENERGY_MODULE.get());
                output.accept(ModItems.LOGIC_MODULE.get());
                output.accept(ModItems.ELECTRIC_MOTOR.get());
                output.accept(ModItems.TRANSISTOR.get());
                output.accept(ModItems.FLUID_MODULE.get());
                output.accept(ModItems.SHEATHING_ITEM.get());
                output.accept(ModItems.ALUMINUM_HOUSING_ITEM.get());
                // Литографическая линия (автор 28.09.2026).
                output.accept(ModItems.UV_LAMP.get());
                output.accept(ModItems.CHIP_BLANK.get());
                output.accept(ModItems.PHOTORESIST.get());
                output.accept(ModItems.CHIP_BLANKY.get());
                output.accept(ModItems.CHIP_SOUP.get());
                output.accept(ModItems.MOTHERBOARD.get());
                output.accept(ModItems.CHIP_1.get());
                output.accept(ModItems.CHIP_2.get());
                output.accept(ModItems.CHIP_3.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.FIRECLAY_ITEM.get()); // шамот — до всех крошек
                output.accept(ModItems.GRANITE_GRIT.get());
                output.accept(ModItems.ANDESITE_GRIT.get());
                output.accept(ModItems.DIORITE_GRIT.get());
                output.accept(ModItems.TRIO_GRIT.get());
                output.accept(ModItems.CLINKER_GRIT.get());
                output.accept(ModItems.ARMOR_MIX.get());
                // Радиационные замесы (автор 21.09) — сразу за бронезамесом:
                // экранирующий (бариевый бетон) и боросиликатный (борное стекло).
                output.accept(ModItems.BARIUM_MIX.get());
                output.accept(ModItems.BORE_SILICATE_MIX.get());
                output.accept(ModItems.ANDESITE_SILICATE_CLINKER.get());
                output.accept(ModItems.WHITE_PORCELAIN_BATCH.get());
                output.accept(ModItems.REBAR.get());
                // Графитовый материал и его блок — рядом в компонентах.
                output.accept(ModItems.GRAPHITE.get());
                output.accept(ModItems.GRAPHITE_BLOCK_ITEM.get());
                output.accept(ModItems.GUNPOWDER_BLOCK_ITEM.get());
                // Ядерный ряд — изотопы и топливные смеси (автор 21.09).
                output.accept(ModItems.URANIUM_238.get());
                output.accept(ModItems.URANIUM_235.get());
                output.accept(ModItems.URANIUM_233.get());
                output.accept(ModItems.WEAPONS_PLUTONIUM.get());
                output.accept(ModItems.DEMON_CORE.get());
                output.accept(ModItems.PLUTONIUM_238.get());
                output.accept(ModItems.PLUTONIUM_242.get());
                output.accept(ModItems.THORIUM_229.get());
                output.accept(ModItems.URANIUM_FUEL.get());
                output.accept(ModItems.MOX_FUEL.get());
                output.accept(ModItems.TMOX_FUEL.get());
                output.accept(ModItems.SNUP_FUEL.get());
                output.accept(ModItems.UT_FUEL.get());
                output.accept(ModItems.TVEL.get());
                output.accept(ModItems.UF_TVEL.get());
                output.accept(ModItems.DEPRESSED_UF_TVEL.get());
                output.accept(ModItems.EMPTY_HULL.get());
                output.accept(ModItems.EXTREMELY_DANGEROUS_SLAG.get());
                output.accept(ModItems.MODERATELY_DANGEROUS_SLAG.get());
                output.accept(ModItems.ZIRCONIUM_OXIDE.get());
                // Реакторный компонент сохраняет состав и свойства пользовательского сплава.
                output.accept(ModItems.HEAT_EXCHANGER_CELL.get());
                // Полимеры Эпохи III — продукты химзавода (часть применений ещё в плане).
                output.accept(ModItems.POLYETHYLENE.get());
                output.accept(ModItems.POLYVINYL_CHLORIDE.get());
                output.accept(ModItems.CELLULOID.get());
                output.accept(ModItems.RUBBER.get());
                output.accept(ModItems.RESIN.get());
                output.accept(ModItems.RESINOUS_SAWDUST.get());
                output.accept(ModItems.HARD_RESINOUS_SAWDUST.get());
                // Продукты измельчителей (0.3.253, автор) и абразивный наждачкис.
                output.accept(ModItems.CORUNDUM_GRAIN.get());
                output.accept(ModItems.CORUNDUM_ABRASIVE.get());
                output.accept(ModItems.SILICON_CRUMBS.get());
                output.accept(ModItems.DIAMOND_DUST.get());
                output.accept(ModItems.SANDPAPY.get());
                // Химические продукты и реагенты (автор 23-24.09).
                // (Ампулы и вёдра перенесены во вкладку «Приспособления», автор 24.09.)
                output.accept(ModItems.EDTA.get());
                output.accept(ModItems.SODIUM_CYANATE.get());
                output.accept(ModItems.SALT.get());
                output.accept(ModItems.CALCIUM_CHLORIDE.get());
                // (Вёдра жидкостей перенесены во вкладку «Приспособления», автор 24.09.)
            })
            .build()
    );

    /** «Приспособления Gonzo Tech» — тара: вёдра жидкостей, ампулы, канистры (автор 24.09). */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADAPTATIONS_TAB = CREATIVE_TABS.register(
        "adaptations",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.adaptations"))
            .icon(() -> new ItemStack(ModItems.CANISTER.get()))
            .displayItems((params, output) -> {
                // Вёдра жидкостей (автор 24.09: «+ кориум и мёртвая жижа»). Ведро пива
                // и водка остаются в «Приколах».
                output.accept(ModFluids.ETHANOL_BUCKET.get());
                output.accept(ModFluids.FORMALDEHYDE_BUCKET.get());
                output.accept(ModFluids.SULFURIC_ACID_BUCKET.get());
                output.accept(ModItems.ETHYLENE_BUCKET.get());
                output.accept(ModFluids.DISTILLATE_BUCKET.get());
                output.accept(ModFluids.MASH_BUCKET.get());
                output.accept(ModFluids.WORT_BUCKET.get());
                output.accept(ModItems.AMINOBLAZEETHANOL_BUCKET.get());
                output.accept(ModFluids.CORIUM_BUCKET.get());
                output.accept(ModItems.DEAD_SLIME_BUCKET.get());
                // Ампулы.
                output.accept(ModItems.EMPTY_AMPOULE.get());
                output.accept(ModItems.DURABLE_AMPOULE.get());
                output.accept(ModItems.AMPOULE.get());
                output.accept(ModItems.FILLED_DURABLE_AMPOULE.get());
                // Канистра.
                output.accept(ModItems.CANISTER.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.THIRD_BATTERY_ITEM.get());
                // Яйцо призыва «альт-жителя» (автор 27.09.2026) — рядом с вёдрами и канистрой.
                output.accept(ModItems.ALT_SPAWN_EGG.get());
                output.accept(ModItems.THELYPHONUS_SPAWN_EGG.get());
                output.accept(ModItems.OG_CREEPER_SPAWN_EGG.get());
                output.accept(ModItems.BABY_CREEPER.get());
                output.accept(ModItems.CREEPER_ROSE.get());
                output.accept(ModItems.CREEPER_COMPOST.get());
                output.accept(ModItems.CUTE_SOIL.get());
                output.accept(ModItems.VICIOUS_SOIL.get());
                output.accept(ModItems.ACTIVE_SOIL.get());
                output.accept(ModItems.ABSOLUTE_TERRITORY.get());

                // Промышленная взрывчатка — в самом конце вкладки.
                output.accept(ModItems.INDUSTRIAL_TNT_ITEM.get());
                output.accept(ModItems.TUNNEL_TNT_ITEM.get());
            })
            .build()
    );

    /** «Приколы Gonzo Tech» — шуточные предметы и некарфтящиеся админ-инструменты. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GAGS_TAB = CREATIVE_TABS.register(
        "gags",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gonzotech.gags"))
            .icon(() -> new ItemStack(ModItems.OBSIDIAN_BUCKET.get()))
            .displayItems((params, output) -> {
                output.accept(ModItems.OBSIDIAN_BUCKET.get());
                output.accept(ModItems.LEAKY_BUCKET.get());
                // Миска для питомцев (жирные коты, автор 2026-09-19; перенос в
                // «Приколы» 2026-09-20 — фан-предмет, не техно-блок).
                output.accept(ModItems.PET_BOWL_ITEM.get());
                output.accept(ModItems.GONZO_PAINTING.get());
                output.accept(ModItems.BOTCHED_MECHANISM.get());
                output.accept(ModItems.THE_PROTO_MASH.get());
                output.accept(ModItems.THE_FRUIT_MASH.get());
                // Пиво и водка (автор 22.09, 23.09).
                output.accept(ModItems.BEER_MUG.get());
                output.accept(ModItems.BEER_BUCKET.get());
                output.accept(ModItems.VODKA_BOTTLE.get());
                // Админские сингулярности — специально не имеют crafting recipes.
                output.accept(com.gonzotech.machines.registry.ModMachines.SINGULAR_HEAT_SOURCE_ITEM.get());
                output.accept(com.gonzotech.machines.registry.ModMachines.SINGULAR_ENERGY_SOURCE_ITEM.get());
            })
            .build()
    );

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }

    private ModCreativeTabs() {
    }
}
