package com.gonzotech.core.entity;
import com.gonzotech.core.registry.*;
import com.gonzotech.core.block.CompostSoilBlock.Kind;
import com.gonzotech.core.network.ServerSecurityGameTests;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class CompostPetGameTests {
    private static ServerPlayer player(GameTestHelper h){
        var p=ServerSecurityGameTests.player(h);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),p,
            net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false)){
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet){}
        };
        p.getAbilities().instabuild=false; p.setClientLoaded(true); return p;
    }
    private static UseOnContext context(ServerPlayer p,BlockPos pos){return new UseOnContext(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));}
    @GameTest(template="radiation_empty")
    public static void soilRatesAndCaps(GameTestHelper h){
        h.assertTrue(Math.abs(CompostSoilRates.perDay(Kind.CUTE,1)-.4)<1e-9,"one cute tile: 2.5 days");
        h.assertTrue(Math.abs(CompostSoilRates.perDay(Kind.VICIOUS,625)-2)<.01,"625 vicious: about two/day");
        h.assertTrue(CompostSoilRates.perDay(Kind.ACTIVE,625)==25,"625 active: twenty-five/day before inhibition");
        h.assertTrue(Math.abs(CompostSoilRates.perDay(Kind.ABSOLUTE,1)-1.0/7)<1e-9,"one absolute tile: seven days");
        h.assertTrue(CompostSoilRates.probability(Kind.CUTE,625,20,false)==0,"cute disabled at night");
        h.assertTrue(!CompostSoilSpawning.hasRoom(70,289,MobCategory.MONSTER),"at cap blocked");
        h.assertTrue(CompostSoilSpawning.hasRoom(69,289,MobCategory.MONSTER),"last slot allowed");
        h.assertTrue(!CompostSoilSpawning.hasRoom(0,0,MobCategory.CREATURE),"zero spawning chunks blocked");
        var capMob=EntityType.ZOMBIE.create(h.getLevel(),EntitySpawnReason.COMMAND);
        h.assertTrue(CompostSoilSpawning.countsTowardsCap(capMob),"ordinary zombie counts");
        capMob.setPersistenceRequired();
        h.assertTrue(!CompostSoilSpawning.countsTowardsCap(capMob),"ordinary named mob exempt like vanilla");
        capMob.getPersistentData().putBoolean("GtCompostSpawn",true);
        h.assertTrue(CompostSoilSpawning.countsTowardsCap(capMob),"soil-created persistent mob still counts");
        var npc=ModEntities.OG_CREEPER.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        h.assertTrue(!CompostSoilSpawning.countsTowardsCap(npc),"unrelated persistent NPC does not block soil cap");
        var villager=EntityType.VILLAGER.create(h.getLevel(),EntitySpawnReason.COMMAND);
        h.assertTrue(!CompostSoilSpawning.countsTowardsCap(villager),"ordinary MISC villager exempt");
        villager.getPersistentData().putBoolean("GtCompostSpawn",true);
        h.assertTrue(CompostSoilSpawning.countsTowardsCap(villager),"soil MISC villager consumes creature cap");
        double split=CompostSoilRates.sharedRate(Kind.CUTE,100,625)+CompostSoilRates.sharedRate(Kind.CUTE,200,625)+CompostSoilRates.sharedRate(Kind.CUTE,325,625);
        h.assertTrue(Math.abs(split-CompostSoilRates.perDay(Kind.CUTE,625))<1e-9,"split field shares one total rate");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void soilChanceCommand(GameTestHelper h) throws Exception {
        var level=h.getLevel();var dispatcher=level.getServer().getCommands().getDispatcher();
        var source=level.getServer().createCommandSourceStack().withLevel(level).withPermission(2);
        String command="gonzotech debug soil ";
        try{
            dispatcher.execute(command+"setchance 249",source);
            for(var kind:Kind.values())h.assertTrue(CompostSoilSpawning.chancePercent(level,kind)==249,"all kinds updated by real command");
            dispatcher.execute(command+"setchance 100000 absolute",source);
            h.assertTrue(CompostSoilSpawning.chancePercent(level,Kind.ABSOLUTE)==100000
                && CompostSoilSpawning.chancePercent(level,Kind.CUTE)==249,"kind-specific override leaves others alone");
            for(String invalid:List.of("setchance 0","setchance 100001","setchance -1","setchance 1.5","setchance 200 unknown")){
                boolean rejected=false;
                try{dispatcher.execute(command+invalid,source);}catch(com.mojang.brigadier.exceptions.CommandSyntaxException expected){rejected=true;}
                h.assertTrue(rejected,"invalid input rejected: "+invalid);
            }
            boolean denied=false;
            try{dispatcher.execute(command+"setchance 1",source.withPermission(0));}
            catch(com.mojang.brigadier.exceptions.CommandSyntaxException expected){denied=true;}
            h.assertTrue(denied && CompostSoilSpawning.chancePercent(level,Kind.CUTE)==249,"non-operator cannot change tuning");
            dispatcher.execute(command+"resetchance absolute",source);
            h.assertTrue(CompostSoilSpawning.chancePercent(level,Kind.ABSOLUTE)==44000
                && CompostSoilSpawning.chancePercent(level,Kind.CUTE)==249,"targeted reset");
            double base=CompostSoilRates.probability(Kind.ACTIVE,625,625,20,true,100);
            double tuned=CompostSoilRates.probability(Kind.ACTIVE,625,625,20,true,249);
            h.assertTrue(Math.abs(tuned-(-Math.expm1(Math.log1p(-base)*2.49)))<1e-12,"249 scales intensity exactly 2.49 times");
            h.assertTrue(CompostSoilRates.probability(Kind.ACTIVE,625,625,20,true,1)<base,"1 is one percent of baseline intensity");
            double max=CompostSoilRates.probability(Kind.ACTIVE,1000000,1000000,1200,true,100000);
            h.assertTrue(Double.isFinite(max) && max<=1 && max>=0,"high value remains a valid probability");
            h.assertTrue(CompostSoilRates.probability(Kind.CUTE,625,625,1200,false,100000)==0,"debug intensity does not bypass night rule");
        }finally{dispatcher.execute(command+"resetchance",source);}
        int[] defaults={8200,14000,31000,44000};
        for(var kind:Kind.values()){
            int expected=defaults[kind.ordinal()];
            h.assertTrue(CompostSoilSpawning.chancePercent(level,kind)==expected,"author-selected default restored");
            h.assertTrue(CompostSoilRates.probability(kind,625,625,20,true)
                ==CompostSoilRates.probability(kind,625,625,20,true,expected),"default intensity applied once, same as selected debug value");
        }
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void soilSharedReserve(GameTestHelper h){
        var counts=new EnumMap<MobCategory,Integer>(MobCategory.class);
        var soils=new EnumMap<MobCategory,Integer>(MobCategory.class);
        counts.put(MobCategory.MONSTER,70);counts.put(MobCategory.CREATURE,40);
        h.assertTrue(CompostSoilSpawning.hasRoomWithReserve(counts,soils,289,MobCategory.MONSTER),"vanilla full: reserve available");
        counts.put(MobCategory.MONSTER,77);soils.put(MobCategory.MONSTER,7);
        counts.put(MobCategory.CREATURE,47);soils.put(MobCategory.CREATURE,7);
        h.assertTrue(CompostSoilSpawning.reserveUsed(counts,soils,289)==14,"fourteen shared across categories; old vanilla overflow excluded");
        h.assertTrue(!CompostSoilSpawning.hasRoomWithReserve(counts,soils,289,MobCategory.MONSTER)
            && !CompostSoilSpawning.hasRoomWithReserve(counts,soils,289,MobCategory.CREATURE),"neither category bypasses full reserve");
        soils.put(MobCategory.CREATURE,6);counts.put(MobCategory.CREATURE,46);
        h.assertTrue(CompostSoilSpawning.hasRoomWithReserve(counts,soils,289,MobCategory.MONSTER),"death frees a shared place");
        counts.put(MobCategory.MONSTER,7);
        h.assertTrue(CompostSoilSpawning.reserveUsed(counts,soils,289)==6,"base budget reclaimed after natural mobs disappear");
        h.assertTrue(!CompostSoilSpawning.hasRoomWithReserve(counts,soils,0,MobCategory.MONSTER),"no spawning chunks: no bonus bypass");
        h.succeed();
    }
    /** Complete event -> indexed sector -> probability -> gates -> real entity, not spawnOnTile shortcut. */
    @GameTest(template="radiation_empty",batch="soil_scheduler",timeoutTicks=200)
    public static void soilSchedulerAndPendingBudget(GameTestHelper h){
        var level=h.getLevel();var p=player(h);
        var pos=h.absolutePos(new BlockPos(1,230,1));var chunk=new net.minecraft.world.level.ChunkPos(pos);
        var forced=new ArrayList<net.minecraft.world.level.ChunkPos>();
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
            var c=new net.minecraft.world.level.ChunkPos(chunk.x+x,chunk.z+z);
            if(level.setChunkForced(c.x,c.z,true))forced.add(c);
            level.getChunk(c.x,c.z);
        }
        p.moveTo(pos.getX()+2.5,pos.getY()+1,pos.getZ()+.5,0,0);level.addNewPlayer(p);
        h.runAfterDelay(40,()->{
            var data=(net.minecraft.world.level.storage.ServerLevelData)level.getLevelData();
            long originalTime=level.getGameTime(),originalDay=level.getDayTime();
            var spawning=level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING);
            boolean originalSpawning=spawning.get();
            var created=new ArrayList<Mob>();
            try{
                spawning.set(true,level.getServer());
                p.setChunkTrackingView(net.minecraft.server.level.ChunkTrackingView.of(chunk,10));
                p.connection.chunkSender.dropChunk(p,chunk);
                level.setDayTime(1000);level.updateSkyBrightness();
                h.assertTrue(level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING),"test requires enabled spawning");
                h.assertTrue(level.isPositionEntityTicking(pos),"actual entity-ticking chunk");
                h.assertTrue(level.getChunkSource().chunkMap.getPlayers(chunk,false).contains(p),"actual tracked player, two blocks from soil");
                h.assertTrue(level.getChunkSource().getLastSpawnState()!=null,"vanilla spawn state initialized");
                long seed=0;
                while(net.minecraft.util.RandomSource.create(seed).nextDouble()>=0.00001)seed++;
                Block[] soils={ModBlocks.CUTE_SOIL.get(),ModBlocks.VICIOUS_SOIL.get(),ModBlocks.ACTIVE_SOIL.get(),ModBlocks.ABSOLUTE_TERRITORY.get()};
                for(var soil:soils){
                    level.setBlock(pos,soil.defaultBlockState(),3);
                    level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);level.setBlock(pos.above(2),Blocks.AIR.defaultBlockState(),3);
                    data.setGameTime(level.getGameTime()+20);level.random.setSeed(seed);
                    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(()->true,level));
                    var mobs=level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(3));created.addAll(mobs);
                    h.assertTrue(mobs.size()==1 && mobs.getFirst().getPersistentData().getBoolean("GtCompostSpawn"),"whole scheduler spawned on "+soil+": "+CompostSoilSpawning.diagnostics(level,pos));
                    mobs.forEach(Entity::discard);level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
                }
                level.setBlock(pos,ModBlocks.ACTIVE_SOIL.get().defaultBlockState(),3);
                int cap=70*level.getChunkSource().getLastSpawnState().getSpawnableChunkCount()/289;
                for(int i=0;i<cap+14;i++){
                    var mob=EntityType.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
                    mob.moveTo(pos.getX()+.5,pos.getY()+40,pos.getZ()+.5,0,0);mob.setNoAi(true);
                    if(i>=cap)mob.getPersistentData().putBoolean("GtCompostSpawn",true);
                    level.addFreshEntity(mob);created.add(mob);
                }
                data.setGameTime(level.getGameTime()+20);level.random.setSeed(seed);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(()->true,level));
                h.assertTrue(level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(3)).isEmpty(),"full base + reserve blocks actual creation");
                h.assertTrue(CompostSoilSpawning.diagnostics(level,pos).stream().anyMatch(t->t.startsWith("ACTIVE ")&&t.contains("pending=1")),"successful roll retained");
                for(int i=0;i<40;i++){
                    data.setGameTime(level.getGameTime()+1);
                    net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(()->true,level));
                }
                h.assertTrue(CompostSoilSpawning.diagnostics(level,pos).stream().anyMatch(t->t.startsWith("ACTIVE ")&&t.contains("pending=1")),"pending bounded at one during repeated full cap");
                created.getLast().discard();data.setGameTime(level.getGameTime()+1);
                // No new probability roll is due: this must consume the waiting attempt.
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(()->true,level));
                var spawned=level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(3));created.addAll(spawned);
                h.assertTrue(spawned.size()==1,"freed budget used by pending attempt immediately");
                h.assertTrue(CompostSoilSpawning.diagnostics(level,pos).stream().anyMatch(t->t.startsWith("ACTIVE ")&&t.contains("pending=0")),"success consumed pending");
                spawned.forEach(Entity::discard);
                // Refill, create another pending trial, then remove its exact tile.
                var replacement=EntityType.ZOMBIE.create(level,EntitySpawnReason.COMMAND);
                replacement.moveTo(pos.getX()+.5,pos.getY()+40,pos.getZ()+.5,0,0);replacement.getPersistentData().putBoolean("GtCompostSpawn",true);
                level.addFreshEntity(replacement);created.add(replacement);
                data.setGameTime(level.getGameTime()+20);level.random.setSeed(seed);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.LevelTickEvent.Pre(()->true,level));
                h.assertTrue(CompostSoilSpawning.diagnostics(level,pos).stream().anyMatch(t->t.startsWith("ACTIVE ")&&t.contains("pending=1")),"second pending exists before removal");
                level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
                h.assertTrue(CompostSoilSpawning.diagnostics(level,pos).stream().noneMatch(t->t.contains("pending=1")),"removing tile cancels its pending attempt");
                h.succeed();
            }finally{
                created.forEach(Entity::discard);p.discard();level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
                data.setGameTime(originalTime);level.setDayTime(originalDay);level.updateSkyBrightness();
                spawning.set(originalSpawning,level.getServer());
                for(var c:forced)level.setChunkForced(c.x,c.z,false);
            }
        });
    }
    @GameTest(template="radiation_empty")
    public static void compostConversionAndIndex(GameTestHelper h){
        var level=h.getLevel();var p=player(h);var pos=h.absolutePos(new BlockPos(1,2,1));p.moveTo(Vec3.atCenterOf(pos));
        Block[] from={Blocks.GRASS_BLOCK,Blocks.MYCELIUM,ModBlocks.METAL_BLOCKS.get("uranium_block").get(),Blocks.SCULK_CATALYST};
        Block[] to={ModBlocks.CUTE_SOIL.get(),ModBlocks.VICIOUS_SOIL.get(),ModBlocks.ACTIVE_SOIL.get(),ModBlocks.ABSOLUTE_TERRITORY.get()};
        int before=CompostSoilSpawning.indexedTiles(level);
        for(int i=0;i<4;i++){
            level.setBlock(pos,from[i].defaultBlockState(),3);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.CREEPER_COMPOST.get(),2));
            ModItems.CREEPER_COMPOST.get().useOn(context(p,pos));
            h.assertTrue(level.getBlockState(pos).is(to[i]) && p.getMainHandItem().getCount()==1,"correct conversion and one compost consumed");
            h.assertTrue(CompostSoilSpawning.indexedTiles(level)==before+1,"index no duplicate on replacements");
            level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);
            h.assertTrue(CompostSoilSpawning.indexedTiles(level)==before,"removal clears index");
        }
        level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.CREEPER_COMPOST.get(),2));
        ModItems.CREEPER_COMPOST.get().useOn(context(p,pos));
        h.assertTrue(p.getMainHandItem().getCount()==2 && level.getBlockState(pos).is(Blocks.STONE),"unsupported block untouched");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void soilPlacementAndOccupation(GameTestHelper h){
        var level=h.getLevel();var pos=h.absolutePos(new BlockPos(1,200,1));
        level.setBlock(pos,ModBlocks.ABSOLUTE_TERRITORY.get().defaultBlockState(),3);
        level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);level.setBlock(pos.above(2),Blocks.AIR.defaultBlockState(),3);
        h.assertTrue(CompostSoilSpawning.spawnOnTile(level,pos,EntityType.COD),"fish allowed without water");
        var mobs=level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(2));
        h.assertTrue(mobs.size()==1 && mobs.getFirst().getType()==EntityType.COD,"one actual fish at tile");
        h.assertTrue(CompostSoilSpawning.occupied(level,pos),"living occupant inhibits");
        mobs.getFirst().moveTo(pos.getX()+24.5,pos.getY()+1,pos.getZ()+.5,0,0);
        h.assertTrue(!CompostSoilSpawning.occupied(level,pos),"24 blocks frees tile");
        mobs.getFirst().discard();
        level.setBlock(pos.above(),Blocks.STONE.defaultBlockState(),3);
        h.assertTrue(!CompostSoilSpawning.spawnOnTile(level,pos,EntityType.COW),"collision rejected");
        for(var type:List.of(EntityType.WITHER,EntityType.ENDER_DRAGON,EntityType.GHAST,EntityType.RAVAGER,ModEntities.OG_CREEPER.get(),
                EntityType.IRON_GOLEM,EntityType.GIANT,ModEntities.ALT.get())){
            h.assertTrue(CompostSoilSpawning.excluded(type),"forbidden type excluded");
            h.assertTrue(!CompostSoilSpawning.spawnOnTile(level,pos,type),"forbidden type cannot enter through placement either");
        }
        h.assertTrue(!CompostSoilSpawning.excluded(EntityType.WARDEN) && !CompostSoilSpawning.excluded(EntityType.SNOW_GOLEM),"unrequested types remain allowed");
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void allSoilsAllowPlayerNearby(GameTestHelper h){
        var level=h.getLevel();var p=player(h);var pos=h.absolutePos(new BlockPos(1,205,1));
        p.moveTo(pos.getX()+2.5,pos.getY()+1,pos.getZ()+.5,0,0);level.addNewPlayer(p);
        Block[] soils={ModBlocks.CUTE_SOIL.get(),ModBlocks.VICIOUS_SOIL.get(),ModBlocks.ACTIVE_SOIL.get(),ModBlocks.ABSOLUTE_TERRITORY.get()};
        EntityType<?>[] mobs={EntityType.COW,EntityType.ZOMBIE,EntityType.ZOMBIE,EntityType.COD};
        for(int i=0;i<soils.length;i++){
            level.setBlock(pos,soils[i].defaultBlockState(),3);
            level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);level.setBlock(pos.above(2),Blocks.AIR.defaultBlockState(),3);
            h.assertTrue(!CompostSoilSpawning.occupied(level,pos),"player two blocks away is not an occupancy mob");
            h.assertTrue(CompostSoilSpawning.spawnOnTile(level,pos,mobs[i]),"soil permits spawn two blocks from player");
            var spawned=level.getEntitiesOfClass(Mob.class,new AABB(pos).inflate(2));
            h.assertTrue(spawned.size()==1,"one mob actually spawned");spawned.forEach(Entity::discard);
        }
        p.discard();level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void petPlacementFeedingAndSave(GameTestHelper h){
        var level=h.getLevel();var p=player(h);var pos=h.absolutePos(new BlockPos(1,210,1));p.moveTo(Vec3.atCenterOf(pos));
        p.moveTo(pos.getX()+2.5,pos.getY()+1,pos.getZ()+.5,0,0);
        level.addNewPlayer(p); // Register owner, outside the target collision box.
        level.setBlock(pos,Blocks.STONE.defaultBlockState(),3);level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),3);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.BABY_CREEPER.get(),2));
        ModItems.BABY_CREEPER.get().useOn(context(p,pos));
        var pets=level.getEntitiesOfClass(BabyCreeperEntity.class,new AABB(pos).inflate(2));
        h.assertTrue(pets.size()==1 && p.getMainHandItem().getCount()==1,"one item creates one pet");var pet=pets.getFirst();
        h.assertTrue(pet.isOwnedBy(p) && pet.isPersistenceRequired(),"owned persistent pet");
        ModItems.BABY_CREEPER.get().useOn(context(p,pos));h.assertTrue(p.getMainHandItem().getCount()==1,"occupied placement no consumption");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.MOSS_BLOCK,4));pet.setHealth(pet.getMaxHealth());
        pet.mobInteract(p,InteractionHand.MAIN_HAND);pet.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.getMainHandItem().getCount()==3,"full health only one feed per cooldown");
        pet.setHealth(10);pet.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(pet.getHealth()==14 && p.getMainHandItem().getCount()==2,"healing permitted during affection cooldown");
        CompoundTag tag=new CompoundTag();pet.saveWithoutId(tag);
        var loaded=ModEntities.BABY_CREEPER.get().create(level,EntitySpawnReason.LOAD);loaded.load(tag);
        h.assertTrue(loaded.isOwnedBy(p) && loaded.isPersistenceRequired(),"owner persists");loaded.setHealth(loaded.getMaxHealth());loaded.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(p.getMainHandItem().getCount()==2,"feed cooldown persists");
        pet.setHealth(.25F); // Pickup must not heal a critically injured pet.
        // Full inventory must not consume the living pet.
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        pet.mobInteract(p,InteractionHand.MAIN_HAND);h.assertTrue(!pet.isRemoved(),"full inventory leaves pet alive");
        p.getAbilities().instabuild=true;
        pet.mobInteract(p,InteractionHand.MAIN_HAND);h.assertTrue(!pet.isRemoved(),"full creative inventory also leaves pet alive");
        p.getAbilities().instabuild=false;
        p.getInventory().clearContent();pet.mobInteract(p,InteractionHand.MAIN_HAND);
        h.assertTrue(pet.isRemoved() && p.getInventory().getItem(0).is(ModItems.BABY_CREEPER.get()),"owner pickup produces exactly one item");
        p.getInventory().selected=0;
        ModItems.BABY_CREEPER.get().useOn(context(p,pos));
        var respawned=level.getEntitiesOfClass(BabyCreeperEntity.class,new AABB(pos).inflate(2));
        h.assertTrue(respawned.size()==1 && respawned.getFirst().getHealth()==.25F && p.getMainHandItem().isEmpty(),"pickup/release preserves health and amount");
        respawned.getFirst().discard();p.discard();level.setBlock(pos,Blocks.AIR.defaultBlockState(),3);h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void babyDirectSlotsAndDeath(GameTestHelper h){
        var p=player(h);p.getInventory().clearContent();var box=new ItemStack(Items.SHULKER_BOX);
        box.set(DataComponents.CONTAINER,ItemContainerContents.fromItems(List.of(new ItemStack(ModItems.BABY_CREEPER.get()))));
        p.getInventory().setItem(0,box);h.assertTrue(!BabyCreeperEffects.carried(p),"nested talisman gives no buff");
        p.getInventory().setItem(1,new ItemStack(ModItems.BABY_CREEPER.get(),3));h.assertTrue(BabyCreeperEffects.carried(p),"direct inventory buff");
        BabyCreeperEffects.death(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(p,p.damageSources().generic()));
        h.assertTrue(p.getInventory().getItem(1).isEmpty() && p.getInventory().getItem(0)==box,"death deletes all direct talismans but not shulker contents");h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void babyHesitationOnceAndExplicitIgnition(GameTestHelper h){
        var level=h.getLevel();var p=player(h);var pos=h.absolutePos(new BlockPos(1,215,1));p.moveTo(Vec3.atCenterOf(pos));p.getInventory().clearContent();
        p.getInventory().setItem(0,new ItemStack(ModItems.BABY_CREEPER.get()));var c=EntityType.CREEPER.create(level,EntitySpawnReason.COMMAND);
        c.moveTo(pos.getX()+1,pos.getY(),pos.getZ(),0,0);c.setTarget(p);
        h.assertTrue(BabyCreeperEffects.hesitate(c),"automatic close-range threat starts delay");
        h.assertTrue(c.getPersistentData().getLong("GtBabyHesitationUntil")==level.getServer().overworld().getGameTime()+200,"exact 200 ticks");
        CompoundTag saved=new CompoundTag();c.saveWithoutId(saved);var loaded=EntityType.CREEPER.create(level,EntitySpawnReason.LOAD);loaded.load(saved);loaded.setTarget(p);
        h.assertTrue(BabyCreeperEffects.hesitate(loaded),"reload preserves active hesitation");
        loaded.ignite();h.assertTrue(!BabyCreeperEffects.hesitate(loaded),"explicit ignition bypasses");
        c.getPersistentData().putLong("GtBabyHesitationUntil",0);
        h.assertTrue(!BabyCreeperEffects.hesitate(c),"no eternal re-stun");h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void babyExplosionDamageIsMultiplicative(GameTestHelper h){
        var p=player(h);p.getInventory().clearContent();p.setHealth(20);
        p.getInventory().setItem(0,new ItemStack(ModItems.BABY_CREEPER.get(),3));
        p.hurtServer(h.getLevel(),p.damageSources().explosion(null,null),10);
        h.assertTrue(Math.abs(p.getHealth()-14.4F)<.001F,"10 damage becomes 5.6 once despite three talismans");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void compostTradeUpgradeKeepsStock(GameTestHelper h){
        var offers=new MerchantOffers();var old=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.COD,2),new ItemStack(ModItems.CREEPER_COMPOST.get(),4),9,0,0);
        for(int i=0;i<9;i++)old.increaseUses();offers.add(old);
        OgCreeperTrades.upgradeCompost(offers,net.minecraft.util.RandomSource.create(7));var offer=offers.getFirst();
        h.assertTrue(offer.getResult().getCount()==1 && offer.getCostA().is(Items.MOSS_BLOCK) && offer.getCostA().getCount()>=40,"valuable one-unit moss price");
        h.assertTrue(offer.getCostB().getCount()>=10 && offer.isOutOfStock(),"fish second cost and stock preserved");h.succeed();
    }
}
