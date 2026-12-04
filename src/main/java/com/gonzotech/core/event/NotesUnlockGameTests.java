package com.gonzotech.core.event;

import com.gonzotech.chalkboard.network.NotesNetwork;
import com.gonzotech.chalkboard.notes.*;
import com.gonzotech.chalkboard.progress.PlayerChalkboardProgress;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtOps;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class NotesUnlockGameTests {
    @GameTest(template="radiation_empty")
    public static void noteAvailabilityTransitionsPersist(GameTestHelper h) {
        var progress=new PlayerChalkboardProgress();
        var initial=NotesNetwork.visiblePages(new NotesState(0,false,false,false,Set.of()));
        h.assertTrue(progress.observeVisibleNotes(initial).isEmpty(),"initial available pages do not spam on login");
        var timed=NotesNetwork.visiblePages(new NotesState(6000,false,false,false,Set.of()));
        var added=progress.observeVisibleNotes(timed);
        h.assertTrue(!added.isEmpty() && Collections.disjoint(added,initial),"time gate creates only new page delta");
        h.assertTrue(progress.observeVisibleNotes(timed).isEmpty(),"repeated sync is silent");
        var saved=PlayerChalkboardProgress.CODEC.encodeStart(NbtOps.INSTANCE,progress).getOrThrow();
        var restored=PlayerChalkboardProgress.CODEC.parse(NbtOps.INSTANCE,saved).getOrThrow();
        h.assertTrue(!restored.notesVisibilityChanged(timed) && restored.observeVisibleNotes(timed).isEmpty(),"relog retains baseline without duplicate toasts");
        restored.observeVisibleNotes(initial);
        h.assertTrue(restored.observeVisibleNotes(timed).equals(added),"debug forget then real unlock notifies again");
        var existing=new PlayerChalkboardProgress();
        h.assertTrue(existing.observeVisibleNotes(timed).isEmpty(),"old saves initialize silently");
        var fields=((net.minecraft.nbt.CompoundTag)saved).copy();fields.remove("notesObserved");fields.remove("visibleNotes");
        var legacy=PlayerChalkboardProgress.CODEC.parse(NbtOps.INSTANCE,fields).getOrThrow();
        h.assertTrue(legacy.observeVisibleNotes(timed).isEmpty(),"old codec fields optional");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void everyPageUsesBookPredicate(GameTestHelper h) {
        var cases=List.of(new NotesState(0,false,false,false,Set.of()),
            new NotesState(6000,true,false,false,Set.of()),
            new NotesState(144000,true,true,true,Set.of(ScholarNoteFlags.TUFF,ScholarNoteFlags.URANIUM)),
            new NotesState(144000,true,true,true,Set.of(ScholarNoteFlags.TUFF,ScholarNoteFlags.URANIUM,ScholarNoteFlags.THORIUM)),
            new NotesState(0,false,false,false,Set.of(ScholarNoteFlags.DEBUG_ALL)));
        for(var state:cases) {
            var visible=NotesNetwork.visiblePages(state);
            for(var page:ScholarNotesContent.PAGES)
                h.assertTrue(visible.contains(page.number())==(page.titleKey()!=null && ScholarNotesContent.isUnlocked(page,state)),"same predicate for page "+page.number());
        }
        var before=NotesNetwork.visiblePages(cases.get(2));var after=NotesNetwork.visiblePages(cases.get(3));
        h.assertTrue(!before.contains(58) && after.contains(58),"radiation waits for two different materials");
        h.assertTrue(before.contains(52),"time + tier + tuff gate");
        h.succeed();
    }
}
