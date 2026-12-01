package com.gonzotech.core.entity;

import com.gonzotech.core.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import java.util.Optional;

/** Six permanent barter offers. Fish is worth more than wool/moss; no emeralds, tiers or demand. */
public final class OgCreeperTrades {
    public static final int USES = 9;
    private static final Item[] WOOL = {Items.WHITE_WOOL, Items.GRAY_WOOL, Items.BLACK_WOOL, Items.GREEN_WOOL, Items.LIME_WOOL};
    private static final Item[] OTHER = {Items.BONE_MEAL, Items.MOSS_BLOCK, Items.MOSS_CARPET,
            Items.WHITE_WOOL, Items.GRAY_WOOL, Items.BLACK_WOOL, Items.GREEN_WOOL, Items.LIME_WOOL,
            Items.WHITE_CARPET, Items.GRAY_CARPET, Items.BLACK_CARPET, Items.GREEN_CARPET, Items.LIME_CARPET,
            Items.FLINT_AND_STEEL};
    private OgCreeperTrades() {}

    public static void fill(MerchantOffers offers, RandomSource random) {
        // Six different sale categories out of seven; every NPC has its own fixed roll.
        int[] goods = {0, 1, 2, 3, 4, 5, 6};
        for (int i = 0; i < 6; i++) {
            int j = i + random.nextInt(goods.length - i);
            int swap = goods[i]; goods[i] = goods[j]; goods[j] = swap;
            offers.add(offer(goods[i], random));
        }
    }

    public static void upgradeCompost(MerchantOffers offers, RandomSource random) {
        for (int i=0;i<offers.size();i++) {
            var old=offers.get(i);
            if (!old.getResult().is(ModItems.CREEPER_COMPOST.get())) continue;
            var replacement=offer(4,random);
            for(int use=0;use<Math.min(USES,old.getUses());use++) replacement.increaseUses();
            offers.set(i,replacement);
        }
    }

    private static Item fish(RandomSource r) { return r.nextBoolean() ? Items.COD : Items.SALMON; }
    private static int between(RandomSource r, int lo, int hi) { return lo + r.nextInt(hi - lo + 1); }

    private static MerchantOffer offer(int kind, RandomSource r) {
        if (kind == 4) {
            return new MerchantOffer(new ItemCost(Items.MOSS_BLOCK, between(r, 40, 64)),
                    Optional.of(new ItemCost(fish(r), between(r, 10, 16))),
                    new ItemStack(ModItems.CREEPER_COMPOST.get()), USES, 0, 0.0F);
        }
        if (kind >= 5) {
            boolean demon = kind == 6;
            return new MerchantOffer(new ItemCost(fish(r), demon ? 64 : between(r, 32, 64)),
                    Optional.of(new ItemCost(WOOL[r.nextInt(WOOL.length)], demon ? 64 : between(r, 16, 32))),
                    new ItemStack(demon ? ModItems.DEMON_CORE.get() : ModItems.WEAPONS_PLUTONIUM.get()),
                    USES, 0, 0.0F);
        }
        Item sale;
        int count;
        int fishPrice;
        switch (kind) {
            case 0 -> { sale = Items.GUNPOWDER; fishPrice = between(r, 1, 16); count = Math.min(64, fishPrice * 4 + r.nextInt(3)); }
            case 1 -> { sale = ModItems.GUNPOWDER_BLOCK_ITEM.get(); count = between(r, 1, 7); fishPrice = (9 * count + 3) / 4; }
            case 2 -> { sale = ModItems.BABY_CREEPER.get(); count = 1; fishPrice = between(r, 16, 48); }
            case 3 -> { sale = ModItems.CREEPER_ROSE.get(); count = 1; fishPrice = between(r, 2, 8); }
            case 4 -> { sale = ModItems.CREEPER_COMPOST.get(); count = between(r, 1, 4); fishPrice = count * 2; }
            default -> throw new IllegalArgumentException("Unknown OG trade: " + kind);
        }
        Item payment = r.nextBoolean() ? fish(r) : OTHER[r.nextInt(OTHER.length)];
        if (payment == Items.FLINT_AND_STEEL) {
            // Unstackable payment can only occupy one item; expensive rewards retain their fish cost too.
            var igniter = new ItemCost(payment).withComponents(b -> b.expect(DataComponents.DAMAGE, 0));
            return new MerchantOffer(igniter, fishPrice > 4 ? Optional.of(new ItemCost(fish(r), fishPrice - 4)) : Optional.empty(),
                    new ItemStack(sale, count), USES, 0, 0.0F);
        }
        int price = payment == Items.COD || payment == Items.SALMON ? fishPrice : Math.min(64, fishPrice * 2);
        return new MerchantOffer(new ItemCost(payment, price), new ItemStack(sale, count), USES, 0, 0.0F);
    }
}
