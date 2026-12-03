package com.gonzotech.core.registry;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.worldgen.AbandonedFactoryStructure;
import com.gonzotech.core.worldgen.AbandonedFactoryPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModStructures {
    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, GonzoTechMod.MOD_ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, GonzoTechMod.MOD_ID);
    public static final DeferredHolder<StructureType<?>, StructureType<AbandonedFactoryStructure>> ABANDONED_FACTORY =
        TYPES.register("abandoned_factory", () -> () -> AbandonedFactoryStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> FACTORY_PIECE =
        PIECES.register("abandoned_factory", () -> (context, tag) -> new AbandonedFactoryPiece(tag));

    public static void register(IEventBus bus) { TYPES.register(bus); PIECES.register(bus); }
    private ModStructures() {}
}
