#!/usr/bin/env python3
"""Notes model compile-gate (0.3.78): the whole chalkboard/notes package is
dependency-free Java, so it is compiled here (ECJ) and smoke-run - syntax
slips like the PAGE_GONZO enum constant placed after the closing ';' are now
caught by suites instead of the author's local build. Runtime checks: the
booklet has 105 stable IDs with no duplicates, illustration factories
construct, structure models keep their block counts.
"""
from pathlib import Path
import os
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parent.parent
NOTES = ROOT / "src/main/java/com/gonzotech/chalkboard/notes"
JAVA_HOME = os.environ.get("JAVA_HOME")
java = str(Path(JAVA_HOME) / "bin/java") if JAVA_HOME else shutil.which("java")
javac = str(Path(JAVA_HOME) / "bin/javac") if JAVA_HOME else shutil.which("javac")
if not java or not Path(java).is_file():
    raise SystemExit("Java 21 required: set JAVA_HOME or PATH")

kind = (NOTES / "NoteIllustrationKind.java").read_text()
# 0.3.78 fix: enum constants are comma-separated; PAGE_GONZO closes the list.
assert 'CRAFTING_FERMENTATION("page_crafting_fermentation.png"),' in kind
assert 'PAGE_GONZO("page_gonzo.png");' in kind
# Устаревший javadoc ядерной топки (262) исправлен на подтверждённые 116.
nfb = (ROOT / "src/main/java/com/gonzotech/machines/block/entity/NuclearFireboxBlockEntity.java").read_text()
assert "a constant 116 GTH/t" in nfb and "constant 262 GTH/t" not in nfb

