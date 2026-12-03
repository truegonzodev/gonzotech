package com.gonzotech.core.entity;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.block.CompostSoilBlock;
import com.gonzotech.core.block.CompostSoilBlock.Kind;
import com.gonzotech.core.registry.ModEntities;
import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.EventHooks;
import java.util.*;

/** Loaded-only sparse index. Fixed sectors aggregate tiles; no per-block ticking or world scans. */
@EventBusSubscriber(modid=GonzoTechMod.MOD_ID)
public final class CompostSoilSpawning {
    private CompostSoilSpawning(){}
    private static final Map<ServerLevel,Index> WORLDS=new IdentityHashMap<>();
    private static final Map<ServerLevel,EnumMap<Kind,Integer>> CHANCE_PERCENT=new IdentityHashMap<>();
    private static final List<EntityType<?>> ANIMALS=List.of(EntityType.SHEEP,EntityType.COW,EntityType.PIG,EntityType.CHICKEN,EntityType.RABBIT);
    private static final List<EntityType<?>> HOSTILES=List.of(EntityType.ZOMBIE,EntityType.SKELETON,EntityType.CREEPER,EntityType.SPIDER,EntityType.WITCH);
    private static List<EntityType<?>> allTypes;
    private static final ThreadLocal<Boolean> FINALIZING=ThreadLocal.withInitial(()->false);
    @SubscribeEvent public static void noAuxiliarySpawn(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        // One soil trial is one mob. Vanilla finalizers may otherwise create an unbudgeted chicken jockey.
        if(FINALIZING.get() && event.getEntity() instanceof Mob)event.setCanceled(true);
    }
    private static final class Sector {
        final EnumMap<Kind,LongOpenHashSet> tiles=new EnumMap<>(Kind.class);
        final EnumMap<Kind,BlockPos> pending=new EnumMap<>(Kind.class);
        final long key;
        long checked;
        Sector(long key,long tick){this.key=key;checked=tick;for(var k:Kind.values())tiles.put(k,new LongOpenHashSet());}
        boolean empty(){return tiles.values().stream().allMatch(Set::isEmpty);}
    }
    enum Outcome { SPAWNED, INACTIVE_CHUNK, STALE_TILE, UNTRACKED, OCCUPIED, CAP, PLACEMENT, PEACEFUL }
    private static final class Stats {
        long rolls, won, retries;
        double expectedWins;
        final long[] outcomes=new long[Outcome.values().length];
    }
    private static final class Index {
        final Long2ObjectOpenHashMap<Sector> sectors=new Long2ObjectOpenHashMap<>();
        final Long2ObjectOpenHashMap<LongOpenHashSet> chunks=new Long2ObjectOpenHashMap<>();
        List<Sector> rotation=List.of(); boolean dirty=true;int cursor;
        final EnumMap<Kind,Stats> stats=new EnumMap<>(Kind.class);
        Index(){for(var kind:Kind.values())stats.put(kind,new Stats());}
        long countedTick=Long.MIN_VALUE;
        final EnumMap<MobCategory,Integer> counts=new EnumMap<>(MobCategory.class);
        final EnumMap<MobCategory,Integer> soilCounts=new EnumMap<>(MobCategory.class);
    }
    private static long sector(BlockPos p){return BlockPos.asLong(p.getX()>>6,p.getY()>>5,p.getZ()>>6);}
    public static void add(ServerLevel level,BlockPos pos,Kind kind){
        var index=WORLDS.computeIfAbsent(level,l->new Index());long key=sector(pos);
        var s=index.sectors.get(key);
        if(s==null){s=new Sector(key,level.getGameTime());index.sectors.put(key,s);index.dirty=true;}
        for(var set:s.tiles.values())set.remove(pos.asLong());
        s.tiles.get(kind).add(pos.asLong());
        index.chunks.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(pos),k->new LongOpenHashSet()).add(pos.asLong());
    }
    public static void remove(ServerLevel level,BlockPos pos){
        var index=WORLDS.get(level);if(index==null)return;
        var s=index.sectors.get(sector(pos));
        if(s!=null){s.pending.values().removeIf(pos::equals);for(var set:s.tiles.values())set.remove(pos.asLong());if(s.empty()){index.sectors.remove(sector(pos));index.dirty=true;}}
        long chunk=net.minecraft.world.level.ChunkPos.asLong(pos);var set=index.chunks.get(chunk);
        if(set!=null){set.remove(pos.asLong());if(set.isEmpty())index.chunks.remove(chunk);}
        if(index.sectors.isEmpty())WORLDS.remove(level);
    }
    @SubscribeEvent public static void loaded(ChunkEvent.Load event){
        if(!(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk))return;
        var sections=chunk.getSections();
        for(int i=0;i<sections.length;i++){
            var section=sections[i];if(!section.maybeHas(s->s.getBlock() instanceof CompostSoilBlock))continue;
            int yBase=chunk.getSectionYFromSectionIndex(i)<<4;
            for(int y=0;y<16;y++)for(int z=0;z<16;z++)for(int x=0;x<16;x++)
                if(section.getBlockState(x,y,z).getBlock() instanceof CompostSoilBlock soil)
                    add(level,new BlockPos(chunk.getPos().getMinBlockX()+x,yBase+y,chunk.getPos().getMinBlockZ()+z),soil.kind());
        }
    }
    @SubscribeEvent public static void unloaded(ChunkEvent.Unload event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var index=WORLDS.get(level);if(index==null)return;
        var tiles=index.chunks.get(event.getChunk().getPos().toLong());if(tiles==null)return;
        for(long pos:tiles.toLongArray())remove(level,BlockPos.of(pos));
    }
    @SubscribeEvent public static void unloaded(LevelEvent.Unload event){WORLDS.remove(event.getLevel());CHANCE_PERCENT.remove(event.getLevel());}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){WORLDS.clear();CHANCE_PERCENT.clear();allTypes=null;}
    @SubscribeEvent public static void tick(LevelTickEvent.Pre event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        if(!level.tickRateManager().runsNormally())return;
        var index=WORLDS.get(level);if(index==null)return;
        if(index.dirty){index.rotation=new ArrayList<>(index.sectors.values());index.cursor=0;index.dirty=false;}
        int n=index.rotation.size();if(n==0)return;
        // Run before vanilla spawning: removals can free budget for a waiting soil before slimes refill it.
        // At most 32 sectors/tick; at most one pending trial per kind/sector, never a growing queue.
        for(int budget=0;budget<Math.min(32,n);budget++){
            var s=index.rotation.get(index.cursor++%n);if(index.cursor==n)index.cursor=0;
            long elapsed=level.getGameTime()-s.checked;
            boolean rollDue=elapsed>=20;
            if(rollDue){s.checked=level.getGameTime();elapsed=Math.min(elapsed,1200);}
            if(!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)){s.pending.clear();continue;}
            for(var kind:Kind.values()){
                var set=s.tiles.get(kind);if(set.isEmpty()){s.pending.remove(kind);continue;}
                if(kind==Kind.CUTE && !level.isDay()){s.pending.remove(kind);continue;}
                var waiting=s.pending.get(kind);
                if(waiting!=null){
                    var stats=index.stats.get(kind);stats.retries++;
                    var outcome=attempt(level,index,waiting,kind);
                    stats.outcomes[outcome.ordinal()]++;
                    if(outcome!=Outcome.CAP)s.pending.remove(kind);
                    continue;
                }
                if(!rollDue)continue;
                int neighbors=0;BlockPos origin=BlockPos.of(s.key);
                // Nine constant lookups: a 25x25 field crossing sector borders still shares one rate.
                for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
                    var nearby=index.sectors.get(BlockPos.asLong(origin.getX()+dx,origin.getY(),origin.getZ()+dz));
                    if(nearby!=null)neighbors+=nearby.tiles.get(kind).size();
                }
                double chance=CompostSoilRates.probability(kind,set.size(),neighbors,elapsed,level.isDay(),chancePercent(level,kind));
                index.stats.get(kind).rolls++;index.stats.get(kind).expectedWins+=chance;
                if(level.random.nextDouble()>=chance)continue;
                long[] positions=set.toLongArray();BlockPos pos=BlockPos.of(positions[level.random.nextInt(positions.length)]);
                var stats=index.stats.get(kind);stats.won++;
                var outcome=attempt(level,index,pos,kind);
                stats.outcomes[outcome.ordinal()]++;
                if(outcome==Outcome.CAP)s.pending.put(kind,pos);
            }
        }
    }
    public static boolean excluded(EntityType<?> type){
        return type==EntityType.WITHER || type==EntityType.ENDER_DRAGON || type==EntityType.GHAST
                || type==EntityType.RAVAGER || type==ModEntities.OG_CREEPER.get()
                || type==EntityType.IRON_GOLEM || type==EntityType.GIANT || type==ModEntities.ALT.get();
    }
    private static EntityType<?> choose(ServerLevel level,Kind kind){
        var list=kind==Kind.CUTE?ANIMALS:HOSTILES;
        if(kind==Kind.ABSOLUTE){
            if(allTypes==null)allTypes=BuiltInRegistries.ENTITY_TYPE.stream().filter(t->t.canSummon()&&!excluded(t)).toList();
            list=allTypes;
        }
        return list.get(level.random.nextInt(list.size()));
    }
    public static boolean occupied(ServerLevel level,BlockPos pos){
        return !level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(24),m->m.isAlive()
                && m.distanceToSqr(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5)<24*24).isEmpty();
    }
    static boolean countsTowardsCap(Mob mob){
        return mob.isAlive() && (mob.getPersistentData().getBoolean("GtCompostSpawn")
            || mob.getClassification(true)!=MobCategory.MISC && !mob.isPersistenceRequired() && !mob.requiresCustomPersistence());
    }
    private static MobCategory capCategory(EntityType<?> type){return type.getCategory()==MobCategory.MISC?MobCategory.CREATURE:type.getCategory();}
    private static void countMobs(ServerLevel level,Index index){
        // Only on an actual rare successful trial: one loaded-entity census at most per tick.
        // Vanilla persistence exemptions remain, except for soil-created mobs: NPC rolls must consume a budget too.
        if(index.countedTick!=level.getGameTime()){
            index.counts.clear();index.soilCounts.clear();
            for(var entity:level.getAllEntities())if(entity instanceof Mob mob && countsTowardsCap(mob)){
                var actual=mob.getClassification(true);
                var category=actual==MobCategory.MISC?MobCategory.CREATURE:actual;
                index.counts.merge(category,1,Integer::sum);
                if(mob.getPersistentData().getBoolean("GtCompostSpawn"))index.soilCounts.merge(category,1,Integer::sum);
            }
            index.countedTick=level.getGameTime();
        }
    }
    private static boolean capAvailable(ServerLevel level,Index index,EntityType<?> type){
        var state=level.getChunkSource().getLastSpawnState();if(state==null)return false;
        countMobs(level,index);
        return hasRoomWithReserve(index.counts,index.soilCounts,state.getSpawnableChunkCount(),capCategory(type));
    }
    private static Outcome attempt(ServerLevel level,Index index,BlockPos soil,Kind kind){
        if(!level.hasChunkAt(soil) || !level.isPositionEntityTicking(soil) || !level.getWorldBorder().isWithinBounds(soil))return Outcome.INACTIVE_CHUNK;
        if(!(level.getBlockState(soil).getBlock() instanceof CompostSoilBlock block) || block.kind()!=kind)return Outcome.STALE_TILE;
        // Player-tracked chunks only. No 24-block vanilla minimum: these are deliberately local artificial trials.
        if(level.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(soil),false).stream().noneMatch(p->p.isAlive()&&!p.isSpectator()))return Outcome.UNTRACKED;
        if(occupied(level,soil) && level.random.nextDouble()>=.02)return Outcome.OCCUPIED;
        boolean hadBudget=false;
        if((kind==Kind.VICIOUS || kind==Kind.ACTIVE) && level.getDifficulty()==Difficulty.PEACEFUL)return Outcome.PEACEFUL;
        for(int retry=0;retry<12;retry++){
            var type=choose(level,kind);
            if(excluded(type) || type.getCategory()==MobCategory.MONSTER && level.getDifficulty()==Difficulty.PEACEFUL)continue;
            if(!capAvailable(level,index,type))continue;
            hadBudget=true;
            if (!spawnOnTile(level,soil,type)) continue;
            index.counts.merge(capCategory(type),1,Integer::sum);
            index.soilCounts.merge(capCategory(type),1,Integer::sum);
            return Outcome.SPAWNED;
        }
        return hadBudget?Outcome.PLACEMENT:Outcome.CAP;
    }
    /** Placement stage; caller has already checked trial, occupancy and category budget. */
    static boolean spawnOnTile(ServerLevel level,BlockPos soil,EntityType<?> type){
            if(excluded(type) || !level.hasChunkAt(soil) || !(level.getBlockState(soil).getBlock() instanceof CompostSoilBlock)
                || !level.getWorldBorder().isWithinBounds(soil) || type.getCategory()==MobCategory.MONSTER && level.getDifficulty()==Difficulty.PEACEFUL)return false;
            var entity=type.create(level,EntitySpawnReason.TRIGGERED);if(!(entity instanceof Mob mob))return false;
            mob.moveTo(soil.getX()+.5,soil.getY()+1,soil.getZ()+.5,level.random.nextFloat()*360,0);
            var box=mob.getBoundingBox();
            if(!level.hasChunksAt(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))
                    || !level.noCollision(mob) || !level.getEntities(mob,box).isEmpty())return false;
            FINALIZING.set(true);
            try {
                // Disable zombie jockeys without touching naturally spawned zombies.
                var group = mob instanceof net.minecraft.world.entity.monster.Zombie
                    ? new net.minecraft.world.entity.monster.Zombie.ZombieGroupData(level.random.nextFloat()<.05F,false) : null;
                EventHooks.finalizeMobSpawn(mob,level,level.getCurrentDifficultyAt(soil.above()),EntitySpawnReason.TRIGGERED,group);
            } finally { FINALIZING.remove(); }
            mob.stopRiding(); mob.ejectPassengers();
            mob.getPersistentData().putBoolean("GtCompostSpawn",true);
            // Finalize may change dimensions; check again and obey NeoForge cancellation in addFreshEntity.
            box=mob.getBoundingBox();
            if(mob.isSpawnCancelled() || !level.hasChunksAt(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))
                || !level.noCollision(mob) || !level.getEntities(mob,box).isEmpty() || !level.addFreshEntity(mob))return false;
            return true;
    }
    @SubscribeEvent public static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent event){
        var root=net.minecraft.commands.Commands.literal("soil").requires(s->s.hasPermission(2))
            .executes(ctx->report(ctx.getSource(),BlockPos.containing(ctx.getSource().getPosition()).below()))
            .then(net.minecraft.commands.Commands.argument("pos",net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .executes(ctx->report(ctx.getSource(),net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos(ctx,"pos"))));
        var value=net.minecraft.commands.Commands.argument("value",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1,100000))
            .executes(ctx->tune(ctx.getSource(),null,com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,"value")));
        var reset=net.minecraft.commands.Commands.literal("resetchance").executes(ctx->tune(ctx.getSource(),null,0));
        for(var kind:Kind.values()){
            String name=kind.name().toLowerCase(Locale.ROOT);
            value.then(net.minecraft.commands.Commands.literal(name).executes(ctx->tune(ctx.getSource(),kind,
                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,"value"))));
            reset.then(net.minecraft.commands.Commands.literal(name).executes(ctx->tune(ctx.getSource(),kind,0)));
        }
        root.then(net.minecraft.commands.Commands.literal("setchance").then(value)).then(reset);
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("gonzotech")
            .then(net.minecraft.commands.Commands.literal("debug").then(root)));
    }
    static int chancePercent(ServerLevel level,Kind kind){
        var settings=CHANCE_PERCENT.get(level);int fallback=CompostSoilRates.defaultChancePercent(kind);
        return settings==null?fallback:settings.getOrDefault(kind,fallback);
    }
    private static int tune(net.minecraft.commands.CommandSourceStack source,Kind selected,int value){
        var level=source.getLevel();var settings=CHANCE_PERCENT.computeIfAbsent(level,l->new EnumMap<>(Kind.class));
        var index=WORLDS.get(level);
        for(var kind:Kind.values())if(selected==null || selected==kind){
            // Zero is internal reset only; the public setchance argument remains 1..100000.
            if(value==0 || value==CompostSoilRates.defaultChancePercent(kind))settings.remove(kind);else settings.put(kind,value);
            if(index!=null){
                index.stats.put(kind,new Stats());
                for(var sector:index.sectors.values())sector.pending.remove(kind);
            }
        }
        if(settings.isEmpty())CHANCE_PERCENT.remove(level);
        StringBuilder values=new StringBuilder();
        for(var kind:Kind.values())if(selected==null || selected==kind)values.append(' ').append(kind).append('=').append(chancePercent(level,kind));
        String message="SOIL "+level.dimension().location()+" "+(value==0?"resetchance (defaults)":"setchance="+value)+values
            +"; шкала относительно исходной частоты 0.3.350. Переопределения до перезапуска; счётчики и ожидания выбранных почв сброшены.";
        source.sendSuccess(()->net.minecraft.network.chat.Component.literal(message),false);
        com.mojang.logging.LogUtils.getLogger().info("[GT-SOIL] {}",message);
        return 1;
    }
    private static int report(net.minecraft.commands.CommandSourceStack source,BlockPos pos){
        for(String line:diagnostics(source.getLevel(),pos)){
            source.sendSuccess(()->net.minecraft.network.chat.Component.literal(line),false);
            com.mojang.logging.LogUtils.getLogger().info("[GT-SOIL] {}",line);
        }
        return 1;
    }
    static List<String> diagnostics(ServerLevel level,BlockPos pos){
        List<String> lines=new ArrayList<>();var index=WORLDS.get(level);
        lines.add("SOIL "+level.dimension().location()+" "+pos.toShortString()+"; gameTime="+level.getGameTime()
            +"; indexed="+indexedTiles(level)+"; sectors="+(index==null?0:index.sectors.size())
            +"; doMobSpawning="+level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)+"; day="+level.isDay()+"; difficulty="+level.getDifficulty());
        boolean loaded=level.hasChunkAt(pos);
        boolean tracked=loaded && level.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(pos),false)
            .stream().anyMatch(p->p.isAlive()&&!p.isSpectator());
        lines.add("tile="+(loaded?BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()):"unloaded")
            +"; ticking="+(loaded && level.isPositionEntityTicking(pos))+"; tracked="+tracked
            +"; occupied24="+(loaded && occupied(level,pos)));
        var census=new Index();countMobs(level,census);var state=level.getChunkSource().getLastSpawnState();
        int chunks=state==null?0:state.getSpawnableChunkCount();
        StringBuilder caps=new StringBuilder("spawnableChunks="+chunks+"; caps:");
        for(var cat:MobCategory.values())if(cat!=MobCategory.MISC)
            caps.append(' ').append(cat.getName()).append('=').append(census.counts.getOrDefault(cat,0)).append('/')
                .append((long)cat.getMaxInstancesPerChunk()*chunks/289);
        caps.append("; soilOverflow=").append(reserveUsed(census.counts,census.soilCounts,chunks)).append("/14");
        lines.add(caps.toString());
        StringBuilder tuning=new StringBuilder("chancePercent (100=reference 0.3.350):");
        for(var kind:Kind.values())tuning.append(' ').append(kind).append('=').append(chancePercent(level,kind));
        lines.add(tuning.toString());
        if(index!=null)for(var kind:Kind.values()){
            var st=index.stats.get(kind);long pending=index.sectors.values().stream().filter(sec->sec.pending.containsKey(kind)).count();
            StringBuilder row=new StringBuilder(kind+" rolls="+st.rolls+" expectedWins="+String.format(Locale.ROOT,"%.3f",st.expectedWins)
                +" won="+st.won+" retries="+st.retries+" pending="+pending);
            for(var outcome:Outcome.values())row.append(' ').append(outcome).append('=').append(st.outcomes[outcome.ordinal()]);
            lines.add(row.toString());
        }
        return lines;
    }
    static int indexedTiles(ServerLevel level){
        var index=WORLDS.get(level);if(index==null)return 0;
        return index.chunks.values().stream().mapToInt(Set::size).sum();
    }
    // One shared reserve per dimension, not fourteen for every category or every field.
    // Pre-existing vanilla overflow does not consume a soil slot; soil mobs outside base capacity do.
    static int reserveUsed(Map<MobCategory,Integer> counts,Map<MobCategory,Integer> soils,int chunks){
        int used=0;
        for(var category:MobCategory.values())if(category!=MobCategory.MISC){
            long cap=(long)category.getMaxInstancesPerChunk()*chunks/289;
            used+=(int)Math.min(soils.getOrDefault(category,0),Math.max(0L,counts.getOrDefault(category,0)-cap));
        }
        return used;
    }
    static boolean hasRoomWithReserve(Map<MobCategory,Integer> counts,Map<MobCategory,Integer> soils,int chunks,MobCategory category){
        return chunks>0 && (hasRoom(counts.getOrDefault(category,0),chunks,category) || reserveUsed(counts,soils,chunks)<14);
    }
    static boolean hasRoom(int count,int spawnableChunks,MobCategory category){
        return count < (long)category.getMaxInstancesPerChunk()*spawnableChunks/289;
    }
}
