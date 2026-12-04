package com.gonzotech.chalkboard.progress;

import com.gonzotech.chalkboard.core.Quantity;
import com.gonzotech.chalkboard.notes.NotesFavorites;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Per-player progress attachment for Chalkboard / Resonance progression.
 * Maintains persistent formula states and a continuous global chalk drawing
 * that never resets across discovery completions unless explicitly cleared.
 */
public class PlayerChalkboardProgress {

    public static final Codec<PlayerChalkboardProgress> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("currentDiscoveryIndex").forGetter(PlayerChalkboardProgress::getCurrentDiscoveryIndex),
                    Codec.INT.listOf().fieldOf("unlockedRecipeTiers").forGetter(p -> new ArrayList<>(p.getUnlockedRecipeTiers())),
                    Codec.STRING.listOf().fieldOf("unlockedSecretQuantities").forGetter(p -> new ArrayList<>(p.getUnlockedSecretQuantities())),
                    Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("savedExprJson", Map.of()).forGetter(PlayerChalkboardProgress::getSavedExprJsonStr),
                    Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("savedDrawingJson", Map.of()).forGetter(PlayerChalkboardProgress::getSavedDrawingJsonStr),
                    Codec.STRING.optionalFieldOf("globalDrawingJson", "").forGetter(PlayerChalkboardProgress::getGlobalDrawingJson),
                    Codec.BOOL.optionalFieldOf("receivedScholarNotes", false).forGetter(PlayerChalkboardProgress::hasReceivedScholarNotes),
                    // Флаги действий «Заметок учёного» (глава «Познание мира»); поле
                    // необязательное — старые сохранения без него декодируются как пустой набор.
                    Codec.STRING.listOf().optionalFieldOf("noteFlags", List.of()).forGetter(p -> new ArrayList<>(p.getNoteFlags())),
                    Codec.INT.listOf().optionalFieldOf("favoriteNotes", List.of()).forGetter(PlayerChalkboardProgress::getFavoriteNotes),
                    Codec.BOOL.optionalFieldOf("notesObserved", false).forGetter(p -> p.notesObserved),
                    Codec.INT.listOf().optionalFieldOf("visibleNotes", List.of()).forGetter(p -> new ArrayList<>(p.visibleNotes))
            ).apply(instance, PlayerChalkboardProgress::new)
    );

    private int currentDiscoveryIndex;
    private final Set<Integer> unlockedRecipeTiers;
    private final Set<String> unlockedSecretQuantities;
    private final Map<String, String> savedExprJson;
    private final Map<String, String> savedDrawingJson;
    private String globalDrawingJson;
    private boolean receivedScholarNotes;
    /** Одноразовые флаги действий для «Заметок учёного» (см. ScholarNoteFlags). */
    private final Set<String> noteFlags;
    private final NotesFavorites favoriteNotes;
    private boolean notesObserved;
    private final Set<Integer> visibleNotes;

    public PlayerChalkboardProgress() {
        this(0, List.of(), List.of(), Map.of(), Map.of(), "", false, List.of(), List.of(), false, List.of());
    }

    public PlayerChalkboardProgress(int currentDiscoveryIndex, List<Integer> tiers, List<String> secrets,
                                  Map<String, String> savedExpr, Map<String, String> savedDrawing,
                                  String globalDrawingJson, boolean receivedScholarNotes,
                                  List<String> noteFlags, List<Integer> favoriteNotes, boolean notesObserved, List<Integer> visibleNotes) {
        this.currentDiscoveryIndex = Math.max(0, currentDiscoveryIndex);
        this.unlockedRecipeTiers = new HashSet<>(tiers);
        this.unlockedSecretQuantities = new HashSet<>(secrets);
        this.savedExprJson = new HashMap<>(savedExpr);
        this.savedDrawingJson = new HashMap<>(savedDrawing);
        this.globalDrawingJson = globalDrawingJson != null ? globalDrawingJson : "";
        this.receivedScholarNotes = receivedScholarNotes;
        this.noteFlags = new HashSet<>(noteFlags);
        this.favoriteNotes = new NotesFavorites(favoriteNotes);
        this.notesObserved = notesObserved;
        this.visibleNotes = new HashSet<>(visibleNotes);
    }

    public boolean notesVisibilityChanged(Set<Integer> visible) {
        return !notesObserved || !visibleNotes.equals(visible);
    }

    /** First observation establishes a silent baseline; later locked -> available transitions notify. */
    public List<Integer> observeVisibleNotes(Set<Integer> visible) {
        var added = new ArrayList<Integer>();
        if(notesObserved) for(int id:visible) if(!visibleNotes.contains(id))added.add(id);
        notesObserved=true;visibleNotes.clear();visibleNotes.addAll(visible);
        added.sort(Integer::compareTo);return List.copyOf(added);
    }

    public List<Integer> getFavoriteNotes() { return favoriteNotes.pages(); }

    public boolean setFavoriteNote(int pageId, boolean favorite) {
        return favoriteNotes.set(pageId, favorite);
    }

    /** Выдавались ли игроку «Заметки учёного» (одноразовая выдача при первом входе). */
    public boolean hasReceivedScholarNotes() {
        return receivedScholarNotes;
    }

    public void setReceivedScholarNotes(boolean value) {
        this.receivedScholarNotes = value;
    }

    /** Флаги действий «Заметок учёного» (глава «Познание мира»). */
    public Set<String> getNoteFlags() {
        return noteFlags;
    }

    public boolean hasNoteFlag(String flag) {
        return flag != null && noteFlags.contains(flag);
    }

    /**
     * Устанавливает флаг действия. Возвращает true, если флаг был добавлен
     * именно сейчас (тогда вызывающий должен переслать состояние заметок
     * игроку, чтобы открытая GUI обновилась).
     */
    public boolean unlockNoteFlag(String flag) {
        return flag != null && noteFlags.add(flag);
    }

    /** Сбрасывает флаг действия (debug). true — флаг был именно сейчас удалён. */
    public boolean forgetNoteFlag(String flag) {
        return flag != null && noteFlags.remove(flag);
    }

    public int getCurrentDiscoveryIndex() {
        return currentDiscoveryIndex;
    }

    public void setCurrentDiscoveryIndex(int index) {
        this.currentDiscoveryIndex = Math.max(0, index);
    }

    public void advanceDiscovery() {
        this.currentDiscoveryIndex++;
    }

    public boolean isInfiniteMode() {
        return currentDiscoveryIndex >= 16;
    }

    public Set<Integer> getUnlockedRecipeTiers() {
        return unlockedRecipeTiers;
    }

    public void unlockRecipeTier(int tier) {
        this.unlockedRecipeTiers.add(tier);
    }

    /** Забыть тир-рецептов (debug). true — тир был именно сейчас снят. */
    public boolean forgetRecipeTier(int tier) {
        return this.unlockedRecipeTiers.remove(tier);
    }

    public boolean isRecipeTierUnlocked(int tier) {
        return unlockedRecipeTiers.contains(tier);
    }

    public Set<String> getUnlockedSecretQuantities() {
        return unlockedSecretQuantities;
    }

    public void unlockSecretQuantity(String id) {
        if (id != null) {
            this.unlockedSecretQuantities.add(id);
        }
    }

    public Map<String, String> getSavedExprJsonStr() {
        return savedExprJson;
    }

    public String getSavedExpr(int discoveryIndex) {
        return savedExprJson.get(String.valueOf(discoveryIndex));
    }

    public void setSavedExpr(int discoveryIndex, String json) {
        if (json != null) {
            savedExprJson.put(String.valueOf(discoveryIndex), json);
        }
    }

    public Map<String, String> getSavedDrawingJsonStr() {
        return savedDrawingJson;
    }

    public String getGlobalDrawingJson() {
        if (globalDrawingJson != null && !globalDrawingJson.isEmpty()) {
            return globalDrawingJson;
        }
        String saved = savedDrawingJson.get(String.valueOf(currentDiscoveryIndex));
        return saved != null ? saved : "";
    }

    public void setGlobalDrawingJson(String json) {
        this.globalDrawingJson = json != null ? json : "";
        this.savedDrawingJson.put(String.valueOf(currentDiscoveryIndex), this.globalDrawingJson);
    }

    public int getTrayQuantityTier() {
        if (currentDiscoveryIndex >= 14) return 99;
        if (currentDiscoveryIndex >= 11) return 4;
        if (currentDiscoveryIndex >= 6) return 3;
        if (currentDiscoveryIndex >= 3) return 2;
        if (currentDiscoveryIndex >= 1) return 1;
        return 0;
    }

    public boolean isQuantityUnlocked(Quantity q) {
        if (q == null) return false;
        if (q.tier() <= getTrayQuantityTier()) return true;
        return unlockedSecretQuantities.contains(q.id());
    }
}
