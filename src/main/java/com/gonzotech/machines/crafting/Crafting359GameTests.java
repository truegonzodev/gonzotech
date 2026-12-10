package com.gonzotech.machines.crafting;

import com.gonzotech.core.event.Phase3Events;
import com.gonzotech.machines.item.ThirdBatteryItem;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("gonzotech")
@PrefixGameTestTemplate(false)
public final class Crafting359GameTests {
    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id.contains(":") ? id : "gonzotech:" + id)));
    }

    @GameTest(template="radiation_empty")
    public static void miningAndStorageRecipesResolveInServerAndGate(GameTestHelper h) {
        var specs = new LinkedHashMap<String,String[]>();
        specs.put("plotnick", new String[]{"steel_plate","motherboard","steel_plate","stainless_steel_plate","electric_motor","stainless_steel_plate","steel_plate","aluminum_plate","steel_plate"});
        specs.put("geophone", new String[]{"steel_plate","minecraft:quartz","steel_plate","copper_wire","coil","copper_wire","minecraft:air","stainless_steel_plate","minecraft:air"});
        specs.put("seismic_source", new String[]{"steel_plate","minecraft:piston","steel_plate","stainless_steel_plate","energy_module","stainless_steel_plate","minecraft:air","electric_motor","minecraft:air"});
        specs.put("miner_drill", new String[]{"steel_plate","electric_motor","steel_plate","minecraft:air","stainless_steel_plate","minecraft:air","minecraft:diamond","bore_pipe","minecraft:diamond"});
        specs.put("work_block", new String[]{"minecraft:air","aluminum_plate","second_wire_node","steel_plate","energy_module","steel_plate","minecraft:air","minecraft:air","minecraft:air"});
        specs.put("memory_card", new String[]{"minecraft:air","rubber","minecraft:air","chip_1","chip_3","chip_1","minecraft:air","celluloid","minecraft:air"});
        specs.put("bore_pipe", new String[]{"steel_plate","minecraft:air","steel_plate","steel_plate","minecraft:air","steel_plate","steel_plate","minecraft:air","steel_plate"});
        specs.put("third_battery", new String[]{"nickel_plate","rubber","nickel_plate","energy_module","sulfuric_acid_bucket","energy_module","celluloid","graphite","celluloid"});
        specs.put("third_accumulator", new String[]{"steel_plate","energy_module","steel_plate","inductive_module","third_battery","inductive_module","steel_plate","motherboard","steel_plate"});
        var manager = h.getLevel().getServer().getRecipeManager();
        for (var spec : specs.entrySet()) {
            var id = ResourceLocation.parse("gonzotech:" + spec.getKey());
            var holder = manager.getRecipes().stream().filter(r -> r.id().location().equals(id)).findFirst().orElseThrow();
            var recipe = (CraftingRecipe) holder.value();
            var stacks = new ArrayList<ItemStack>();
            for (String ingredient : spec.getValue()) stacks.add(item(ingredient));
            var input = CraftingInput.of(3, 3, stacks);
            h.assertTrue(recipe.matches(input, h.getLevel()), "loaded recipe matches survival inputs: " + id);
            var selected = manager.getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).orElseThrow();
            h.assertTrue(selected.id().location().equals(id), "no competing recipe steals grid: " + id);
            var result = recipe.assemble(input, h.getLevel().registryAccess());
            h.assertTrue(result.is(item(spec.getKey()).getItem()) && result.getCount() == (spec.getKey().equals("bore_pipe") ? 8 : 1), "result/count: " + id);
            h.assertTrue(Integer.valueOf(3).equals(Phase3Events.requiredTierFor(result.getItem())), "physical and shift gate III: " + id);
            h.assertTrue(TierThreeCrafting.recipeIds().contains(id.toString()), "book gate III: " + id);
            if (spec.getKey().equals("third_battery")) {
                var remains = recipe.getRemainingItems(input);
                h.assertTrue(remains.get(4).is(Items.BUCKET) && remains.get(4).getCount() == 1, "electrolyte leaves one empty bucket");
                h.assertTrue(ThirdBatteryItem.storedMilli(result) == 0, "crafting does not create free charge");
                stacks.set(4, item("minecraft:water_bucket"));
                h.assertTrue(!recipe.matches(CraftingInput.of(3,3,stacks), h.getLevel()), "plain water cannot replace prepared electrolyte");
            }
        }
        h.succeed();
    }
}
