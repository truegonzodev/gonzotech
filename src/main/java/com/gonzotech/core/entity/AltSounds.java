package com.gonzotech.core.entity;

import java.util.LinkedHashMap;
import java.util.Map;
import com.gonzotech.core.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Author sound IDs; silent placeholders until recordings are supplied. */
public final class AltSounds {
    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> EVENTS = new LinkedHashMap<>();
    static {
        for (String name : new String[]{"yes","no","confused","ambient1","ambient2","ambient3","ambient4",
            "attack1","attack2","attack3","hurt1","hurt2","hurt3","happy","angry","drunk",
            "drunkandangry","drunkandhappy","drunkyes","drunkno","alcoholiccoma","trading1","trading2","death1","death2","talkingtoplayer1",
            "talkingtoplayer2","talkingtoplayer3","talkingtoalt1","talkingtoalt2","talkingtoalt3"})
            EVENTS.put(name, ModSounds.sound("alt." + name));
    }
    public static void bootstrap() {}
    public static SoundEvent get(String name) { return EVENTS.get(name).get(); }
    private AltSounds() {}
}
