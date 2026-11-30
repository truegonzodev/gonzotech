package com.gonzotech.chalkboard.notes;

import java.util.Set;

/** Exact registered material forms, not display names or radiation components. */
public final class NotesObservedItems {
    private NotesObservedItems() {}
    public static final Set<String> FLAGS = Set.of(ScholarNoteFlags.COBBLESTONE,
            ScholarNoteFlags.TUFF, ScholarNoteFlags.DEEPSLATE, ScholarNoteFlags.CALCITE,
            ScholarNoteFlags.URANIUM, ScholarNoteFlags.THORIUM, ScholarNoteFlags.RADIUM);
    public static String flagFor(String itemId) {
        return switch(itemId) {
            case "minecraft:cobblestone" -> ScholarNoteFlags.COBBLESTONE;
            case "minecraft:tuff" -> ScholarNoteFlags.TUFF;
            case "minecraft:deepslate" -> ScholarNoteFlags.DEEPSLATE;
            case "minecraft:calcite" -> ScholarNoteFlags.CALCITE;
            case "gonzotech:deepslate_uranium_ore", "gonzotech:raw_uranium", "gonzotech:raw_uranium_block", "gonzotech:uranium_233", "gonzotech:uranium_235", "gonzotech:uranium_238", "gonzotech:uranium_block", "gonzotech:uranium_dust", "gonzotech:uranium_fuel", "gonzotech:uranium_ingot", "gonzotech:uranium_nugget" -> ScholarNoteFlags.URANIUM;
            case "gonzotech:deepslate_thorium_ore", "gonzotech:nether_thorium_ore", "gonzotech:raw_thorium", "gonzotech:raw_thorium_block", "gonzotech:thorium_229", "gonzotech:thorium_block", "gonzotech:thorium_dust", "gonzotech:thorium_ingot", "gonzotech:thorium_nugget", "gonzotech:thorium_ore" -> ScholarNoteFlags.THORIUM;
            case "gonzotech:radium_block", "gonzotech:radium_dust", "gonzotech:radium_ingot", "gonzotech:radium_nugget" -> ScholarNoteFlags.RADIUM;
            default -> null;
        };
    }
}
