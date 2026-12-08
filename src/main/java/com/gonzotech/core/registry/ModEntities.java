package com.gonzotech.core.registry;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.entity.AltVillagerEntity;
import com.gonzotech.core.block.TunnelPrimedTnt;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Реестр сущностей: альт-житель, OG Creeppa и туннельная ТНТ.
 *
 * <p>Габариты, eye height, tracking range и категория MISC — точь-в-точь как у
 * ванильного вилладжера ({@code EntityType.VILLAGER}): 0.6×1.95, глаза 1.62.</p>
 */
public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, GonzoTechMod.MOD_ID);

    /** Альт-житель: яйцо/команда и привязанные к фабрике жители. */
    public static final DeferredHolder<EntityType<?>, EntityType<AltVillagerEntity>> ALT =
        ENTITIES.register("alt", () -> EntityType.Builder.of(AltVillagerEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.95F)
            .eyeHeight(1.62F)
            .clientTrackingRange(10)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "alt"))));

    /** Persistent TNT entity needed to preserve the tunnel direction through chunk saves. */
    public static final DeferredHolder<EntityType<?>, EntityType<TunnelPrimedTnt>> TUNNEL_TNT =
        ENTITIES.register("tunnel_tnt", () -> EntityType.Builder.<TunnelPrimedTnt>of(
                TunnelPrimedTnt::new, MobCategory.MISC)
            .sized(0.98F, 0.98F)
            .clientTrackingRange(10)
            .updateInterval(10)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "tunnel_tnt"))));

    public static final DeferredHolder<EntityType<?>, EntityType<com.gonzotech.core.entity.OgCreeperEntity>> OG_CREEPER =
        ENTITIES.register("og_creeper", () -> EntityType.Builder.of(com.gonzotech.core.entity.OgCreeperEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.7F).eyeHeight(1.445F).clientTrackingRange(8)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "og_creeper"))));

    public static final DeferredHolder<EntityType<?>, EntityType<com.gonzotech.core.entity.BabyCreeperEntity>> BABY_CREEPER =
        ENTITIES.register("baby_creeper", () -> EntityType.Builder.of(com.gonzotech.core.entity.BabyCreeperEntity::new, MobCategory.CREATURE)
            .sized(0.3F, 0.85F).eyeHeight(0.72F).clientTrackingRange(8)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "baby_creeper"))));

    public static final DeferredHolder<EntityType<?>, EntityType<com.gonzotech.core.entity.AltBottleEntity>> ALT_BOTTLE =
        ENTITIES.register("alt_bottle", () -> EntityType.Builder.<com.gonzotech.core.entity.AltBottleEntity>of(
            com.gonzotech.core.entity.AltBottleEntity::new, MobCategory.MISC).sized(.25F,.25F)
            .clientTrackingRange(4).updateInterval(10).build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID,"alt_bottle"))));

    public static final DeferredHolder<EntityType<?>, EntityType<com.gonzotech.core.entity.ThelyphonusEntity>> THELYPHONUS =
        ENTITIES.register("thelyphonus", () -> EntityType.Builder.of(com.gonzotech.core.entity.ThelyphonusEntity::new, MobCategory.MONSTER)
            .sized(1.05F, .675F).eyeHeight(.4875F).clientTrackingRange(8)
            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(GonzoTechMod.MOD_ID, "thelyphonus"))));

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
    }

    private ModEntities() {
    }
}