HARNESS = '''package com.gonzotech.chalkboard.notes;

public class NotesModelSelfTest {
    public static void main(String[] args) {
        var pages = ScholarNotesContent.PAGES;
        if (pages.size() != 105) throw new AssertionError("pages: " + pages.size());
        var ids = new java.util.HashSet<Integer>();
        for (var page : pages) {
            if (!ids.add(page.number())) throw new AssertionError("duplicate ID " + page.number());
        }
        for (int id = 1; id <= 105; id++) {
            if (!ids.contains(id)) throw new AssertionError("missing ID " + id);
        }
        var favorites = new NotesFavorites(java.util.List.of(45, 1, 45, -1, 999));
        if (!favorites.pages().equals(java.util.List.of(45, 1))) throw new AssertionError("sanitize/order");
        if (favorites.set(45, true)) throw new AssertionError("duplicate add");
        favorites.set(45, false);
        favorites.set(45, true);
        if (!favorites.pages().equals(java.util.List.of(1, 45))) throw new AssertionError("readd order");
        if (NotesFavorites.maxScroll(10, 200) != 0 || NotesFavorites.maxScroll(11, 200) != 0
                || NotesFavorites.maxScroll(12, 200) != 12) throw new AssertionError("ribbon capacity");
        try {
            favorites.pages().add(2);
            throw new AssertionError("mutable saved list");
        } catch (UnsupportedOperationException expected) { }
        for (int count : new int[]{0, 1, 10, 11, 12, 51}) {
            double max = NotesFavorites.maxScroll(count, 200);
            if (NotesFavorites.clampScroll(-9, count, 200) != 0) throw new AssertionError("scroll top");
            if (NotesFavorites.clampScroll(9999, count, 200) != max) throw new AssertionError("scroll bottom");
            if (NotesFavorites.edgeAlpha(0, 200, 0, max) != 1) throw new AssertionError("top faded at start");
            if (NotesFavorites.edgeAlpha(199, 200, max, max) != 1) throw new AssertionError("bottom faded at end");
        }
        if (NotesFavorites.edgeAlpha(0, 200, 1, 16) >= 0.1f) throw new AssertionError("top fade");
        if (NotesFavorites.edgeAlpha(199, 200, 1, 16) >= 0.1f) throw new AssertionError("bottom fade");
        var noFlags = new NotesState(71999, true, true, false, java.util.Set.of());
        if (ScholarUnlock.PLAYTIME_1H.isMet(noFlags)) throw new AssertionError("early hour");
        if (!ScholarUnlock.PLAYTIME_1H.isMet(new NotesState(72000, false, false, false, java.util.Set.of()))) throw new AssertionError("hour");
        if (ScholarUnlock.PLAYTIME_2H.isMet(new NotesState(143999, false, false, false, java.util.Set.of()))) throw new AssertionError("early two hours");
        if (!ScholarUnlock.PLAYTIME_2H.isMet(new NotesState(144000, false, false, false, java.util.Set.of()))) throw new AssertionError("two hours");
        for (boolean tier3 : new boolean[]{false, true}) {
            for (boolean necrosis : new boolean[]{false, true}) {
                var state = new NotesState(999999, true, true, tier3,
                        necrosis ? java.util.Set.of(ScholarNoteFlags.NECROSIS) : java.util.Set.<String>of());
                if (ScholarUnlock.NECROSIS_AND_DISCOVERY_3.isMet(state) != (tier3 && necrosis)) throw new AssertionError("necrosis AND");
            }
        }
        var merelyHeldDiscovery = new NotesState(0, false, false, false,
                java.util.Set.of(ScholarNoteFlags.NECROSIS, ScholarNoteFlags.DISCOVERY_3));
        if (ScholarUnlock.NECROSIS_AND_DISCOVERY_3.isMet(merelyHeldDiscovery)) throw new AssertionError("unactivated scroll");
        for (int mask=0; mask<8; mask++) for (boolean unlocked : new boolean[]{false,true}) {
            var flags=new java.util.HashSet<String>();
            if((mask&1)!=0) flags.add(ScholarNoteFlags.URANIUM);
            if((mask&2)!=0) flags.add(ScholarNoteFlags.THORIUM);
            if((mask&4)!=0) flags.add(ScholarNoteFlags.RADIUM);
            var state=new NotesState(0,false,false,unlocked,flags);
            if(ScholarUnlock.RADIATION_AND_DISCOVERY_3.isMet(state)!=(unlocked&&Integer.bitCount(mask)>=2))
                throw new AssertionError("two distinct materials AND activated III: "+mask);
        }
        for(var gate : new ScholarUnlock[]{ScholarUnlock.TUFF_AND_DISCOVERY_1_2H,
                ScholarUnlock.DEEPSLATE_AND_DISCOVERY_1_2H,ScholarUnlock.CALCITE_AND_DISCOVERY_1_2H}) {
            String flag=switch(gate) {
                case TUFF_AND_DISCOVERY_1_2H -> ScholarNoteFlags.TUFF;
                case DEEPSLATE_AND_DISCOVERY_1_2H -> ScholarNoteFlags.DEEPSLATE;
                default -> ScholarNoteFlags.CALCITE;
            };
            for(boolean discovery : new boolean[]{false,true}) for(boolean observed : new boolean[]{false,true})
                for(long time : new long[]{0,143999,144000,144001}) {
                    var state=new NotesState(time,discovery,false,false,observed?java.util.Set.of(flag):java.util.Set.of());
                    if(gate.isMet(state)!=(discovery&&observed&&time>=144000)) throw new AssertionError("renewal gate");
                }
        }
        for(var page : pages) if(page.number()>=62 && page.number()<=104 && (page.chapter()!=ScholarChapter.ERA_1 || page.unlock()!=ScholarUnlock.DISCOVERY_3))
            throw new AssertionError("new main chapter gate");
        for(int id : new int[]{55,56,57}) if(pages.stream().filter(p->p.number()==id).findFirst().orElseThrow().unlock()!=ScholarUnlock.FLAG_DISCOVERY_3)
            throw new AssertionError("metallurgy gate preserved");
        if(ScholarNotesContent.indexOfNumber(62)!=33) throw new AssertionError("main continuation position");
        if(ScholarNotesContent.indexOfNumber(52)!=ScholarNotesContent.indexOfNumber(46)+1) throw new AssertionError("early world pages");
        if(ScholarNotesContent.indexOfNumber(55)!=ScholarNotesContent.indexOfNumber(44)+1) throw new AssertionError("alloy pages");
        if(pages.getLast().number()!=105) throw new AssertionError("radiation at world end");
        for(var page:pages) {
            var il=page.illustration(); if(il==null) continue;
            if(il.leftSequence()!=null) for(var frame:il.leftSequence()) if(frame.grid().size()!=9) throw new AssertionError("frame grid");
            var model=il.structure(); if(model==null) continue;
            var coords=new java.util.HashSet<Long>();
            for(var b:model.blocks()) if(b.x()<0||b.x()>=model.sizeX()||b.y()<0||b.y()>=model.sizeY()||b.z()<0||b.z()>=model.sizeZ()
                    || !coords.add(StructureModel.key(b.x(),b.y(),b.z()))) throw new AssertionError("invalid model cell");
            if(page.number()==83 && (model.blocks().size()!=98||model.at(2,2,2)!=null)) throw new AssertionError("hollow room");
            if(page.number()>=88&&page.number()<=90 && (model.blocks().size()!=18||!model.at(1,1,1).itemId().equals("gonzotech:third_silicon_factory")))
                throw new AssertionError("lithography controller");
        }
        if(!ScholarNoteFlags.URANIUM.equals(NotesObservedItems.flagFor("gonzotech:raw_uranium"))
                ||!ScholarNoteFlags.THORIUM.equals(NotesObservedItems.flagFor("gonzotech:nether_thorium_ore"))
                ||!ScholarNoteFlags.RADIUM.equals(NotesObservedItems.flagFor("gonzotech:radium_dust"))
                ||NotesObservedItems.flagFor("other:radium_dust")!=null
                ||NotesObservedItems.flagFor("minecraft:diamond")!=null) throw new AssertionError("exact material identity");
        var enclosure = pages.getLast();
        if(enclosure.unlock()!=ScholarUnlock.RADIATION_AND_DISCOVERY_3 || enclosure.chapter()!=ScholarChapter.ERA_2
                || enclosure.illustration().structure().blocks().size()!=102)
            throw new AssertionError("lead room page and gate");
        var allFlags=new NotesState(144000,true,true,true,java.util.Set.of(ScholarNoteFlags.URANIUM,ScholarNoteFlags.THORIUM));
        if(!ScholarUnlock.RADIATION_AND_DISCOVERY_3.isMet(allFlags)) throw new AssertionError("no current inventory required");
        var preview = new NotesState(0, false, false, false, java.util.Set.of(ScholarNoteFlags.DEBUG_ALL));
        for (var page : pages) if (!ScholarNotesContent.isUnlocked(page, preview))
            throw new AssertionError("debug preview missed page " + page.number());
        var forgotten = new NotesState(0, false, false, false, java.util.Set.of());
        for (var page : pages) if (page.number() >= 52 && ScholarNotesContent.isUnlocked(page, forgotten))
            throw new AssertionError("debug bypass leaked after forget: " + page.number());
        long illustrated = pages.stream().filter(p -> p.illustration() != null).count();
        if (illustrated < 35) throw new AssertionError("illustrated: " + illustrated);
        if (StructureModel.blastFurnace().blocks().size() != 27) throw new AssertionError("blast model");
        if (StructureModel.turbineMinimum().blocks().size() != 27) throw new AssertionError("turbine model");
        System.out.println("NotesModelSelfTest passed ("
            + pages.size() + " pages, " + illustrated + " illustrated)");
    }
}
'''

with tempfile.TemporaryDirectory(prefix="gonzotech-notes-model-") as output:
    src = Path(output) / "harness" / "NotesModelSelfTest.java"
    src.parent.mkdir(parents=True)
    src.write_text(HARNESS)
    sources = sorted(NOTES.glob("*.java")) + [src]
    if os.environ.get("ECJ_JAR"):
        compiler = [java, "-jar", os.environ["ECJ_JAR"], "-21", "-proc:none"]
    elif javac and Path(javac).is_file():
        compiler = [javac, "--release", "21"]
    else:
        raise SystemExit("javac required (or supply ECJ_JAR with a Java 21 runtime)")
    subprocess.run(compiler + ["-d", output] + [str(p) for p in sources], check=True)
    subprocess.run([java, "-cp", output, "com.gonzotech.chalkboard.notes.NotesModelSelfTest"], check=True)

print("Notes model compile-gate passed (package notes + 105-page booklet)")
