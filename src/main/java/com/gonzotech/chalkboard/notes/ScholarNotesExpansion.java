package com.gonzotech.chalkboard.notes;

import java.util.ArrayList;
import java.util.List;
import com.gonzotech.chalkboard.notes.ScholarPage.Layout;

/** Author-approved continuation. Stable IDs are independent of reading order. */
public final class ScholarNotesExpansion {
    private ScholarNotesExpansion() {}
    public static final List<ScholarPage> NEW_PAGES = List.of(
        new ScholarPage(52, ScholarChapter.ERA_2, ScholarUnlock.TUFF_AND_DISCOVERY_1_2H,
                "gui.gonzotech.notes.n52.title", "gui.gonzotech.notes.n52.body", List.of("minecraft:soul_sand", "minecraft:water_bucket", "minecraft:lava_bucket", "minecraft:tuff"),
                Layout.TEXT_FULL, null),
        new ScholarPage(53, ScholarChapter.ERA_2, ScholarUnlock.DEEPSLATE_AND_DISCOVERY_1_2H,
                "gui.gonzotech.notes.n53.title", "gui.gonzotech.notes.n53.body", List.of("gonzotech:monolith", "minecraft:deepslate"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:monolith", "gonzotech:monolith", "gonzotech:monolith", "gonzotech:monolith", "minecraft:water_bucket", "", "", "", ""), "minecraft:deepslate:16")),
        new ScholarPage(54, ScholarChapter.ERA_2, ScholarUnlock.CALCITE_AND_DISCOVERY_1_2H,
                "gui.gonzotech.notes.n54.title", "gui.gonzotech.notes.n54.body", List.of("minecraft:bone_block", "minecraft:water_bucket", "minecraft:calcite"),
                Layout.TEXT_FULL, null),
        new ScholarPage(55, ScholarChapter.ERA_2, ScholarUnlock.FLAG_DISCOVERY_3,
                "gui.gonzotech.notes.n55.title", "gui.gonzotech.notes.n55.body", List.of("gonzotech:custom_alloy", "gonzotech:alloy_helmet", "gonzotech:alloy_chestplate", "gonzotech:alloy_leggings", "gonzotech:alloy_boots"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "", "", ""), "gonzotech:alloy_helmet"), new NoteIllustration.Craft(List.of("gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy"), "gonzotech:alloy_chestplate"), new NoteIllustration.Craft(List.of("gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "", "gonzotech:custom_alloy"), "gonzotech:alloy_leggings"), new NoteIllustration.Craft(List.of("gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "", "", ""), "gonzotech:alloy_boots")))),
        new ScholarPage(56, ScholarChapter.ERA_2, ScholarUnlock.FLAG_DISCOVERY_3,
                "gui.gonzotech.notes.n56.title", "gui.gonzotech.notes.n56.body", List.of("gonzotech:custom_alloy", "gonzotech:alloy_greatsword"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("", "gonzotech:custom_alloy", "gonzotech:titanium_block", "gonzotech:titanium_block", "gonzotech:custom_alloy", "gonzotech:titanium_block", "gonzotech:rebar", "gonzotech:custom_alloy", ""), "gonzotech:alloy_greatsword")))),
        new ScholarPage(57, ScholarChapter.ERA_2, ScholarUnlock.FLAG_DISCOVERY_3,
                "gui.gonzotech.notes.n57.title", "gui.gonzotech.notes.n57.body", List.of("gonzotech:custom_alloy", "gonzotech:heat_exchanger_cell"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy", "gonzotech:custom_alloy"), "gonzotech:heat_exchanger_cell")))),
        new ScholarPage(58, ScholarChapter.ERA_2, ScholarUnlock.RADIATION_AND_DISCOVERY_3,
                "gui.gonzotech.notes.n58.title", "gui.gonzotech.notes.n58.body", List.of(),
                Layout.TEXT_FULL, null),
        new ScholarPage(59, ScholarChapter.ERA_2, ScholarUnlock.RADIATION_AND_DISCOVERY_3,
                "gui.gonzotech.notes.n59.title", "gui.gonzotech.notes.n59.body", List.of("gonzotech:dosimeter"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:zirconium_plate", "gonzotech:redstone_core", "gonzotech:zirconium_plate", "gonzotech:bore_stained_glass", "gonzotech:vodka_bottle", "gonzotech:semiconductor_plate", "gonzotech:zirconium_plate", "gonzotech:transistor", "gonzotech:zirconium_plate"), "gonzotech:dosimeter")),
        new ScholarPage(60, ScholarChapter.ERA_2, ScholarUnlock.RADIATION_AND_DISCOVERY_3,
                "gui.gonzotech.notes.n60.title", "gui.gonzotech.notes.n60.body", List.of("gonzotech:third_lead_chest"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_block", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_ingot"), "gonzotech:third_lead_chest")),
        new ScholarPage(61, ScholarChapter.ERA_2, ScholarUnlock.RADIATION_AND_DISCOVERY_3,
                "gui.gonzotech.notes.n61.title", "gui.gonzotech.notes.n61.body", List.of("gonzotech:lead_block", "gonzotech:tungsten_block", "gonzotech:barium_concrete", "gonzotech:bore_stained_glass", "gonzotech:lead_stained_glass"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:lead_ingot", "gonzotech:lead_stained_glass", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "minecraft:iron_door", "gonzotech:lead_ingot", "gonzotech:lead_ingot", "gonzotech:lead_stained_glass", "gonzotech:lead_ingot"), "gonzotech:third_heavy_door_lead"), new NoteIllustration.Craft(List.of("gonzotech:tungsten_ingot", "gonzotech:bore_stained_glass", "gonzotech:tungsten_ingot", "gonzotech:tungsten_ingot", "minecraft:iron_door", "gonzotech:tungsten_ingot", "gonzotech:tungsten_ingot", "gonzotech:bore_stained_glass", "gonzotech:tungsten_ingot"), "gonzotech:third_heavy_door_tungsten")))),
        new ScholarPage(62, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n62.title", "gui.gonzotech.notes.n62.body", List.of("gonzotech:hazmat_helmet", "gonzotech:hazmat_chestplate", "gonzotech:hazmat_leggings", "gonzotech:hazmat_boots"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "minecraft:iron_helmet", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric"), "gonzotech:hazmat_helmet"), new NoteIllustration.Craft(List.of("gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "minecraft:iron_chestplate", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric"), "gonzotech:hazmat_chestplate"), new NoteIllustration.Craft(List.of("gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "minecraft:iron_leggings", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric"), "gonzotech:hazmat_leggings"), new NoteIllustration.Craft(List.of("gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "minecraft:iron_boots", "gonzotech:lead_ingot", "gonzotech:paper_fabric", "gonzotech:lead_ingot", "gonzotech:paper_fabric"), "gonzotech:hazmat_boots")))),
        new ScholarPage(63, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n63.title", "gui.gonzotech.notes.n63.body", List.of("gonzotech:dosimeter", "gonzotech:dust_meter"),
                Layout.TEXT_FULL, null),
        new ScholarPage(64, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n64.title", "gui.gonzotech.notes.n64.body", List.of("gonzotech:third_fermentation_vat", "gonzotech:third_wort_kettle", "gonzotech:third_distiller", "gonzotech:third_rectifier"),
                Layout.TEXT_FULL, null),
        new ScholarPage(65, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n65.title", "gui.gonzotech.notes.n65.body", List.of("gonzotech:third_fermentation_vat"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:stainless_steel_plate", "minecraft:barrel", "gonzotech:stainless_steel_plate", "gonzotech:aluminum_plate", "gonzotech:fluid_module", "gonzotech:aluminum_plate", "gonzotech:stainless_steel_plate", "minecraft:cauldron", "gonzotech:stainless_steel_plate"), "gonzotech:third_fermentation_vat")),
        new ScholarPage(66, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n66.title", "gui.gonzotech.notes.n66.body", List.of("gonzotech:third_wort_kettle"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:stainless_steel_plate", "gonzotech:tungsten_ingot", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_ingot", "gonzotech:fluid_module", "gonzotech:stainless_steel_ingot", "minecraft:cauldron", "gonzotech:stainless_steel_plate", "minecraft:cauldron"), "gonzotech:third_wort_kettle")),
        new ScholarPage(67, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n67.title", "gui.gonzotech.notes.n67.body", List.of("gonzotech:third_distiller"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:aluminum_wire", "gonzotech:energy_module", "gonzotech:aluminum_wire", "gonzotech:aluminum_wire", "gonzotech:fluid_module", "gonzotech:aluminum_plate", "gonzotech:stainless_steel_block", "minecraft:cauldron", "gonzotech:stainless_steel_plate"), "gonzotech:third_distiller")),
        new ScholarPage(68, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n68.title", "gui.gonzotech.notes.n68.body", List.of("gonzotech:third_rectifier"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:aluminum_plate", "gonzotech:energy_module", "gonzotech:aluminum_plate", "gonzotech:fluid_module", "gonzotech:stainless_steel_block", "gonzotech:fluid_module", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate"), "gonzotech:third_rectifier")),
        new ScholarPage(69, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n69.title", "gui.gonzotech.notes.n69.body", List.of("gonzotech:third_universal_fluid_pipe", "gonzotech:third_universal_fluid_node", "gonzotech:third_snaketype_condenser", "gonzotech:third_dispensing_tap"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:aluminum_wire", "minecraft:bucket", "gonzotech:aluminum_wire", "gonzotech:aluminum_plate", "gonzotech:aluminum_wire", "gonzotech:aluminum_plate", "gonzotech:aluminum_wire", "minecraft:bucket", "gonzotech:aluminum_wire"), "gonzotech:third_snaketype_condenser"), new NoteIllustration.Craft(List.of("minecraft:bucket", "gonzotech:aluminum_wire", "minecraft:bucket", "minecraft:lever", "gonzotech:aluminum_plate", "minecraft:lever", "gonzotech:aluminum_plate", "gonzotech:aluminum_plate", "gonzotech:aluminum_plate"), "gonzotech:third_dispensing_tap")))),
        new ScholarPage(70, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n70.title", "gui.gonzotech.notes.n70.body", List.of("gonzotech:third_chemical_plant", "gonzotech:platinum_nugget", "gonzotech:palladium_nugget"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:nickel_plate", "gonzotech:tungsten_ingot", "gonzotech:logic_module", "gonzotech:energy_module", "minecraft:crafting_table", "gonzotech:fluid_module", "gonzotech:sheathing", "gonzotech:nickel_plate", "gonzotech:sheathing"), "gonzotech:third_chemical_plant")),
        new ScholarPage(71, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n71.title", "gui.gonzotech.notes.n71.body", List.of("gonzotech:third_filler"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:fluid_module", "gonzotech:energy_module", "gonzotech:fluid_module", "minecraft:bucket", "gonzotech:logic_module", "minecraft:bucket", "gonzotech:nickel_plate", "gonzotech:sheathing", "gonzotech:nickel_plate"), "gonzotech:third_filler")),
        new ScholarPage(72, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n72.title", "gui.gonzotech.notes.n72.body", List.of("gonzotech:canister"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "", "gonzotech:steel_plate", "gonzotech:steel_plate", "gonzotech:fluid_module", "gonzotech:steel_plate", "gonzotech:steel_plate", "", "gonzotech:steel_plate"), "gonzotech:canister"), new NoteIllustration.Craft(List.of("gonzotech:stainless_steel_plate", "", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:fluid_module", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate", "", "gonzotech:stainless_steel_plate"), "gonzotech:canister")))),
        new ScholarPage(73, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n73.title", "gui.gonzotech.notes.n73.body", List.of("gonzotech:empty_ampoule", "gonzotech:durable_ampoule", "minecraft:bucket", "gonzotech:canister"),
                Layout.TEXT_FULL, null),
        new ScholarPage(74, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n74.title", "gui.gonzotech.notes.n74.body", List.of("minecraft:water_bucket", "gonzotech:sulfur_ingot", "gonzotech:sulfuric_acid_bucket"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:water_bucket", "gonzotech:sulfur_ingot", "", "", "", "", "", "", ""), "gonzotech:sulfuric_acid_bucket", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(75, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n75.title", "gui.gonzotech.notes.n75.body", List.of("gonzotech:ethanol_bucket", "gonzotech:sulfur_ingot:2", "gonzotech:aluminum_dust", "gonzotech:ethylene_bucket"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:ethanol_bucket", "gonzotech:sulfur_ingot:2", "gonzotech:aluminum_dust", "", "", "", "", "", ""), "gonzotech:ethylene_bucket", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(76, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n76.title", "gui.gonzotech.notes.n76.body", List.of("gonzotech:ethanol_bucket", "minecraft:blaze_powder:2", "gonzotech:aminoblazeethanol_bucket"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:ethanol_bucket", "minecraft:blaze_powder:2", "", "", "", "", "", "", ""), "gonzotech:aminoblazeethanol_bucket", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(77, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n77.title", "gui.gonzotech.notes.n77.body", List.of("gonzotech:ethanol_bucket", "gonzotech:salt", "minecraft:nether_wart", "minecraft:coal", "gonzotech:formaldehyde_bucket"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:ethanol_bucket", "gonzotech:salt", "minecraft:nether_wart", "minecraft:coal", "", "", "", "", ""), "gonzotech:formaldehyde_bucket", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(78, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n78.title", "gui.gonzotech.notes.n78.body", List.of("minecraft:water_bucket", "minecraft:calcite", "minecraft:water_bucket"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:water_bucket", "minecraft:calcite", "", "", "", "", "", "", ""), "minecraft:water_bucket", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(79, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n79.title", "gui.gonzotech.notes.n79.body", List.of("minecraft:water_bucket", "gonzotech:salt"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:water_bucket", "", "", "", "", "", "", "", ""), "gonzotech:salt", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(80, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n80.title", "gui.gonzotech.notes.n80.body", List.of("minecraft:water_bucket", "gonzotech:salt", "minecraft:calcite", "gonzotech:calcium_ingot", "gonzotech:calcium_chloride"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:water_bucket", "gonzotech:salt", "minecraft:calcite", "gonzotech:calcium_ingot", "", "", "", "", ""), "gonzotech:calcium_chloride", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(81, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n81.title", "gui.gonzotech.notes.n81.body", List.of("gonzotech:sulfuric_acid_bucket", "gonzotech:raw_uranium", "gonzotech:yellow_cake"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:sulfuric_acid_bucket", "gonzotech:raw_uranium", "", "", "", "", "", "", ""), "gonzotech:yellow_cake", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(82, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n82.title", "gui.gonzotech.notes.n82.body", List.of("minecraft:water_bucket", "minecraft:bone_block", "minecraft:calcite"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:water_bucket", "minecraft:bone_block", "", "", "", "", "", "", ""), "minecraft:calcite", "gui.gonzotech.notes.illustration.filler")),
        new ScholarPage(83, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n83.title", "gui.gonzotech.notes.n83.body", List.of("gonzotech:porcelain", "gonzotech:third_hermetic_door", "minecraft:quartz_block", "minecraft:quartz_bricks", "minecraft:quartz_pillar", "minecraft:chiseled_quartz_block", "minecraft:smooth_quartz", "minecraft:white_concrete", "gonzotech:bore_stained_glass", "gonzotech:third_air_cleaner", "gonzotech:third_air_filter", "gonzotech:first_wire_node", "gonzotech:first_heat_node", "gonzotech:first_water_node", "gonzotech:first_steam_node", "gonzotech:first_item_node", "gonzotech:first_universal_fluid_node", "gonzotech:first_universal_node", "gonzotech:second_wire_node", "gonzotech:second_heat_node", "gonzotech:second_water_node", "gonzotech:second_steam_node", "gonzotech:second_item_node", "gonzotech:second_universal_fluid_node", "gonzotech:second_universal_node", "gonzotech:third_wire_node", "gonzotech:third_heat_node", "gonzotech:third_item_node", "gonzotech:third_universal_fluid_node", "gonzotech:third_universal_node"),
                Layout.TEXT_LEFT, NoteIllustration.structureRight(room())),
        new ScholarPage(84, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n84.title", "gui.gonzotech.notes.n84.body", List.of("gonzotech:third_air_cleaner"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:aluminum_wire", "", "gonzotech:aluminum_wire", "gonzotech:electric_motor", "gonzotech:aluminum_housing", "gonzotech:electric_motor", "gonzotech:energy_module", "minecraft:coal_block", "gonzotech:energy_module"), "gonzotech:third_air_cleaner")),
        new ScholarPage(85, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n85.title", "gui.gonzotech.notes.n85.body", List.of("gonzotech:third_air_filter", "gonzotech:platinum_nugget", "gonzotech:palladium_nugget"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:aluminum_wire", "minecraft:hopper", "gonzotech:aluminum_plate", "gonzotech:energy_module", "minecraft:coal_block", "gonzotech:aluminum_housing", "gonzotech:electric_motor", "minecraft:cauldron", "gonzotech:aluminum_plate"), "gonzotech:third_air_filter")),
        new ScholarPage(86, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n86.title", "gui.gonzotech.notes.n86.body", List.of("gonzotech:dust_meter"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:steel_plate", "gonzotech:redstone_core", "gonzotech:steel_plate", "gonzotech:logic_module", "gonzotech:uranium_nugget", "gonzotech:logic_module", "gonzotech:steel_plate", "minecraft:paper", "gonzotech:steel_plate"), "gonzotech:dust_meter")),
        new ScholarPage(87, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n87.title", "gui.gonzotech.notes.n87.body", List.of("gonzotech:chip_soup", "gonzotech:chip_blank", "gonzotech:chip_blanky", "gonzotech:photoresist"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:chip_blanky", "gonzotech:rubber", "gonzotech:copper_wire", "", "", "", "", "", ""), "gonzotech:chip_soup"), new NoteIllustration.Craft(List.of("gonzotech:silicon", "gonzotech:logic_module", "gonzotech:transistor", "gonzotech:semiconductor_plate", "", "", "", "", ""), "gonzotech:chip_blank"), new NoteIllustration.Craft(List.of("gonzotech:chip_blank", "gonzotech:photoresist", "", "", "", "", "", "", ""), "gonzotech:chip_blanky"), new NoteIllustration.Craft(List.of("gonzotech:chromium_dust", "gonzotech:sodium_cyanate", "minecraft:bone_meal", "", "", "", "", "", ""), "gonzotech:photoresist")))),
        new ScholarPage(88, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n88.title", "gui.gonzotech.notes.n88.body", List.of("gonzotech:third_silicon_factory", "gonzotech:chip_1", "gonzotech:porcelain", "gonzotech:aluminum_housing", "gonzotech:rubber_block", "gonzotech:bore_stained_glass"),
                Layout.TEXT_LEFT, NoteIllustration.structureRight(lithography(0))),
        new ScholarPage(89, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n89.title", "gui.gonzotech.notes.n89.body", List.of("gonzotech:third_silicon_factory", "gonzotech:chip_2", "gonzotech:porcelain", "gonzotech:aluminum_housing", "gonzotech:rubber_block", "gonzotech:bore_stained_glass"),
                Layout.TEXT_LEFT, NoteIllustration.structureRight(lithography(1))),
        new ScholarPage(90, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n90.title", "gui.gonzotech.notes.n90.body", List.of("gonzotech:third_silicon_factory", "gonzotech:chip_3", "gonzotech:porcelain", "gonzotech:aluminum_housing", "gonzotech:rubber_block", "gonzotech:bore_stained_glass"),
                Layout.TEXT_LEFT, NoteIllustration.structureRight(lithography(2))),
        new ScholarPage(91, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n91.title", "gui.gonzotech.notes.n91.body", List.of("gonzotech:third_wire", "gonzotech:third_heat_pipe", "gonzotech:third_universal_fluid_pipe", "gonzotech:third_item_pipe"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:second_wire", "gonzotech:lead_ingot", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_wire"), new NoteIllustration.Craft(List.of("gonzotech:second_heat_pipe", "gonzotech:lead_ingot", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_heat_pipe"), new NoteIllustration.Craft(List.of("gonzotech:second_universal_fluid_pipe", "gonzotech:lead_ingot", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_universal_fluid_pipe"), new NoteIllustration.Craft(List.of("gonzotech:second_item_pipe", "gonzotech:lead_ingot", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_item_pipe")))),
        new ScholarPage(92, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n92.title", "gui.gonzotech.notes.n92.body", List.of("gonzotech:third_wire_node", "gonzotech:third_heat_node", "gonzotech:third_universal_fluid_node", "gonzotech:third_item_node", "gonzotech:third_universal_node"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:second_wire_node", "gonzotech:lead_block", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_wire_node"), new NoteIllustration.Craft(List.of("gonzotech:second_heat_node", "gonzotech:lead_block", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_heat_node"), new NoteIllustration.Craft(List.of("gonzotech:second_universal_fluid_node", "gonzotech:lead_block", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_universal_fluid_node"), new NoteIllustration.Craft(List.of("gonzotech:second_item_node", "gonzotech:lead_block", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_item_node"), new NoteIllustration.Craft(List.of("gonzotech:second_universal_node", "gonzotech:lead_block", "gonzotech:zirconium_plate", "gonzotech:rubber", "", "", "", "", ""), "gonzotech:third_universal_node")))),
        new ScholarPage(93, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n93.title", "gui.gonzotech.notes.n93.body", List.of("gonzotech:graphite_block"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite", "gonzotech:graphite"), "gonzotech:graphite_block")),
        new ScholarPage(94, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3,
                "gui.gonzotech.notes.n94.title", "gui.gonzotech.notes.n94.body", List.of("gonzotech:second_grinder", "gonzotech:third_grinder"),
                Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("minecraft:iron_ingot", "gonzotech:cast_iron_block", "minecraft:iron_trapdoor", "minecraft:flint", "minecraft:bucket", "minecraft:diamond", "gonzotech:first_wire_node", "minecraft:iron_block", "gonzotech:pseudo_coil"), "gonzotech:second_grinder")),
        new ScholarPage(95, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n95.title", "gui.gonzotech.notes.n95.body", List.of("gonzotech:third_uranium_reactor_casing", "gonzotech:third_uranium_reactor_control_panel", "gonzotech:third_uranium_reactor_fuel_sheath", "gonzotech:third_uranium_reactor_valve"), Layout.TEXT_LEFT, NoteIllustration.structureRight(reactor())),
        new ScholarPage(96, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n96.title", "gui.gonzotech.notes.n96.body", List.of("gonzotech:third_heat_node", "gonzotech:third_universal_fluid_node", "gonzotech:third_uranium_reactor_valve"), Layout.TEXT_FULL, null),
        new ScholarPage(97, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n97.title", "gui.gonzotech.notes.n97.body", List.of("gonzotech:tvel", "gonzotech:uranium_fuel", "gonzotech:uf_tvel", "gonzotech:depressed_uf_tvel"), Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:zirconium_plate", "gonzotech:core_form", "gonzotech:zirconium_plate", "gonzotech:stainless_steel_plate", "gonzotech:third_heat_node", "gonzotech:stainless_steel_plate", "gonzotech:zirconium_plate", "gonzotech:zirconium_ingot", "gonzotech:zirconium_plate"), "gonzotech:tvel")),
        new ScholarPage(98, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n98.title", "gui.gonzotech.notes.n98.body", List.of("gonzotech:third_grinder", "gonzotech:depressed_uf_tvel", "gonzotech:empty_hull", "gonzotech:moderately_dangerous_slag", "gonzotech:waste_barrel"), Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:stainless_steel_plate", "gonzotech:aluminum_housing", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:second_grinder", "gonzotech:stainless_steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:sandpapy", "gonzotech:stainless_steel_plate"), "gonzotech:third_grinder")),
        new ScholarPage(99, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n99.title", "gui.gonzotech.notes.n99.body", List.of("gonzotech:third_pcfsoz", "gonzotech:yellow_cake", "gonzotech:uranium_238", "gonzotech:uranium_235", "gonzotech:plutonium_dust"), Layout.TEXT_LEFT, NoteIllustration.craftingRight(List.of("gonzotech:energy_module", "gonzotech:chip_2", "gonzotech:transistor", "gonzotech:alnico_block", "gonzotech:fluid_module", "gonzotech:sheathing", "gonzotech:electric_motor", "gonzotech:nickel_plate", "gonzotech:electric_motor"), "gonzotech:third_pcfsoz")),
        new ScholarPage(100, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n100.title", "gui.gonzotech.notes.n100.body", List.of("gonzotech:seismic_source", "gonzotech:geophone", "gonzotech:memory_card", "gonzotech:plotnick", "gonzotech:miner_drill"), Layout.TEXT_LEFT, NoteIllustration.structureRightFlat(3, List.of("gonzotech:geophone", "", "gonzotech:geophone", "", "gonzotech:seismic_source", "", "gonzotech:plotnick", "", "gonzotech:miner_drill"), "gui.gonzotech.notes.illustration.survey")),
        new ScholarPage(101, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n101.title", "gui.gonzotech.notes.n101.body", List.of("gonzotech:plotnick", "gonzotech:memory_card", "gonzotech:work_block"), Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "gonzotech:motherboard", "gonzotech:steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:electric_motor", "gonzotech:stainless_steel_plate", "gonzotech:steel_plate", "gonzotech:aluminum_plate", "gonzotech:steel_plate"), "gonzotech:plotnick"), new NoteIllustration.Craft(List.of("", "gonzotech:aluminum_plate", "gonzotech:second_wire_node", "gonzotech:steel_plate", "gonzotech:energy_module", "gonzotech:steel_plate", "", "", ""), "gonzotech:work_block")))),
        new ScholarPage(102, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n102.title", "gui.gonzotech.notes.n102.body", List.of("gonzotech:miner_drill", "gonzotech:bore_pipe", "gonzotech:work_block"), Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "gonzotech:electric_motor", "gonzotech:steel_plate", "", "gonzotech:stainless_steel_plate", "", "minecraft:diamond", "gonzotech:bore_pipe", "minecraft:diamond"), "gonzotech:miner_drill"), new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "", "gonzotech:steel_plate", "gonzotech:steel_plate", "", "gonzotech:steel_plate", "gonzotech:steel_plate", "", "gonzotech:steel_plate"), "gonzotech:bore_pipe")))),
        new ScholarPage(103, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n103.title", "gui.gonzotech.notes.n103.body", List.of("gonzotech:seismic_source", "gonzotech:geophone", "gonzotech:memory_card"), Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "minecraft:piston", "gonzotech:steel_plate", "gonzotech:stainless_steel_plate", "gonzotech:energy_module", "gonzotech:stainless_steel_plate", "", "gonzotech:electric_motor", ""), "gonzotech:seismic_source")))),
        new ScholarPage(104, ScholarChapter.ERA_1, ScholarUnlock.DISCOVERY_3, "gui.gonzotech.notes.n104.title", "gui.gonzotech.notes.n104.body", List.of("gonzotech:geophone", "gonzotech:memory_card"), Layout.TEXT_LEFT, NoteIllustration.craftingRightCycling(40, List.of(new NoteIllustration.Craft(List.of("gonzotech:steel_plate", "minecraft:quartz", "gonzotech:steel_plate", "gonzotech:copper_wire", "gonzotech:coil", "gonzotech:copper_wire", "", "gonzotech:stainless_steel_plate", ""), "gonzotech:geophone"), new NoteIllustration.Craft(List.of("", "gonzotech:rubber", "", "gonzotech:chip_1", "gonzotech:chip_3", "gonzotech:chip_1", "", "gonzotech:celluloid", ""), "gonzotech:memory_card")))),
        new ScholarPage(105, ScholarChapter.ERA_2, ScholarUnlock.RADIATION_AND_DISCOVERY_3,
                "gui.gonzotech.notes.n105.title", "gui.gonzotech.notes.n105.body",
                List.of("gonzotech:lead_block", "gonzotech:lead_stained_glass", "gonzotech:third_heavy_door_lead",
                        "gonzotech:third_lead_chest", "minecraft:chest", "minecraft:barrel", "gonzotech:uranium_block"),
                Layout.TEXT_LEFT, NoteIllustration.structureRight(leadRoom())));

    public static List<ScholarPage> extend(List<ScholarPage> original) {
        var result = new ArrayList<ScholarPage>();
        for (var page : original) {
            result.add(page);
            if (page.number() == 33) append(result, 62, 104);
            if (page.number() == 46) append(result, 52, 54);
            if (page.number() == 44) append(result, 55, 57);
        }
        append(result, 58, 61);
        append(result, 105, 105);
        return List.copyOf(result);
    }
    private static void append(List<ScholarPage> result, int first, int last) {
        for (var page : NEW_PAGES) if (page.number() >= first && page.number() <= last) result.add(page);
    }
    private static StructureModel reactor() {
        var blocks = new ArrayList<StructureBlock>();
        for (int y=0;y<5;y++) for(int z=0;z<5;z++) for(int x=0;x<5;x++) {
            boolean shell=x==0||x==4||y==0||y==4||z==0||z==4;
            String id=shell ? "third_uranium_reactor_casing" : "graphite_block";
            if(x==2&&y==2&&z==0) id="third_uranium_reactor_control_panel";
            if(x==0&&y==2&&z==2) id="third_universal_node";
            if(x==4&&y==2&&z==2) id="third_uranium_reactor_valve";
            if(x==2&&y==2&&z==2) id="third_uranium_reactor_fuel_sheath";
            blocks.add(new StructureBlock(x,y,z,"gonzotech:"+id));
        }
        return new StructureModel(5,5,5,false,List.copyOf(blocks));
    }
    /** Example only: closed two-block door, nine window blocks and four interior objects. */
    private static StructureModel leadRoom() {
        var blocks = new ArrayList<StructureBlock>();
        for (int y=0;y<5;y++) for(int z=0;z<5;z++) for(int x=0;x<5;x++) {
            String id = null;
            if (x==0||x==4||y==0||y==4||z==0||z==4) {
                id = "gonzotech:lead_block";
                if (y==2 && (((x==0||x==4)&&z>=1&&z<=3) || (z==4&&x>=1&&x<=3)))
                    id = "gonzotech:lead_stained_glass";
                if (x==2&&z==0&&(y==1||y==2)) id = "gonzotech:third_heavy_door_lead";
            } else if (y==1) {
                if (x==1&&z==1) id = "gonzotech:third_lead_chest";
                if (x==3&&z==1) id = "minecraft:chest";
                if (x==1&&z==3) id = "minecraft:barrel";
                if (x==3&&z==3) id = "gonzotech:uranium_block";
            }
            if (id!=null) blocks.add(new StructureBlock(x,y,z,id));
        }
        return new StructureModel(5,5,5,false,List.copyOf(blocks));
    }

    private static StructureModel room() {
        var blocks = new ArrayList<StructureBlock>();
        for (int y=0;y<5;y++) for(int z=0;z<5;z++) for(int x=0;x<5;x++)
            if(x==0||x==4||y==0||y==4||z==0||z==4)
                blocks.add(new StructureBlock(x,y,z,"gonzotech:porcelain"));
        return new StructureModel(5,5,5,false,List.copyOf(blocks));
    }
    private static StructureModel lithography(int variant) {
        String[] patterns={"DRDRCRDRDRBRBSBRBR", "RDRDCDRDRBRBBSBBRB", "DDDDCDDDDRBRBSBRBR"};
        var blocks = new ArrayList<StructureBlock>();
        for(int slot=0;slot<18;slot++) {
            String id=switch(patterns[variant].charAt(slot)) {
                case 'D' -> "aluminum_housing";
                case 'R' -> "porcelain";
                case 'C' -> "rubber_block";
                case 'B' -> "bore_stained_glass";
                case 'S' -> "third_silicon_factory";
                default -> throw new IllegalStateException("Unknown lithography symbol");
            };
            blocks.add(new StructureBlock(slot%3,slot/9,(slot%9)/3,"gonzotech:"+id));
        }
        return new StructureModel(3,2,3,false,List.copyOf(blocks));
    }
}
