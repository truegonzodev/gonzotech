package com.gonzotech.core.event;

import com.gonzotech.chalkboard.notes.*;
import com.gonzotech.chalkboard.progress.PlayerChalkboardProgress;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Native registry/persistence checks; not visual or multiplayer acceptance. */
@GameTestHolder("gonzotech")
@PrefixGameTestTemplate(false)
public final class NotesExpansionGameTests {
    private static void item(GameTestHelper h, String id) {
        if (id == null || id.isEmpty()) return;
        String plain = id.replaceFirst(":\\d+$", "");
        h.assertTrue(BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(plain)) != Items.AIR,
                "Notes refer to registered item: " + plain);
    }

    @GameTest(template = "radiation_empty")
    public static void everyNewIllustrationUsesRegisteredItems(GameTestHelper h) {
        var seals = ScholarNotesContent.PAGES.stream().filter(p -> p.number() == 83)
                .findFirst().orElseThrow().showcaseItems();
        var actual = new java.util.HashSet<String>();
        for (var block : BuiltInRegistries.BLOCK) {
            if (com.gonzotech.cleanroom.CleanRoomDetector.kind(block.defaultBlockState())
                    == com.gonzotech.cleanroom.RoomTopology.Kind.SEAL)
                actual.add(BuiltInRegistries.BLOCK.getKey(block).toString());
        }
        h.assertTrue(new java.util.HashSet<>(seals).equals(actual),
                "room showcase contains exactly all current sealing blocks, including every node tier");
        for (var page : ScholarNotesExpansion.NEW_PAGES) {
            page.showcaseItems().forEach(id -> item(h, id));
            var il = page.illustration();
            if (il == null) continue;
            if (il.leftGrid() != null) il.leftGrid().forEach(id -> item(h,id));
            item(h, il.leftResult());
            if (il.leftSequence() != null) for (var frame : il.leftSequence()) {
                frame.grid().forEach(id -> item(h,id)); item(h,frame.result());
            }
            if (il.structure() != null) il.structure().blocks().forEach(b -> item(h,b.itemId()));
            if (il.flatView() != null) il.flatView().frames().forEach(frame -> frame.forEach(id -> item(h,id)));
        }
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void knowledgeAndFavoritesSurviveSerialization(GameTestHelper h) {
        var progress = new PlayerChalkboardProgress();
        for (String flag : NotesObservedItems.FLAGS) progress.unlockNoteFlag(flag);
        progress.unlockNoteFlag(ScholarNoteFlags.DEBUG_ALL);
        for (int id : new int[]{51, 62, 104, 61}) progress.setFavoriteNote(id, true);
        var stored = PlayerChalkboardProgress.CODEC.encodeStart(JsonOps.INSTANCE, progress).getOrThrow();
        var restored = PlayerChalkboardProgress.CODEC.parse(JsonOps.INSTANCE, stored).getOrThrow();
        h.assertTrue(restored.getNoteFlags().containsAll(NotesObservedItems.FLAGS), "material observations persisted");
        var preview = new NotesState(0, false, false, false, restored.getNoteFlags());
        for (var page : ScholarNotesContent.PAGES)
            h.assertTrue(ScholarNotesContent.isUnlocked(page, preview), "saved debug preview opens page " + page.number());
        restored.forgetNoteFlag(ScholarNoteFlags.DEBUG_ALL);
        h.assertTrue(!ScholarUnlock.TUFF_AND_DISCOVERY_1_2H.isMet(
                new NotesState(0, false, false, false, restored.getNoteFlags())),
                "removing preview restores natural time and discovery gates");
        h.assertTrue(restored.getFavoriteNotes().equals(java.util.List.of(51,62,104,61)),
                "old and new favorites and their order survive the same saved codec");
        var other = new PlayerChalkboardProgress();
        h.assertTrue(other.getNoteFlags().isEmpty(), "knowledge is player-local");
        var favorites = new NotesFavorites(java.util.List.of(51, 62, 104, 61));
        h.assertTrue(favorites.pages().equals(java.util.List.of(51,62,104,61)), "old and new stable IDs accepted");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void lithographyIllustrationsMatchRealLayouts(GameTestHelper h) {
        var actual = com.gonzotech.machines.litho.SiliconFactoryStructure.LAYOUTS;
        for (var page : ScholarNotesExpansion.NEW_PAGES) if (page.number() >= 88 && page.number() <= 90) {
            var model = page.illustration().structure();
            for (int slot = 0; slot < 18; slot++) {
                String expected = switch(actual[page.number()-88][slot]) {
                    case 'D' -> "aluminum_housing";
                    case 'R' -> "porcelain";
                    case 'C' -> "rubber_block";
                    case 'B' -> "bore_stained_glass";
                    case 'S' -> "third_silicon_factory";
                    default -> throw new AssertionError("Unknown layout symbol");
                };
                h.assertTrue(model.at(slot%3,slot/9,(slot%9)/3).itemId().equals("gonzotech:"+expected),
                        "lithography page " + page.number() + " cell " + slot);
            }
        }
        h.succeed();
    }
}
