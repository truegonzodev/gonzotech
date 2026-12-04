package com.gonzotech.core.entity;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One server state machine; scans and path requests are spaced, never a job queue. */
final class AltLife {
    enum Mode { IDLE, MEET, SOCIAL_SHOW, THINK, OFFER, DRINK, SHAME }
    final AltVillagerEntity mob;
    final AltPocket pocket = new AltPocket();
    Mode mode = Mode.IDLE;
    ItemStack escrow = ItemStack.EMPTY;
    boolean initialized;
    BlockPos home;
    int radius, remaining, sleepTicks, drinkWait, drunkTicks, socialWait, nextGreeting;
    int attackWait, alertWait, roamWait, observeWait;
    UUID partner, customer, observing;
    UUID provoker, aggressor;
    int provocations, fearTicks;
    long firstProvocation;
    boolean retaliate, callAllies;
    Vec3 customerPos;
    final ArrayDeque<Long> drinks = new ArrayDeque<>();
    AltLife(AltVillagerEntity mob) { this.mob=mob; }
    void home(BlockPos p, int r) { home=p.immutable();radius=Math.max(8,Math.min(64,r));mob.restrictTo(home,radius); }
    boolean inside(Vec3 p) { return home==null || (p.x-home.getX())*(p.x-home.getX())+(p.z-home.getZ())*(p.z-home.getZ()) <= radius*radius; }
    String voice(String sound) {
        if(drunkTicks<=0)return sound;
        return switch(sound) {
            case "angry" -> "drunkandangry";
            case "happy" -> "drunkandhappy";
            case "yes" -> "drunkyes";
            case "no" -> "drunkno";
            default -> sound;
        };
    }
    void say(String s) { mob.playSound(AltSounds.get(voice(s)), .8F, .95F+mob.getRandom().nextFloat()*.1F); }
    private int random(int min, int max) { return min+mob.getRandom().nextInt(max-min+1); }
    void initialize() {
        if (initialized) return;
        initialized=true;
        AltPocket.seed(pocket,mob.getRandom());
        drinkWait=random(1200,3600); socialWait=random(100,400);roamWait=random(20,100);
    }
    void tick(ServerLevel level) {
        initialize();
        if(drinkWait>0)drinkWait--;
        if(socialWait>0)socialWait--;
        if(attackWait>0)attackWait--;
        if(alertWait>0)alertWait--;
        if(drunkTicks>0)drunkTicks--;
        if(provocations>0 && level.getGameTime()-firstProvocation>600) {provocations=0;provoker=null;}
        if(fearTicks>0 && --fearTicks==0) clearProvokedReaction();
        if(sleepTicks>0) {
            sleepTicks--;mob.getNavigation().stop();mob.visual(false,sleepTicks>0);
            if(mob.tickCount%40==0) particles(level,ParticleTypes.CLOUD,1);
            return;
        }
        mob.visual(mode==Mode.DRINK,false);
        if(drunkTicks>0 && mob.tickCount%20==0)
            level.sendParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,0xFF739C46),mob.getX(),mob.getEyeY(),mob.getZ(),2,.25,.15,.25,0);
        if(fearTicks>0 && inside(mob.position()) && reactToPlayer(level))return;
        // Staggered entity queries. No world-wide searches or forced chunk loads.
        if((mob.tickCount+mob.getId())%20==0) scanThreat(level);
        LivingEntity target=mob.getTarget();
        if(validThreat(target) && inside(target.position()) && mob.distanceToSqr(target)<32*32) {
            if(mode!=Mode.IDLE) cancel();
            fight(level,target);return;
        }
        if(target!=null)mob.setTarget(null);
        if(!inside(mob.position())) {
            if(mode!=Mode.IDLE)cancel();
            if(mob.tickCount%20==0 && home!=null && level.hasChunkAt(home)) move(Vec3.atBottomCenterOf(home),.65);
            return;
        }
        if(mode==Mode.DRINK) { drink(level);return; }
        if(mode==Mode.THINK || mode==Mode.OFFER) { trade(level);return; }
        if(mode==Mode.MEET || mode==Mode.SOCIAL_SHOW) { social(level);return; }
        if(mode==Mode.SHAME) {
            if(--remaining<=0) { mode=Mode.IDLE;customer=null;customerPos=null; }
            else if(mob.tickCount%20==0 && customerPos!=null) flee(customerPos, .85);
            return;
        }
        if((mob.tickCount+mob.getId())%10==0 && collect(level))return;
        if(drinkWait<=0) {
            int slot=pocket.find(true,mob.getRandom());
            if(slot>=0) {escrow=pocket.take(slot);mode=Mode.DRINK;remaining=40;show();mob.getNavigation().stop();return;}
            drinkWait=100;
        }
        if(socialWait<=0 && (mob.tickCount+mob.getId())%20==0 && meet(level))return;
        wander(level);
    }
    static boolean validThreat(LivingEntity e) {
        if(e==null || !e.isAlive())return false;
        return e.getType()==EntityType.ZOMBIE || e.getType()==EntityType.HUSK || e.getType()==EntityType.DROWNED;
    }
    private void scanThreat(ServerLevel level) {
        LivingEntity current=mob.getTarget();
        if(validThreat(current) && mob.distanceToSqr(current)<24*24 && inside(current.position()))return;
        LivingEntity best=null;double distance=16*16;
        for(var e:level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class,mob.getBoundingBox().inflate(16),AltLife::validThreat)) {
            double d=mob.distanceToSqr(e);
            if(d<distance && inside(e.position()) && mob.hasLineOfSight(e)) { best=e;distance=d; }
        }
        mob.setTarget(best);
    }
    private void fight(ServerLevel level, LivingEntity target) {
        mob.getLookControl().setLookAt(target,30,30);
        if(alertWait<=0) {
            alertWait=100;say("angry");
            for(var alt:level.getEntitiesOfClass(AltVillagerEntity.class,mob.getBoundingBox().inflate(16),a->a!=mob && a.isAlive() && !a.isInComa()))
                if(alt.life.inside(target.position()) && alt.getTarget()==null && mob.hasLineOfSight(alt))alt.setTarget(target);
        }
        double d=mob.distanceToSqr(target);
        if(mob.tickCount%10==0) {
            if(d<25) flee(target.position(),.8);
            else if(d>64 || !mob.hasLineOfSight(target)) move(target.position(),.65);
            else mob.getNavigation().stop();
        }
        if(d>=25 && d<=64 && attackWait<=0 && mob.hasLineOfSight(target)) {
            throwCombatBottle(level,target);
        }
    }
    private boolean throwCombatBottle(ServerLevel level, LivingEntity target) {
        var bottle=new AltBottleEntity(level,mob);
        // Combat sprites are non-collectible and never consume pocket items.
        if(mob.getRandom().nextBoolean()) bottle.setItem(new ItemStack(com.gonzotech.core.registry.ModItems.VODKA_BOTTLE.get()));
        Vec3 delta=target.position().add(0,target.getBbHeight()*.55,0).subtract(bottle.position());
        bottle.shoot(delta.x,delta.y+Math.sqrt(mob.distanceToSqr(target))*.12,delta.z,1.15F,4F);
        if(!level.addFreshEntity(bottle))return false;
        attackWait=40;say("attack"+random(1,3));return true;
    }
    void onPlayerHit(ServerPlayer player) {
        if(!player.isAlive() || player.isSpectator())return;
        long now=mob.level().getGameTime();
        if(!player.getUUID().equals(provoker) || provocations==0 || now-firstProvocation>600) {
            provoker=player.getUUID();provocations=0;firstProvocation=now;
        }
        if(!player.getUUID().equals(aggressor)) {retaliate=false;callAllies=false;}
        aggressor=player.getUUID();fearTicks=100;
        // A real hit wakes the resident; interrupted exchanges settle their escrow normally.
        sleepTicks=0;cancel();mob.visual(false,false);say("angry");
        if(++provocations>=3) {provocations=0;retaliate=true;callAllies=true;}
        flee(player.position(),.85);
    }
    private void clearProvokedReaction() {
        aggressor=null;fearTicks=0;retaliate=false;callAllies=false;
    }
    private boolean reactToPlayer(ServerLevel level) {
        var found=aggressor==null?null:level.getPlayerByUUID(aggressor);
        if(!(found instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator() || mob.distanceToSqr(player)>32*32) {
            clearProvokedReaction();return false;
        }
        mob.getLookControl().setLookAt(player,30,30);
        double distance=mob.distanceToSqr(player);
        if(mob.tickCount%10==0) {
            if(distance<64)flee(player.position(),.85);
            else mob.getNavigation().stop();
        }
        if(retaliate && distance>=25 && distance<=16*16 && inside(player.position())
            && attackWait<=0 && mob.hasLineOfSight(player) && throwCombatBottle(level,player)) {
            retaliate=false;
            if(callAllies) {
                callAllies=false;
                for(var ally:level.getEntitiesOfClass(AltVillagerEntity.class,mob.getBoundingBox().inflate(16),
                    a->a!=mob && a.isAlive() && !a.isNoAi() && !a.isInComa() && mob.distanceToSqr(a)<=16*16)) {
                    // One independent roll per neighbor. No recursive calls or queued attacks.
                    if(ally.life.inside(player.position()) && mob.getRandom().nextInt(100)<33)
                        ally.life.joinRetaliation(player);
                }
            }
        }
        return true;
    }
    void joinRetaliation(ServerPlayer player) {
        // Keep an existing direct victim's reaction; allies never overwrite its attacker/call.
        if(fearTicks>0)return;
        cancel();aggressor=player.getUUID();fearTicks=100;retaliate=true;callAllies=false;
        say("angry");
    }
    private void move(Vec3 p,double speed) {
        if(inside(p) && mob.level().hasChunkAt(BlockPos.containing(p))) mob.getNavigation().moveTo(p.x,p.y,p.z,speed);
    }
    private void flee(Vec3 from,double speed) {
        Vec3 p=DefaultRandomPos.getPosAway(mob,8,3,from);
        if(p!=null)move(p,speed);else mob.getNavigation().stop();
    }
    private void wander(ServerLevel level) {
        if(observeWait>0) {
            observeWait--;mob.getNavigation().stop();
            Entity watched=observing==null?null:level.getEntity(observing);
            if(watched!=null && watched.isAlive() && mob.distanceToSqr(watched)<144)mob.getLookControl().setLookAt(watched,30,30);
            return;
        }
        if(--roamWait>0)return;
        roamWait=drunkTicks>0?random(10,45):random(60,140);
        if(mob.getRandom().nextInt(drunkTicks>0?3:5)==0) {
            observeWait=random(40,100);
            var list=level.getEntitiesOfClass(LivingEntity.class,mob.getBoundingBox().inflate(8),e->e!=mob && e.isAlive());
            if(!list.isEmpty()) {var watched=list.get(mob.getRandom().nextInt(list.size()));observing=watched.getUUID();mob.getLookControl().setLookAt(watched,30,30);}
            else mob.getLookControl().setLookAt(mob.getX()+random(-6,6),mob.getEyeY(),mob.getZ()+random(-6,6));
            return;
        }
        Vec3 p=DefaultRandomPos.getPos(mob,drunkTicks>0?7:5,3);
        if(p!=null)move(p,drunkTicks>0?.25+mob.getRandom().nextDouble()*.65:.5);
    }
    /** Player gifts only: NPC drops cannot be recycled as new payments. */
    private boolean collect(ServerLevel level) {
        ItemEntity best=null;double distance=100;
        for(var item:level.getEntitiesOfClass(ItemEntity.class,mob.getBoundingBox().inflate(10),e->e.isAlive() && !e.hasPickUpDelay())) {
            if(!inside(item.position()) || !mob.hasLineOfSight(item) || !pocket.canAdd(item.getItem()))continue;
            boolean delivered=item.getPersistentData().hasUUID("AltRecipient") && item.getPersistentData().getUUID("AltRecipient").equals(mob.getUUID());
            boolean gift=item.getOwner() instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator() && AltPocket.payment(item.getItem());
            if(!delivered && !gift)continue;
            double d=mob.distanceToSqr(item);
            if(d<distance){best=item;distance=d;}
        }
        if(best==null)return false;
        if(distance>2.25) {move(best.position(),.65);return true;}
        if(best.getPersistentData().hasUUID("AltRecipient")) {
            if(pocket.addOne(best.getItem())) {best.getItem().shrink(1);if(best.getItem().isEmpty())best.discard();say("happy");}
            return true;
        }
        return acceptGift(best);
    }
    boolean acceptGift(ItemEntity item) {
        if(mode!=Mode.IDLE || !item.isAlive() || item.hasPickUpDelay() || !(item.getOwner() instanceof ServerPlayer sp)
            || !sp.isAlive() || sp.isSpectator() || !AltPocket.payment(item.getItem()) || !pocket.canAdd(item.getItem())) return false;
        int offer=pocket.find(false,mob.getRandom());
        // Reserve BEFORE inserting payment, so its own bottle cannot be offered back.
        escrow=pocket.take(offer);
        if(!pocket.addOne(item.getItem())) {restore();return false;}
        item.getItem().shrink(1);if(item.getItem().isEmpty())item.discard();
        customer=sp.getUUID();customerPos=sp.position();mob.getNavigation().stop();
        if(escrow.isEmpty()) {mode=Mode.SHAME;remaining=100;say("confused");particles((ServerLevel)mob.level(),ParticleTypes.HEART,5);}
        else {mode=Mode.THINK;remaining=random(20,40);say("trading1");}
        return true;
    }
    private void trade(ServerLevel level) {
        var player=customer==null?null:level.getPlayerByUUID(customer);
        if(player!=null && player.isAlive() && mob.distanceToSqr(player)<16*16) { customerPos=player.position();mob.getLookControl().setLookAt(player,30,30); }
        if(--remaining>0)return;
        if(mode==Mode.THINK){mode=Mode.OFFER;remaining=random(40,60);show();return;}
        if(toss(level,customerPos,null,customer)) { escrow=ItemStack.EMPTY;clearHand();mode=Mode.IDLE;customer=null;customerPos=null;say("trading2"); }
        else remaining=20;
    }
    private boolean meet(ServerLevel level) {
        socialWait=40;
        for(var other:level.getEntitiesOfClass(AltVillagerEntity.class,mob.getBoundingBox().inflate(10),a->a!=mob && a.isAlive() && !a.isNoAi())) {
            AltLife b=other.life;
            if(b.mode!=Mode.IDLE || b.sleepTicks>0 || b.fearTicks>0 || validThreat(other.getTarget()) || b.socialWait>0 || !inside(other.position()) || !b.inside(mob.position()) || !mob.hasLineOfSight(other))continue;
            partner=other.getUUID();b.partner=mob.getUUID();mode=b.mode=Mode.MEET;remaining=b.remaining=200;
            return true;
        }
        return false;
    }
    private void social(ServerLevel level) {
        Entity entity=partner==null?null:level.getEntity(partner);
        if(!(entity instanceof AltVillagerEntity other) || !other.isAlive() || !mob.getUUID().equals(other.life.partner)
            || !inside(other.position()) || mob.distanceToSqr(other)>16*16) {cancel();return;}
        mob.getLookControl().setLookAt(other,30,30);
        if(--remaining<=0) {
            if(mode==Mode.SOCIAL_SHOW && !escrow.isEmpty()) {
                if(!toss(level,other.position(),other.getUUID(),null)){remaining=20;return;}
                escrow=ItemStack.EMPTY;
            }
            // Do not cancel the other resident before its own pending toss.
            if(mode==Mode.SOCIAL_SHOW && other.life.mode==Mode.SOCIAL_SHOW && !other.life.escrow.isEmpty()) {remaining=1;return;}
            cancel();return;
        }
        if(mode==Mode.MEET) {
            if(mob.distanceToSqr(other)>6.25) {if(mob.tickCount%10==0)move(other.position(),.5);return;}
            mob.getNavigation().stop();other.getNavigation().stop();
            if(mob.getUUID().compareTo(other.getUUID())>0)return;
            mode=other.life.mode=Mode.SOCIAL_SHOW;remaining=other.life.remaining=random(60,100);
            say("talkingtoalt"+random(1,3));other.life.say("talkingtoalt"+random(1,3));
            if(mob.getRandom().nextBoolean()) {
                int a=pocket.find(false,mob.getRandom()),b=other.life.pocket.find(false,mob.getRandom());
                if(a>=0 && b>=0) {
                    escrow=pocket.take(a);other.life.escrow=other.life.pocket.take(b);
                    if(!pocket.canAdd(other.life.escrow) || !other.life.pocket.canAdd(escrow)) {restore();other.life.restore();}
                    else {show();other.life.show();}
                }
            }
        }
    }
    private void drink(ServerLevel level) {
        if(remaining%10==0)mob.playSound(SoundEvents.GENERIC_DRINK.value(),.7F,1);
        if(--remaining>0)return;
        escrow=ItemStack.EMPTY;clearHand();mode=Mode.IDLE;drinkWait=random(1200,3600);drunkTicks=1200;
        say("drunk");mob.visual(false,false);
        long now=level.getGameTime();drinks.addLast(now);
        while(!drinks.isEmpty() && now-drinks.peekFirst()>=7200)drinks.removeFirst();
        var bottle=new AltBottleEntity(level,mob);
        float yaw=mob.getYHeadRot()+random(-35,35);
        bottle.shootFromRotation(mob,-10F,yaw,0,.65F,8);
        level.addFreshEntity(bottle);
        if(drinks.size()>=3) {drinks.clear();sleepTicks=1200;mob.visual(false,true);mob.getNavigation().stop();say("alcoholiccoma");}
    }
    private void show() { mob.setItemSlot(EquipmentSlot.MAINHAND,escrow.copy()); }
    private void clearHand() {mob.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);}
    private void restore() {
        if(!escrow.isEmpty() && pocket.addOne(escrow))escrow=ItemStack.EMPTY;
        else if(!escrow.isEmpty() && mob.level() instanceof ServerLevel level && toss(level,mob.position(),null,null))escrow=ItemStack.EMPTY;
        clearHand();
    }
    private void cancel() {
        // Interrupted player payment still owes its reserved reward, even across combat.
        if(customer!=null && !escrow.isEmpty()) {
            if(mob.level() instanceof ServerLevel level && toss(level,customerPos,null,customer))escrow=ItemStack.EMPTY;
            else {mode=Mode.OFFER;remaining=20;return;}
        } else restore();
        if(!escrow.isEmpty()) {mode=Mode.OFFER;remaining=20;return;}
        clearHand();mode=Mode.IDLE;partner=null;customer=null;customerPos=null;mob.visual(false,false);socialWait=random(300,800);
    }
    private boolean toss(ServerLevel level, Vec3 toward, UUID receiver, UUID player) {
        if(escrow.isEmpty())return true;
        ItemEntity drop=new ItemEntity(level,mob.getX(),mob.getEyeY()-.25,mob.getZ(),escrow.copy());
        drop.setThrower(mob);drop.setPickUpDelay(20);
        if(receiver!=null)drop.getPersistentData().putUUID("AltRecipient",receiver);
        if(player!=null)drop.setTarget(player);
        Vec3 dir=(toward==null?mob.getLookAngle():toward.subtract(mob.position())).normalize();
        drop.setDeltaMovement(dir.x*.25,.2,dir.z*.25);
        return level.addFreshEntity(drop);
    }
    private void particles(ServerLevel level,net.minecraft.core.particles.ParticleOptions particle,int count) {
        level.sendParticles(particle,mob.getX(),mob.getEyeY()+.2,mob.getZ(),count,.3,.15,.3,.01);
    }
    void discardOnDeath() {
        pocket.drain();escrow=ItemStack.EMPTY;clearHand();
    }
    CompoundTag save() {
        var tag=new CompoundTag();tag.putBoolean("Initialized",initialized);pocket.save(tag,mob.registryAccess());
        if(home!=null){tag.putLong("Home",home.asLong());tag.putInt("Radius",radius);}
        tag.putString("Mode",mode.name());tag.putInt("Remaining",remaining);
        tag.putInt("Sleep",sleepTicks);tag.putInt("DrinkWait",drinkWait);tag.putInt("Drunk",drunkTicks);tag.putInt("SocialWait",socialWait);
        tag.putLongArray("Drinks",drinks.stream().mapToLong(Long::longValue).toArray());
        if(!escrow.isEmpty())tag.put("Escrow",escrow.save(mob.registryAccess()));
        if(partner!=null)tag.putUUID("Partner",partner);
        if(customer!=null)tag.putUUID("Customer",customer);
        if(customerPos!=null){tag.putDouble("CX",customerPos.x);tag.putDouble("CY",customerPos.y);tag.putDouble("CZ",customerPos.z);}
        if(provoker!=null)tag.putUUID("Provoker",provoker);
        if(aggressor!=null)tag.putUUID("Aggressor",aggressor);
        tag.putInt("Provocations",provocations);tag.putLong("FirstProvocation",firstProvocation);
        tag.putInt("FearTicks",fearTicks);tag.putBoolean("Retaliate",retaliate);tag.putBoolean("CallAllies",callAllies);
        return tag;
    }
    void load(CompoundTag tag) {
        initialized=tag.getBoolean("Initialized");pocket.load(tag,mob.registryAccess());
        if(tag.contains("Home"))home(BlockPos.of(tag.getLong("Home")),tag.getInt("Radius"));
        try {mode=Mode.valueOf(tag.getString("Mode"));}catch(IllegalArgumentException e){mode=Mode.IDLE;}
        remaining=Math.max(0,Math.min(200,tag.getInt("Remaining")));
        sleepTicks=Math.max(0,Math.min(1200,tag.getInt("Sleep")));drinkWait=Math.max(0,Math.min(3600,tag.getInt("DrinkWait")));
        drunkTicks=Math.max(0,Math.min(1200,tag.getInt("Drunk")));socialWait=Math.max(0,Math.min(800,tag.getInt("SocialWait")));
        drinks.clear();for(long time:tag.getLongArray("Drinks"))if(drinks.size()<3)drinks.add(time);
        escrow=tag.contains("Escrow",10) ? ItemStack.parse(mob.registryAccess(),tag.getCompound("Escrow")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        partner=tag.hasUUID("Partner")?tag.getUUID("Partner"):null;customer=tag.hasUUID("Customer")?tag.getUUID("Customer"):null;
        customerPos=tag.contains("CX")?new Vec3(tag.getDouble("CX"),tag.getDouble("CY"),tag.getDouble("CZ")):null;
        provoker=tag.hasUUID("Provoker")?tag.getUUID("Provoker"):null;
        aggressor=tag.hasUUID("Aggressor")?tag.getUUID("Aggressor"):null;
        provocations=provoker==null?0:Math.max(0,Math.min(2,tag.getInt("Provocations")));
        firstProvocation=tag.getLong("FirstProvocation");
        fearTicks=aggressor==null?0:Math.max(0,Math.min(100,tag.getInt("FearTicks")));
        retaliate=fearTicks>0 && tag.getBoolean("Retaliate");callAllies=retaliate && tag.getBoolean("CallAllies");
        clearHand();if(mode==Mode.OFFER || mode==Mode.SOCIAL_SHOW || mode==Mode.DRINK)show();mob.visual(mode==Mode.DRINK,sleepTicks>0);
    }
}
