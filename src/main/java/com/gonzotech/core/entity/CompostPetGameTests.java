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
        for(var type:List.of(EntityType.WITHER,EntityType.ENDER_DRAGON,EntityType.GHAST,EntityType.RAVAGER,ModEntities.OG_CREEPER.get()))
            h.assertTrue(CompostSoilSpawning.excluded(type),"forbidden type excluded");
        h.assertTrue(!CompostSoilSpawning.excluded(ModEntities.ALT.get()) && !CompostSoilSpawning.excluded(EntityType.WARDEN),"latest explicit list respected");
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
