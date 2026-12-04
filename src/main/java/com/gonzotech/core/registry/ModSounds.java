package com.gonzotech.core.registry;

import com.gonzotech.GonzoTechMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registered custom sounds; each holder has a matching event in assets/gonzotech/sounds.json. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, GonzoTechMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SKETCH_VIDEO = sound("videoplaybak");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_IMPACT = sound("sword_impact");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_READY = sound("sword_ready");

    /** Тревога реактора при 9608 °C (ogg кладётся автором в sounds/1alarm.ogg). */
    public static final DeferredHolder<SoundEvent, SoundEvent> REACTOR_ALARM = sound("1alarm");

    /** Сейсмический импульс источника колебаний (ogg кладётся автором). */
    public static final DeferredHolder<SoundEvent, SoundEvent> GEO_IMPACT = sound("geo_impact");

    public static final DeferredHolder<SoundEvent, SoundEvent> GT_OST_40000FT = sound("gt_ost_40000ft");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_OST_BITTER = sound("gt_ost_bitter");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_OST_CRADLE = sound("gt_ost_cradle");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_OST_ETHEREAL = sound("gt_ost_ethereal");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_OST_RAIDIN_BONES = sound("gt_ost_raidin_bones");

    public static final DeferredHolder<SoundEvent, SoundEvent> GT_SPACE_AMBIENT_LOOP = sound("gt_space_ambient_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_SPACE_AMBIENT_ADDITIONS = sound("gt_space_ambient_additions");
    public static final DeferredHolder<SoundEvent, SoundEvent> GT_SPACE_AMBIENT_MOOD = sound("gt_space_ambient_mood");

    public static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, name)));
    }
    public static void register(IEventBus bus) { com.gonzotech.core.entity.AltSounds.bootstrap(); SOUNDS.register(bus); }
    private ModSounds() {}
}
