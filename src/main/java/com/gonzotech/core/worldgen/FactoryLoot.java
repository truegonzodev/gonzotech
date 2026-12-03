package com.gonzotech.core.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.storage.loot.LootTable;

/** Only attaches a deferred table; never fills or marks a live chunk dirty on a worldgen worker. */
public final class FactoryLoot {
    public static final ResourceKey<LootTable> CHEST = key("chests/abandoned_factory");
    public static final ResourceKey<LootTable> LEAD = key("chests/abandoned_factory_lead");
    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("gonzotech", path));
    }
    static void assign(WorldGenLevel level, BlockPos pos, ResourceKey<LootTable> table, long seed) {
        if (level.getBlockEntity(pos) instanceof RandomizableContainer container) container.setLootTable(table, seed);
    }
    private FactoryLoot() {}
}
