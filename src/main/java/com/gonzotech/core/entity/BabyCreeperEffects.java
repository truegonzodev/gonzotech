package com.gonzotech.core.entity;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.registry.ModItems;
import com.gonzotech.core.registry.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import java.util.EnumSet;

@EventBusSubscriber(modid=GonzoTechMod.MOD_ID)
public final class BabyCreeperEffects {
    private static final String USED="GtBabyHesitationUsed", UNTIL="GtBabyHesitationUntil";
    private BabyCreeperEffects() {}
    public static boolean carried(ServerPlayer p) {
        // Direct inventory slots only, never recurse into shulkers/bundles or menu cursors.
        for (int i=0;i<p.getInventory().getContainerSize();i++)
            if (p.getInventory().getItem(i).is(ModItems.BABY_CREEPER.get())) return true;
        return false;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void damage(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().is(DamageTypeTags.IS_EXPLOSION) && carried(p))
            event.setNewDamage(event.getNewDamage()*.56F);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        for (int i=0;i<p.getInventory().getContainerSize();i++)
            if (p.getInventory().getItem(i).is(ModItems.BABY_CREEPER.get())) p.getInventory().setItem(i, ItemStack.EMPTY);
    }
    /** One hesitation per physical creeper lifetime. Save/reload cannot restart it. */
    public static boolean hesitate(Creeper c) {
        if (!(c.level() instanceof ServerLevel level) || !ExcremaniaEvents.ordinaryCreeper(c) || c.isIgnited()) return false;
        var tag=c.getPersistentData(); long now=level.getServer().overworld().getGameTime();
        if (!tag.getBoolean(USED) && c.getTarget() instanceof ServerPlayer p && carried(p)
                && !ExcremaniaEvents.protectedFrom(c,p) && c.distanceToSqr(p)<9 && c.getSensing().hasLineOfSight(p)) {
            tag.putBoolean(USED,true); tag.putLong(UNTIL,now+200);
        }
        return tag.getLong(UNTIL)>now;
    }
    @SubscribeEvent public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Creeper c && ExcremaniaEvents.ordinaryCreeper(c))
            c.goalSelector.addGoal(0,new PauseGoal(c));
    }
    private static final class PauseGoal extends Goal {
        private final Creeper c;
        PauseGoal(Creeper c) { this.c=c;setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK,Flag.JUMP)); }
        @Override public boolean canUse() { return hesitate(c); }
        @Override public boolean canContinueToUse() { return hesitate(c); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            c.getNavigation().stop(); c.setSwellDir(-1);
            if(c.tickCount%20==0) ((ServerLevel)c.level()).sendParticles(ModParticles.QUESTION_MARK.get(),c.getX(),c.getEyeY()+.1,c.getZ(),1,.1,.1,.1,0);
        }
    }
}
