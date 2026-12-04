package com.gonzotech.core.entity;

import com.gonzotech.core.registry.ModItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import java.util.*;

/** Authoritative inventory. Hand displays are copies, never a second storage location. */
public final class AltPocket {
    private final NonNullList<ItemStack> items = NonNullList.withSize(32, ItemStack.EMPTY);
    public static boolean alcohol(ItemStack s) {
        return s.is(ModItems.VODKA_BOTTLE.get()) || s.is(ModItems.BEER_MUG.get()) || s.is(ModItems.BEER_BUCKET.get());
    }
    public static boolean payment(ItemStack s) {
        if (alcohol(s) || s.is(Items.GLASS_BOTTLE)) return true;
        return (s.is(Items.POTION) || s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION))
            && !s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
    }
    private static class Pool { static final List<ItemStack> ITEMS = buildTrinkets(); }
    public static List<ItemStack> trinkets() { return Pool.ITEMS; }
    private static List<ItemStack> buildTrinkets() {
        var list = new ArrayList<ItemStack>();
        for (Item i : new Item[]{Items.NAUTILUS_SHELL,Items.PAPER,Items.SLIME_BALL,Items.REDSTONE,
            Items.EMERALD,Items.STICK,Items.POPPY,Items.DANDELION,Items.RED_TULIP,Items.ORANGE_TULIP,
            Items.WHITE_TULIP,Items.PINK_TULIP,Items.BONE_MEAL,Items.CHAIN,Items.CHAINMAIL_HELMET,
            Items.CHAINMAIL_CHESTPLATE,Items.CHAINMAIL_LEGGINGS,Items.CHAINMAIL_BOOTS,
            ModItems.STRANGE_WRITING.get(),Items.SPECTRAL_ARROW,Items.GLASS_BOTTLE,Items.GRAY_STAINED_GLASS,
            Items.CHERRY_SAPLING,Items.CACTUS,Items.WOODEN_HOE}) list.add(new ItemStack(i));
        list.add(new ItemStack(BuiltInRegistries.ITEM.getValue(ResourceLocation.parse("gonzotech:raw_iodine"))));
        list.add(PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.MUNDANE));
        return List.copyOf(list);
    }
    public static void seed(AltPocket pocket, RandomSource random) {
        var choices=new ArrayList<>(trinkets());
        int types=4+random.nextInt(3);
        // One independent 1-in-6 roll per resident, part of the same 4..6 types.
        choices.removeIf(stack -> stack.is(ModItems.STRANGE_WRITING.get()));
        boolean sketch=random.nextInt(6)==0;
        if(sketch)pocket.addOne(new ItemStack(ModItems.STRANGE_WRITING.get()));
        for(int t=sketch?1:0;t<types;t++) {
            int total=choices.stream().mapToInt(AltPocket::weight).sum(),pick=random.nextInt(total),index=0;
            while(pick>=weight(choices.get(index)))pick-=weight(choices.get(index++));
            ItemStack item=choices.remove(index);
            int count=item.is(ModItems.STRANGE_WRITING.get())?1:1+random.nextInt(5);
            for(int i=0;i<count;i++) if(!pocket.addOne(item))throw new IllegalStateException("Initial ALT pocket too small");
        }
    }
    private static int weight(ItemStack s) {
        if(s.is(Items.NAUTILUS_SHELL) || s.is(Items.EMERALD) || s.is(Items.CHAINMAIL_HELMET)
            || s.is(Items.CHAINMAIL_CHESTPLATE) || s.is(Items.CHAINMAIL_LEGGINGS) || s.is(Items.CHAINMAIL_BOOTS))return 3;
        if(s.is(Items.SPECTRAL_ARROW))return 5;
        return 10;
    }
    public static boolean trinket(ItemStack stack) {
        if (alcohol(stack)) return false;
        for (var item : trinkets()) if (ItemStack.isSameItemSameComponents(item, stack)) return true;
        return false;
    }
    public boolean canAdd(ItemStack s) {
        for (var item:items) if (item.isEmpty() || (ItemStack.isSameItemSameComponents(item,s) && item.getCount()<item.getMaxStackSize())) return true;
        return false;
    }
    public boolean addOne(ItemStack s) {
        if (s.isEmpty()) return false;
        for (var item:items) if (!item.isEmpty() && ItemStack.isSameItemSameComponents(item,s) && item.getCount()<item.getMaxStackSize()) { item.grow(1); return true; }
        for(int i=0;i<items.size();i++) if(items.get(i).isEmpty()) {items.set(i,s.copyWithCount(1));return true;}
        return false;
    }
    public int find(boolean drink, RandomSource random) {
        int selected=-1,n=0;
        for(int i=0;i<items.size();i++) if(!items.get(i).isEmpty() && (drink?alcohol(items.get(i)):trinket(items.get(i))))
            if(random.nextInt(++n)==0) selected=i;
        return selected;
    }
    public ItemStack take(int slot) { return slot<0 ? ItemStack.EMPTY : items.get(slot).split(1); }
    public void save(CompoundTag tag, HolderLookup.Provider registry) { ContainerHelper.saveAllItems(tag,items,registry); }
    public void load(CompoundTag tag, HolderLookup.Provider registry) { items.clear(); ContainerHelper.loadAllItems(tag,items,registry); }
    public List<ItemStack> drain() { var copy=items.stream().filter(s->!s.isEmpty()).map(ItemStack::copy).toList();items.clear();return copy; }
    public int count() { return items.stream().mapToInt(ItemStack::getCount).sum(); }
}
