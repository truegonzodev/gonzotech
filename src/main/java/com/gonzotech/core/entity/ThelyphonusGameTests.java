package com.gonzotech.core.entity;

import com.gonzotech.core.registry.*;
import com.gonzotech.core.network.ServerSecurityGameTests;
import com.gonzotech.core.event.Phase3Events;
import com.gonzotech.machines.crafting.TierThreeCrafting;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class ThelyphonusGameTests {
    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id.contains(":") ? id : "gonzotech:"+id)));
    }
    @GameTest(template="radiation_empty")
    public static void thelyphonusNeutralAttributesAndLightIndependentSpawn(GameTestHelper h) {
        var mob=ModEntities.THELYPHONUS.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        h.assertTrue(mob.getMaxHealth()==12 && Math.abs(mob.getBbWidth()-1.05F)<.001 && Math.abs(mob.getBbHeight()-.675F)<.001,"12 HP and 75 percent physical dimensions");
        h.assertTrue(mob.targetSelector.getAvailableGoals().stream().noneMatch(g->g.getGoal() instanceof NearestAttackableTargetGoal<?>),"no unsolicited player/golem targeting at any light");
        var pos=h.absolutePos(new BlockPos(3,2,3));
        h.getLevel().setBlock(pos.below(),Blocks.STONE.defaultBlockState(),3);
        h.getLevel().setBlock(pos,Blocks.AIR.defaultBlockState(),3);
        h.assertTrue(SpawnPlacements.checkSpawnRules(ModEntities.THELYPHONUS.get(),h.getLevel(),EntitySpawnReason.NATURAL,pos,RandomSource.create(1)),"natural placement accepts solid ground without dark check");
        h.getLevel().setBlock(pos.below(),Blocks.AIR.defaultBlockState(),3);
        h.assertTrue(!SpawnPlacements.checkSpawnRules(ModEntities.THELYPHONUS.get(),h.getLevel(),EntitySpawnReason.NATURAL,pos,RandomSource.create(1)),"ignoring light does not ignore ground");
        var victim=ModEntities.THELYPHONUS.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        var aggressor=EntityType.ZOMBIE.create(h.getLevel(),EntitySpawnReason.COMMAND);
        victim.moveTo(pos,0,0); aggressor.moveTo(pos.offset(2,0,0),0,0);
        victim.tickCount=10; // HurtByTargetGoal compares hurt timestamp against its initial zero.
        victim.setLastHurtByMob(aggressor);
        var retaliation=victim.targetSelector.getAvailableGoals().stream().filter(g->g.getGoal() instanceof net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal).findFirst().orElseThrow().getGoal();
        h.assertTrue(retaliation.canUse(),"retaliates against attacker"); retaliation.start();
        h.assertTrue(victim.getTarget()==aggressor,"retaliation chooses the actual aggressor");
        h.succeed();
    }
    @GameTest(template="thelyphonus_movement",timeoutTicks=120)
    public static void thelyphonusUsesGroundPathsAndJumps(GameTestHelper h) {
        // Enclosed lane: one-block platform is reachable; a three-block wall is not.
        for(int x=0;x<=8;x++)for(int z=0;z<=8;z++)for(int y=1;y<=6;y++) {
            boolean boundary=x==0||x==8||z==0||z==8;
            h.setBlock(new BlockPos(x,y,z), y==1||boundary?Blocks.STONE:Blocks.AIR);
        }
        for(int x=5;x<=7;x++)for(int z=1;z<=7;z++)h.setBlock(new BlockPos(x,2,z),Blocks.STONE);
        var mob=ModEntities.THELYPHONUS.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        var start=h.absolutePos(new BlockPos(2,2,4));
        var target=h.absolutePos(new BlockPos(6,3,4));
        mob.moveTo(start.getX()+.5,start.getY(),start.getZ()+.5,0,0);
        mob.setOnGround(true);
        mob.goalSelector.getAvailableGoals().clear();
        h.getLevel().addFreshEntity(mob);
        h.assertTrue(mob.getNavigation().getClass()==net.minecraft.world.entity.ai.navigation.GroundPathNavigation.class,"ground navigation, no wall-climber fallback");
        mob.setClimbing(true);
        h.assertTrue(!mob.isClimbing()&&!mob.onClimbable(),"wall collision cannot enable climbing");
        h.assertTrue(mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)<1,"one-block rise requires jumping, not stepping");
        var path=mob.getNavigation().createPath(target,0);
        h.assertTrue(path!=null&&path.canReach(),"one-block platform has a ground path");
        mob.getNavigation().moveTo(path,1);
        h.runAfterDelay(60,()->{
            h.assertTrue(mob.getX()>start.getX()+2.5&&mob.getY()>=target.getY()-.05,"actually jumps onto one-block platform");
            mob.getNavigation().stop();
            mob.moveTo(start.getX()+.5,start.getY(),start.getZ()+.5,0,0);
            mob.setDeltaMovement(Vec3.ZERO);mob.setOnGround(true);
            for(int z=1;z<=7;z++)for(int y=2;y<=4;y++)h.setBlock(new BlockPos(4,y,z),Blocks.STONE);
            var blocked=mob.getNavigation().createPath(target,0);
            h.assertTrue(blocked==null||!blocked.canReach(),"three-block wall cannot be climbed or routed through");
            mob.discard();h.succeed();
        });
    }
    @GameTest(template="radiation_empty",timeoutTicks=200)
    public static void thelyphonusLootDoesNotDropTheInstrument(GameTestHelper h) {
        var mob=ModEntities.THELYPHONUS.get().create(h.getLevel(),EntitySpawnReason.COMMAND);
        var key=ResourceKey.create(Registries.LOOT_TABLE,ResourceLocation.parse("gonzotech:entities/thelyphonus"));
        var table=h.getLevel().getServer().reloadableRegistries().getLootTable(key);
        var params=new LootParams.Builder(h.getLevel()).withParameter(LootContextParams.THIS_ENTITY,mob)
            .withParameter(LootContextParams.ORIGIN,Vec3.ZERO).withParameter(LootContextParams.DAMAGE_SOURCE,h.getLevel().damageSources().generic()).create(LootContextParamSets.ENTITY);
        int amber=0,chitin=0;
        for(int seed=1;seed<=6000;seed++) {
            int strings=0;
            for(var stack:table.getRandomItems(params,RandomSource.create(seed))) {
                if(stack.is(Items.STRING))strings+=stack.getCount();
                else if(stack.is(ModItems.SOUR_AMBER.get())){h.assertTrue(stack.getCount()==1,"one amber");amber++;}
                else if(stack.is(ModItems.THELYPHONUS_CHITIN.get())){h.assertTrue(stack.getCount()==1,"one chitin");chitin++;}
                else h.fail("unexpected drop including instrument: "+stack);
            }
            h.assertTrue(strings>=1&&strings<=2,"every roll drops 1-2 string");
        }
        h.assertTrue(amber>1200&&amber<1560,"amber approximately 23 percent: "+amber);
        h.assertTrue(chitin>110&&chitin<250,"chitin approximately 3 percent: "+chitin);
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void thelyphonusRecipesLoadAndGateRealOutputs(GameTestHelper h) {
        var specs=new LinkedHashMap<String,String[]>();
        specs.put("ekran",new String[]{"minecraft:iron_bars","steel_plate","minecraft:iron_bars","minecraft:air","minecraft:iron_bars","minecraft:air","minecraft:iron_bars","steel_plate","minecraft:iron_bars"});
        for(String metal:new String[]{"copper","gold","silver","aluminum"})specs.put("ekraned_"+metal+"_wire",new String[]{"ekran","ekran","ekran","rubber","rubber","rubber",metal+"_wire",metal+"_wire",metal+"_wire"});
        specs.put("third_uranium_reactor_casing",new String[]{"stainless_steel_plate","steel_plate","lead_ingot","steel_plate","minecraft:iron_bars","steel_plate","lead_ingot","steel_plate","stainless_steel_plate"});
        specs.put("third_uranium_reactor_control_panel",new String[]{"ekraned_copper_wire","third_uranium_reactor_casing","minecraft:air","motherboard","logic_module","motherboard","third_uranium_reactor_casing","ekraned_copper_wire","third_uranium_reactor_casing"});
        specs.put("third_uranium_reactor_fuel_sheath",new String[]{"stainless_steel_plate","zirconium_plate","stainless_steel_plate","zirconium_plate","minecraft:air","zirconium_plate","stainless_steel_plate","zirconium_plate","stainless_steel_plate"});
        specs.put("third_uranium_reactor_valve",new String[]{"ekraned_copper_wire","third_uranium_reactor_casing","third_uranium_reactor_casing","logic_module","fluid_module","stainless_steel_ingot","ekraned_copper_wire","third_uranium_reactor_casing","third_uranium_reactor_casing"});
        specs.put("telifon",new String[]{"thelyphonus_chitin","dosimeter","uv_meter","dust_meter","speedometer","solar_watch","motherboard","motherboard","energy_module"});
        for(var spec:specs.entrySet()) {
            var id=ResourceLocation.parse("gonzotech:"+spec.getKey());
            var holder=h.getLevel().getServer().getRecipeManager().getRecipes().stream().filter(r->r.id().location().equals(id)).findFirst().orElseThrow();
            var recipe=(CraftingRecipe)holder.value();
            var stacks=new ArrayList<ItemStack>();for(String i:spec.getValue())stacks.add(item(i));
            var input=CraftingInput.of(3,3,stacks);
            h.assertTrue(recipe.matches(input,h.getLevel()),"author recipe matches: "+id);
            var output=recipe.assemble(input,h.getLevel().registryAccess());
            h.assertTrue(output.is(item(spec.getKey()).getItem())&&output.getCount()==(spec.getKey().endsWith("_casing")?8:1),"approved output: "+id);
            h.assertTrue(Integer.valueOf(3).equals(Phase3Events.requiredTierFor(output.getItem())),"physical III gate: "+id);
            h.assertTrue(TierThreeCrafting.recipeIds().contains(id.toString()),"III book list: "+id);
            if(spec.getKey().equals("telifon")) {
                Collections.reverse(stacks);
                h.assertTrue(recipe.matches(CraftingInput.of(3,3,stacks),h.getLevel()),"instrument is shapeless");
                stacks.replaceAll(s->s.is(ModItems.THELYPHONUS_CHITIN.get())?new ItemStack(ModItems.TELIFON.get()):s);
                h.assertTrue(!recipe.matches(CraftingInput.of(3,3,stacks),h.getLevel()),"instrument cannot substitute for chitin");
            }
        }
        h.succeed();
    }
}
