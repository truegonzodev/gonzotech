package com.gonzotech.core.entity;

import com.gonzotech.core.registry.ModEntities;
import com.gonzotech.core.registry.ModItems;
import com.gonzotech.core.network.ServerSecurityGameTests;
import com.gonzotech.chalkboard.notes.*;
import com.gonzotech.chalkboard.progress.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.*;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class AltLifeGameTests {
    private static AltVillagerEntity alt(GameTestHelper h) {
        var a=ModEntities.ALT.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        a.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,2,2))));
        a.setNoAi(true);a.life.initialize();a.life.pocket.drain();return a;
    }
    private static ServerPlayer player(GameTestHelper h) {
        var p=ServerSecurityGameTests.player(h);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),p,
            net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false)) {
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet) {}
        };
        p.setClientLoaded(true);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(3,2,2))));return p;
    }
    private static ItemEntity gift(GameTestHelper h,ServerPlayer p,ItemStack stack) {
        var item=new ItemEntity(h.getLevel(),p.getX(),p.getY(),p.getZ(),stack);
        item.setThrower(p);item.setNoPickUpDelay();return item;
    }
    @GameTest(template="radiation_empty")
    public static void altStartingPocketAndPersistence(GameTestHelper h) {
        int sketches=0;
        for(int seed=0;seed<2000;seed++) {
            var pocket=new AltPocket();AltPocket.seed(pocket,RandomSource.create(seed));
            var tag=new CompoundTag();pocket.save(tag,h.getLevel().registryAccess());
            var restored=new AltPocket();restored.load(tag,h.getLevel().registryAccess());
            h.assertTrue(pocket.count()==restored.count(),"inventory survives NBT");
            Map<Item,Integer> amounts=new HashMap<>();
            for(var s:restored.drain())amounts.merge(s.getItem(),s.getCount(),Integer::sum);
            h.assertTrue(amounts.size()>=4 && amounts.size()<=6,"4..6 distinct types");
            for(var entry:amounts.entrySet()) h.assertTrue(entry.getValue()>=1 && entry.getValue()<=5,"1..5 of type");
            h.assertTrue(amounts.getOrDefault(ModItems.STRANGE_WRITING.get(),0)<=1,"one sketch maximum");
            sketches+=amounts.getOrDefault(ModItems.STRANGE_WRITING.get(),0);
        }
        h.assertTrue(sketches>=280 && sketches<=390,"one in six residents has a single sketch: "+sketches);
        var a=alt(h);a.setFactoryHome(a.blockPosition(),19);a.life.pocket.addOne(new ItemStack(Items.PAPER));
        var tag=new CompoundTag();a.addAdditionalSaveData(tag);
        var b=alt(h);b.readAdditionalSaveData(tag);b.life.initialize();
        h.assertTrue(b.life.pocket.count()==1 && b.life.radius==19 && b.life.home.equals(a.life.home),"no reroll and home persists");
        h.assertTrue(!b.life.inside(Vec3.atCenterOf(a.life.home).add(20,0,0)),"home boundary rejects distant destination");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altGiftEscrowAndNoStock(GameTestHelper h) {
        var a=alt(h);var p=player(h);
        a.life.pocket.addOne(new ItemStack(Items.PAPER));
        var payment=gift(h,p,new ItemStack(ModItems.VODKA_BOTTLE.get(),2));
        h.assertTrue(a.life.acceptGift(payment),"accept one player payment");
        h.assertTrue(payment.getItem().getCount()==1 && a.life.escrow.is(Items.PAPER) && a.life.pocket.count()==1,"one paid item, one reserved reward");
        h.assertTrue(!a.life.acceptGift(payment),"busy cannot accept twice");
        var tag=new CompoundTag();a.addAdditionalSaveData(tag);
        var b=alt(h);b.readAdditionalSaveData(tag);
        h.assertTrue(b.life.escrow.is(Items.PAPER) && b.life.customer.equals(p.getUUID()),"payment debt persists");
        for(int i=0;i<110;i++)b.life.tick(h.getLevel());
        var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,b.getBoundingBox().inflate(2),e->e.getItem().is(Items.PAPER));
        h.assertTrue(drops.stream().mapToInt(e->e.getItem().getCount()).sum()==1,"one reward after resume");
        h.assertTrue(b.life.escrow.isEmpty(),"escrow cleared after successful drop");
        for(var d:drops)d.discard();
        var empty=alt(h);var present=gift(h,p,new ItemStack(Items.GLASS_BOTTLE));
        h.assertTrue(empty.life.acceptGift(present) && empty.life.mode==AltLife.Mode.SHAME,"empty merchant accepts gift and feels shame");
        h.assertTrue(empty.life.pocket.count()==1 && empty.life.escrow.isEmpty(),"gift is inventory, no invented reward");
        var npcDrop=new ItemEntity(h.getLevel(),p.getX(),p.getY(),p.getZ(),new ItemStack(Items.GLASS_BOTTLE));npcDrop.setThrower(a);
        h.assertTrue(!alt(h).life.acceptGift(npcDrop),"NPC drops cannot loop into player payments");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altAlcoholAndComaPersist(GameTestHelper h) {
        var a=alt(h);
        for(int i=0;i<3;i++) {
            a.life.pocket.addOne(new ItemStack(ModItems.VODKA_BOTTLE.get()));a.life.drinkWait=0;
            a.life.tick(h.getLevel());
            h.assertTrue(a.life.mode==AltLife.Mode.DRINK,"start drink from actual stock");
            h.assertTrue(a.life.pocket.count()==0 && !a.life.escrow.isEmpty(),"bottle reserved during animation");
            for(int t=0;t<40;t++)a.life.tick(h.getLevel());
            h.assertTrue(a.life.escrow.isEmpty() && a.life.drinkWait>=1200 && a.life.drinkWait<=3600,"consumed once, 1..3 minute timer");
        }
        h.assertTrue(a.life.sleepTicks==1200 && a.isInComa(),"third portion within six minutes causes one minute sleep");
        var tag=new CompoundTag();a.addAdditionalSaveData(tag);var b=alt(h);b.readAdditionalSaveData(tag);
        h.assertTrue(b.life.sleepTicks==1200 && b.isInComa() && b.life.pocket.count()==0,"sleep and consumption survive reload");
        for(int i=0;i<1200;i++)b.life.tick(h.getLevel());
        h.assertTrue(!b.isInComa(),"wakes after one minute loaded ticks");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altThreatsAndBottleDamage(GameTestHelper h) {
        var a=alt(h);a.setPos(a.position().add(0,12,0));
        for(var type:List.of(EntityType.ZOMBIE,EntityType.HUSK,EntityType.DROWNED)) {
            var z=type.create(h.getLevel(),EntitySpawnReason.COMMAND);
            h.assertTrue(AltLife.validThreat(z),"approved threat "+type);
        }
        h.assertTrue(!AltLife.validThreat(EntityType.ZOMBIE_VILLAGER.create(h.getLevel(),EntitySpawnReason.COMMAND)),"zombie villager excluded");
        h.assertTrue(!AltLife.validThreat(EntityType.SKELETON.create(h.getLevel(),EntitySpawnReason.COMMAND)),"skeleton excluded");
        var victim=EntityType.COW.create(h.getLevel(),EntitySpawnReason.COMMAND);victim.setPos(a.position().add(1,0,0));
        float hp=victim.getHealth();var bottle=new AltBottleEntity(h.getLevel(),a);
        bottle.onHit(new EntityHitResult(victim));
        h.assertTrue(victim.getHealth()==hp-3 && bottle.isRemoved(),"impact deals three damage and breaks");
        var z=EntityType.ZOMBIE.create(h.getLevel(),EntitySpawnReason.COMMAND);z.setPos(a.position().add(6,0,0));
        a.setTarget(z);a.life.alertWait=100;
        a.life.tick(h.getLevel());
        h.assertTrue(a.life.pocket.count()==0 && a.life.attackWait==40,"ranged attack consumes no inventory: target="+a.getTarget()+" los="+a.hasLineOfSight(z)+" distance="+a.distanceToSqr(z)+" cooldown="+a.life.attackWait);
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altSocialExchangeAndDeathNoLoot(GameTestHelper h) {
        var a=alt(h);a.setPos(a.position().add(0,12,0));var b=alt(h);b.setPos(a.position().add(1,0,0));
        h.getLevel().addFreshEntity(a);h.getLevel().addFreshEntity(b);
        a.life.partner=b.getUUID();b.life.partner=a.getUUID();a.life.mode=b.life.mode=AltLife.Mode.SOCIAL_SHOW;
        a.life.escrow=new ItemStack(Items.PAPER);b.life.escrow=new ItemStack(Items.NAUTILUS_SHELL);
        a.life.remaining=b.life.remaining=1;
        a.life.tick(h.getLevel());b.life.tick(h.getLevel());a.life.tick(h.getLevel());
        var drops=h.getLevel().getEntitiesOfClass(ItemEntity.class,a.getBoundingBox().inflate(2),e->e.getPersistentData().contains("AltRecipient"));
        h.assertTrue(drops.stream().mapToInt(e->e.getItem().getCount()).sum()==2,"two real exchange drops");
        h.assertTrue(a.life.escrow.isEmpty() && b.life.escrow.isEmpty(),"both escrow balances empty");
        for(var d:drops){d.setNoPickUpDelay();d.setPos(a.position());}
        a.tickCount=Math.floorMod(-a.getId(),10);b.tickCount=Math.floorMod(-b.getId(),10);
        a.life.tick(h.getLevel());b.life.tick(h.getLevel());
        h.assertTrue(a.life.pocket.count()==1 && b.life.pocket.count()==1,"partners collect addressed drops: "
            +a.life.pocket.count()+"/"+b.life.pocket.count()+" modes="+a.life.mode+"/"+b.life.mode+" drops="
            +drops.stream().map(e->e.getItem()+" alive="+e.isAlive()+" los="+a.hasLineOfSight(e)+" recipient="+e.getPersistentData()).toList());
        a.discard();b.discard();
        var dying=alt(h);dying.life.escrow=new ItemStack(Items.EMERALD);dying.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.EMERALD));
        dying.life.pocket.addOne(new ItemStack(Items.EMERALD));
        dying.setItemSlot(EquipmentSlot.OFFHAND,new ItemStack(Items.EMERALD));dying.setDropChance(EquipmentSlot.OFFHAND,1);
        h.getLevel().addFreshEntity(dying);dying.hurtServer(h.getLevel(),h.getLevel().damageSources().genericKill(),1000);
        var loot=h.getLevel().getEntitiesOfClass(ItemEntity.class,dying.getBoundingBox().inflate(2),e->e.getItem().is(Items.EMERALD));
        h.assertTrue(loot.isEmpty() && dying.life.pocket.count()==0 && dying.life.escrow.isEmpty(),"no pocket, escrow or equipped item death loot");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altProvocationDamageWindowAndPersistence(GameTestHelper h) {
        var a=alt(h);var p=player(h);var other=player(h);var level=h.getLevel();
        a.setPos(a.position().add(0,12,0));p.setPos(a.position().add(6,0,0));
        var damage=level.damageSources().playerAttack(p);
        a.setInvulnerable(true);a.hurtServer(level,damage,1);
        h.assertTrue(a.life.provocations==0,"rejected damage is not a provocation");
        a.setInvulnerable(false);
        h.assertTrue(a.hurtServer(level,damage,1) && a.life.provocations==1,"actual player hit counted");
        a.hurtServer(level,damage,1);
        h.assertTrue(a.life.provocations==1,"invulnerability frame does not count twice");
        a.life.onPlayerHit(other);
        h.assertTrue(a.life.provocations==1 && a.life.provoker.equals(other.getUUID()),"different players cannot pool hits");
        a.life.firstProvocation=level.getGameTime()-601;a.life.onPlayerHit(other);
        h.assertTrue(a.life.provocations==1,"quiet thirty seconds resets anger");
        a.life.onPlayerHit(p);a.life.onPlayerHit(p);
        var tag=new CompoundTag();a.addAdditionalSaveData(tag);var restored=alt(h);restored.readAdditionalSaveData(tag);
        h.assertTrue(restored.life.provocations==2 && restored.life.provoker.equals(p.getUUID()),"per-player counter persists");
        restored.life.onPlayerHit(p);
        h.assertTrue(restored.life.provocations==0 && restored.life.retaliate && restored.life.callAllies,"third hit arms exactly one response and resets count");
        tag=new CompoundTag();restored.addAdditionalSaveData(tag);var resumed=alt(h);resumed.readAdditionalSaveData(tag);
        h.assertTrue(resumed.life.retaliate && resumed.life.fearTicks==100,"pending response survives reload");
        resumed.life.drunkTicks=50;
        h.assertTrue(resumed.life.voice("angry").equals("drunkandangry") && resumed.life.voice("happy").equals("drunkandhappy")
            && resumed.life.voice("yes").equals("drunkyes") && resumed.life.voice("no").equals("drunkno"),"drunken voice variants");
        resumed.life.drunkTicks=0;h.assertTrue(resumed.life.voice("angry").equals("angry"),"sober voice retained");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altRetaliationOneShotAndLocalCall(GameTestHelper h) {
        var level=h.getLevel();var a=alt(h);var p=player(h);
        a.setPos(a.position().add(0,12,0));p.setPos(a.position().add(6,0,0));level.addNewPlayer(p);
        var neighbors=new ArrayList<AltVillagerEntity>();
        try {
            for(int i=0;i<20;i++) {
                var b=alt(h);b.setNoAi(false);b.setPos(a.position().add(0,0,1+i*.2));
                level.addFreshEntity(b);neighbors.add(b);
            }
            var far=alt(h);far.setNoAi(false);far.setPos(a.position().add(16.5,0,0));level.addFreshEntity(far);neighbors.add(far);
            a.life.onPlayerHit(p);a.life.onPlayerHit(p);a.life.onPlayerHit(p);
            a.getRandom().setSeed(354);a.life.tick(level);
            h.assertTrue(!a.life.retaliate && !a.life.callAllies && a.life.attackWait==40,"one successful throw clears response");
            var selected=neighbors.stream().filter(n->n.life.retaliate).toList();
            h.assertTrue(!selected.isEmpty() && selected.size()<20 && !far.life.retaliate,"independent partial call, strict radius sixteen");
            h.assertTrue(selected.stream().allMatch(n->!n.life.callAllies && n.life.provocations==0),"allies have one throw and cannot relay");
            for(var b:selected) {b.life.tick(level);h.assertTrue(!b.life.retaliate,"ally throws once");}
            for(int i=0;i<110;i++) {a.life.tick(level);for(var b:neighbors)b.life.tick(level);}
            var bottles=level.getEntitiesOfClass(AltBottleEntity.class,a.getBoundingBox().inflate(20),e->e.getOwner()==a || neighbors.contains(e.getOwner()));
            h.assertTrue(bottles.size()==1+selected.size(),"no repeat throws or call cascades after cooldown");
            bottles.forEach(Entity::discard);
            h.assertTrue(a.life.fearTicks==0 && a.life.aggressor==null,"finite flee response ends");
        } finally {
            neighbors.forEach(Entity::discard);level.removePlayerImmediately(p,Entity.RemovalReason.DISCARDED);
        }
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void alcoholUsesVanillaSipCadence(GameTestHelper h) {
        var sounds=new ArrayList<net.minecraft.sounds.SoundEvent>();
        var listener=new net.minecraft.world.entity.animal.Cow(EntityType.COW,h.getLevel()) {
            @Override public void playSound(net.minecraft.sounds.SoundEvent sound,float volume,float pitch) {sounds.add(sound);}
        };
        for(var item:List.of(ModItems.VODKA_BOTTLE.get(),ModItems.BEER_MUG.get(),ModItems.BEER_BUCKET.get())) {
            var stack=new ItemStack(item);sounds.clear();
            for(int remaining=32;remaining>0;remaining--)stack.onUseTick(h.getLevel(),listener,remaining);
            h.assertTrue(sounds.size()==6 && sounds.stream().allMatch(e->e==net.minecraft.sounds.SoundEvents.GENERIC_DRINK.value()),"six vanilla sips during use: "+item);
            var component=stack.get(DataComponents.CONSUMABLE);
            h.assertTrue(stack.getUseDuration(listener)==32 && !component.hasConsumeParticles(),"same duration, no food crumbs");
            var p=player(h);p.setItemInHand(InteractionHand.MAIN_HAND,stack);
            var result=stack.finishUsingItem(h.getLevel(),p);
            if(item==ModItems.VODKA_BOTTLE.get())h.assertTrue(result.is(Items.GLASS_BOTTLE) && result.getCount()==1,"one empty vodka bottle");
            else if(item==ModItems.BEER_BUCKET.get())h.assertTrue(result.is(Items.BUCKET) && result.getCount()==1,"one empty beer bucket");
            else h.assertTrue(result.isEmpty(),"mug consumed exactly once");
        }
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altExchangeCanBeStolenWithoutReplacement(GameTestHelper h) {
        var level=h.getLevel();var a=alt(h);var b=alt(h);var thief=player(h);
        a.setPos(a.position().add(0,12,0));b.setPos(a.position().add(1,0,0));thief.setPos(a.position());
        level.addFreshEntity(a);level.addFreshEntity(b);
        try {
            a.life.partner=b.getUUID();b.life.partner=a.getUUID();a.life.mode=b.life.mode=AltLife.Mode.SOCIAL_SHOW;
            a.life.escrow=new ItemStack(Items.PAPER);b.life.escrow=new ItemStack(Items.NAUTILUS_SHELL);
            a.life.remaining=b.life.remaining=1;
            a.life.tick(level);b.life.tick(level);a.life.tick(level);
            var drops=level.getEntitiesOfClass(ItemEntity.class,a.getBoundingBox().inflate(2),e->e.getPersistentData().hasUUID("AltRecipient"));
            h.assertTrue(drops.size()==2,"both real exchange drops exist");
            for(var item:drops){item.setNoPickUpDelay();item.playerTouch(thief);}
            h.assertTrue(thief.getInventory().countItem(Items.PAPER)==1 && thief.getInventory().countItem(Items.NAUTILUS_SHELL)==1,"player can steal either exchange drop");
            for(int i=0;i<220;i++){a.tickCount++;b.tickCount++;a.life.tick(level);b.life.tick(level);}
            h.assertTrue(a.life.pocket.count()==0 && b.life.pocket.count()==0 && a.life.escrow.isEmpty() && b.life.escrow.isEmpty(),"stolen goods are never recreated");
        } finally {a.discard();b.discard();}
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void altRecipientSurvivesItemMerge(GameTestHelper h) throws Exception {
        var a=new ItemEntity(h.getLevel(),0,100,0,new ItemStack(Items.PAPER));
        var b=new ItemEntity(h.getLevel(),0,100,0,new ItemStack(Items.PAPER));
        UUID first=UUID.randomUUID(),second=UUID.randomUUID();
        a.getPersistentData().putUUID("AltRecipient",first);b.getPersistentData().putUUID("AltRecipient",second);
        var merge=ItemEntity.class.getDeclaredMethod("tryToMerge",ItemEntity.class);merge.setAccessible(true);
        merge.invoke(a,b);
        h.assertTrue(a.getItem().getCount()==1 && b.getItem().getCount()==1 && !b.isRemoved(),"different recipients never merge");
        b.getPersistentData().putUUID("AltRecipient",first);merge.invoke(a,b);
        int total=(a.isRemoved()?0:a.getItem().getCount())+(b.isRemoved()?0:b.getItem().getCount());
        h.assertTrue(total==2 && (a.isRemoved() || b.isRemoved()),"same recipient merges without loss");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void strangeWritingUnlockAndPotionRules(GameTestHelper h) {
        h.assertTrue(AltPocket.payment(PotionContents.createItemStack(Items.POTION,Potions.MUNDANE)),"mundane accepted");
        h.assertTrue(AltPocket.payment(PotionContents.createItemStack(Items.SPLASH_POTION,Potions.WATER)),"effectless splash accepted");
        h.assertTrue(!AltPocket.payment(PotionContents.createItemStack(Items.POTION,Potions.POISON)),"poison rejected");
        h.assertTrue(!AltPocket.payment(new ItemStack(Items.PAPER)),"paper not payment");
        var packets=new ArrayList<net.minecraft.network.protocol.common.custom.CustomPacketPayload>();
        var p=player(h);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),
            new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),p,
            net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(),false)) {
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet) {
                if(packet instanceof net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket payload)packets.add(payload.payload());
            }
        };
        com.gonzotech.chalkboard.network.NotesNetwork.sendToPlayer(p);packets.clear();
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ModItems.STRANGE_WRITING.get(),2));
        var page=ScholarNotesContent.PAGES.get(ScholarNotesContent.indexOfNumber(38));
        h.assertTrue(!ScholarNotesContent.isUnlocked(page,new NotesState(999999,true,true,true,Set.of())),"page locked even with all tiers");
        ModItems.STRANGE_WRITING.get().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        ModItems.STRANGE_WRITING.get().use(h.getLevel(),p,InteractionHand.MAIN_HAND);
        var flags=p.getData(ModAttachments.CHALKBOARD_PROGRESS).getNoteFlags();
        h.assertTrue(p.getMainHandItem().getCount()==1 && flags.contains(ScholarNoteFlags.STRANGE_WRITING),"one permanent activation only");
        h.assertTrue(ScholarNotesContent.isUnlocked(page,new NotesState(0,false,false,false,flags)),"consumable alone unlocks page");
        var achievement=h.getLevel().getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.parse("gonzotech:strange_writing"));
        h.assertTrue(achievement!=null && p.getAdvancements().getOrStartProgress(achievement).isDone(),"separate sketch achievement awarded");
        h.assertTrue(packets.stream().filter(v->v instanceof com.gonzotech.chalkboard.network.NotesNetwork.SketchActivationPayload).count()==1,"one activation visual only");
        var unlocked=packets.stream().filter(v->v instanceof com.gonzotech.chalkboard.network.NotesNetwork.NotesUnlockedPayload)
            .map(v->(com.gonzotech.chalkboard.network.NotesNetwork.NotesUnlockedPayload)v).toList();
        h.assertTrue(unlocked.size()==1 && unlocked.getFirst().pages().equals(List.of(38)),"one page-transition notification, no repeat activation");
        h.succeed();
    }
}
