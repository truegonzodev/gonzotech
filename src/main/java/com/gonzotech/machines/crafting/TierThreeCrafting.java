package com.gonzotech.machines.crafting;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.chalkboard.progress.ModAttachments;
import com.gonzotech.chalkboard.progress.PlayerChalkboardProgress;
import com.gonzotech.core.registry.ModItems;
import com.gonzotech.machines.registry.ModMachines;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Рецепты «Открытия 3» (Эпоха III) и их прогрессия — по образцу {@link TierTwoCrafting}.
 *
 * <p>Файлы рецептов — обычные ванильные shaped-рецепты; здесь два per-player правила,
 * которых рецепт-данные не умеют:</p>
 * <ul>
 *   <li>все рецепты текущего пакета выдаются в книгу только после активации «Открытия 3»
 *       ({@code PlayerChalkboardProgress.isRecipeTierUnlocked(3)});</li>
 *   <li>до открытия 3 только машины и двери расходуют ингредиенты и
 *       подменяются на {@code botched_mechanism}. Компоненты и корпуса физически
 *       крафтятся до открытия 3 без подмены результата.</li>
 * </ul>
 *
 * <p>Быстрый крафт (Shift-клик) закрыт отдельно — {@code CraftingMenuMixin} берёт тир из
 * {@code Phase3Events.requiredTierFor}, который теперь знает и про третий тир.</p>
 *
 * <p>Состав тира (28.09.2026): три тяжёлые двери, линия брожения/разлива
 * (чан, сусловарочный котёл, дистиллятор, ректификатор, змеевиковый конденсатор,
 * разливной кран), наполнитель, химический завод, фильтр и очиститель воздуха,
 * дозиметр, УФ-радиометр, пылемер, канистра (два рецепта) и литографическая
 * линия (лампа, заготовка/фоторезист/основа/суп-набор, резиновый блок, фабрика).</p>
 */
@EventBusSubscriber(modid = GonzoTechMod.MOD_ID)
public final class TierThreeCrafting {

    /** Рецепты «Открытия 3» (показ в книге — по тиру, крафт — по тиру). */
    private static final List<String> RECIPE_IDS = List.of(
        // CRAFT359: mining infrastructure and finite III storage.
        "gonzotech:plotnick",
        "gonzotech:geophone",
        "gonzotech:seismic_source",
        "gonzotech:miner_drill",
        "gonzotech:work_block",
        "gonzotech:memory_card",
        "gonzotech:bore_pipe",
        "gonzotech:third_battery",
        "gonzotech:third_accumulator",
        "gonzotech:third_uranium_reactor_valve",
        "gonzotech:third_uranium_reactor_fuel_sheath",
        "gonzotech:ekran",
        "gonzotech:third_uranium_reactor_control_panel",
        "gonzotech:third_uranium_reactor_casing",
        "gonzotech:ekraned_copper_wire",
        "gonzotech:ekraned_gold_wire",
        "gonzotech:ekraned_silver_wire",
        "gonzotech:ekraned_aluminum_wire",
        "gonzotech:telifon",
        // Компоненты и корпуса: видны после открытия 3, но физически крафтятся всегда.
        "gonzotech:energy_module_redstone",
        "gonzotech:energy_module_aluminum",
        "gonzotech:energy_module_gold",
        "gonzotech:energy_module_silver",
        "gonzotech:motor_copper",
        "gonzotech:motor_aluminum",
        "gonzotech:motor_silver",
        "gonzotech:motor_gold",
        "gonzotech:logic_module",
        "gonzotech:transistor",
        "gonzotech:fluid_module",
        "gonzotech:sheathing",
        "gonzotech:aluminum_housing",
        // Машины и двери текущей Эпохи III.
        "gonzotech:third_heavy_door_lead",
        "gonzotech:third_heavy_door_tungsten",
        "gonzotech:third_hermetic_door",
        "gonzotech:third_fermentation_vat",
        "gonzotech:third_wort_kettle",
        "gonzotech:third_distiller",
        "gonzotech:third_rectifier",
        "gonzotech:third_snaketype_condenser",
        "gonzotech:third_filler",
        "gonzotech:third_chemical_plant",
        "gonzotech:third_dispensing_tap",
        // ПЦФСОЗ (0.3.109, автор): крафт — полный гейт «Открытия 3».
        "gonzotech:third_pcfsoz",
        // Измельчитель II (0.3.253, автор): крафт-гейт и рецепт — Открытие 3.
        "gonzotech:third_grinder",
        // Материнская плата (0.3.254, автор): фулл-гейт Открытия 3.
        "gonzotech:motherboard",
        // Экранированная семья (0.3.110, автор): фулл-гейт «Открытия 3».
        "gonzotech:third_wire",
        "gonzotech:third_heat_pipe",
        "gonzotech:third_universal_fluid_pipe",
        "gonzotech:third_item_pipe",
        "gonzotech:third_wire_node",
        "gonzotech:third_heat_node",
        "gonzotech:third_universal_fluid_node",
        "gonzotech:third_item_node",
        "gonzotech:third_universal_node",
        "gonzotech:third_lead_piston",
        "gonzotech:third_sticky_lead_piston",
        "gonzotech:third_lead_chest",
        // Приборы и оборудование чистой комнаты/канистра (автор 27.09.2026):
        // полный гейт — и выдача книги, и подмена крафта до «Открытия 3».
        "gonzotech:third_air_filter",
        "gonzotech:third_air_cleaner",
        "gonzotech:dosimeter",
        "gonzotech:uv_meter",
        "gonzotech:dust_meter",
        "gonzotech:canister",
        "gonzotech:canister_from_stainless_steel",
        // Литографическая линия (автор 28.09.2026): полный гейт «Открытия 3».
        // Лампа — первичный провод серебро; альтернативы золото/медь/алюминий.
        "gonzotech:uv_lamp",
        "gonzotech:uv_lamp_from_gold_wire",
        "gonzotech:uv_lamp_from_copper_wire",
        "gonzotech:uv_lamp_from_aluminum_wire",
        "gonzotech:chip_blank",
        "gonzotech:photoresist",
        "gonzotech:chip_blanky",
        // Суп-набор — первичный провод медь; альтернативы золото/серебро.
        "gonzotech:chip_soup",
        "gonzotech:chip_soup_from_gold_wire",
        "gonzotech:chip_soup_from_silver_wire",
        "gonzotech:rubber_block",
        // Фабрика — первичный провод алюминий; альтернативы золото/серебро/медь.
        "gonzotech:third_silicon_factory",
        "gonzotech:third_silicon_factory_from_gold_wire",
        "gonzotech:third_silicon_factory_from_silver_wire",
        "gonzotech:third_silicon_factory_from_copper_wire"
    );

    /** Одна выдача книги на сессию (не каждый тик). Сбрасывается на выходе игрока. */
    private static final Set<UUID> BOOK_GRANTED = ConcurrentHashMap.newKeySet();

    /** Read-only recipe-book policy, shared with diagnostics (not the physical craft gate). */
    public static List<String> recipeIds() { return RECIPE_IDS; }

    private TierThreeCrafting() {
    }

    /** Выдать рецепты книги, когда «Открытие 3» активировано. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        PlayerChalkboardProgress progress = serverPlayer.getData(ModAttachments.CHALKBOARD_PROGRESS);
        if (!progress.isRecipeTierUnlocked(3) || !BOOK_GRANTED.add(serverPlayer.getUUID())) return;

        List<ResourceKey<Recipe<?>>> keys = RECIPE_IDS.stream()
            .map(id -> ResourceKey.<Recipe<?>>create(Registries.RECIPE, ResourceLocation.parse(id)))
            .toList();
        serverPlayer.awardRecipesByKey(keys);
    }

    /** Разрешить повторную выдачу после переподключения. */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        BOOK_GRANTED.remove(event.getEntity().getUUID());
    }

    /**
     * Крафт до «Открытия 3» расходует обычные ингредиенты, но каждый результат заменяется
     * «заплетённым механизмом» — как у тиров 1 и 2.
     */
    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack crafted = event.getCrafting();
        if (crafted.isEmpty() || !isGatedOutput(crafted.getItem())) return;

        PlayerChalkboardProgress progress = player.getData(ModAttachments.CHALKBOARD_PROGRESS);
        // «И»: тир 3 + дополнительные условия предмета (сейчас таких нет).
        if (progress.isRecipeTierUnlocked(3)
                && com.gonzotech.core.event.Phase3Events.extraGateMet(player, crafted.getItem())) return;

        int count = crafted.getCount();
        crafted.setCount(0);
        // Ветка PICKUP «тот же предмет на курсоре»: ванила увеличивает курсор ДО события.
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && carried.is(crafted.getItem())) {
            carried.shrink(count);
        }
        com.gonzotech.core.event.Phase3Events.grantBotchedMechanism(player, count);
    }

    /** true, если предмет — «закрытый» вывод «Открытия 3» (гейт тира 3). */
    public static boolean isGatedOutput(Item item) {
        if (item == ModItems.EKRAN.get()
            || item == ModItems.EKRANED_COPPER_WIRE.get()
            || item == ModItems.EKRANED_GOLD_WIRE.get()
            || item == ModItems.EKRANED_SILVER_WIRE.get()
            || item == ModItems.EKRANED_ALUMINUM_WIRE.get()
            || item == ModItems.TELIFON.get()
            || item == ModMachines.THIRD_URANIUM_REACTOR_CASING_ITEM.get()
            || item == ModMachines.THIRD_URANIUM_REACTOR_CONTROL_PANEL_ITEM.get()
            || item == ModMachines.THIRD_URANIUM_REACTOR_FUEL_SHEATH_ITEM.get()
            || item == ModMachines.THIRD_URANIUM_REACTOR_VALVE_ITEM.get()) return true;
        // CRAFT359: physical III gate includes all new mining components and storage.
        if (item == ModMachines.PLOTNICK_ITEM.get()
            || item == ModMachines.GEOPHONE_ITEM.get()
            || item == ModMachines.SEISMIC_SOURCE_ITEM.get()
            || item == ModMachines.MINER_DRILL_ITEM.get()
            || item == ModMachines.WORK_BLOCK_ITEM.get()
            || item == ModMachines.MEMORY_CARD.get()
            || item == ModMachines.BORE_PIPE_ITEM.get()) return true;
        if (item == ModMachines.THIRD_ACCUMULATOR_ITEM.get() || item == ModMachines.THIRD_BATTERY_ITEM.get()) return true;
        return item == ModItems.THIRD_HEAVY_DOOR_LEAD_ITEM.get()
            || item == ModItems.THIRD_HEAVY_DOOR_TUNGSTEN_ITEM.get()
            || item == ModItems.THIRD_HERMETIC_DOOR_ITEM.get()
        || item == ModItems.AIR_CLEANER_ITEM.get()
        || item == ModItems.AIR_FILTER_ITEM.get()
        // Приборы (автор 27.09.2026): дозиметр, УФ-радиометр, пылемер и канистра —
        // полный гейт «Открытия 3»; спидометр гейтится вторым тиром (TierTwoCrafting).
        || item == ModItems.DOSIMETER.get()
        || item == ModItems.UV_METER.get()
        || item == ModItems.DUST_METER.get()
        || item == ModItems.CANISTER.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_FERMENTATION_VAT_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_WORT_KETTLE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_DISTILLER_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_RECTIFIER_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_SNAKETYPE_CONDENSER_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_FILLER_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_CHEMICAL_PLANT_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_DISPENSING_TAP_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_GRINDER_ITEM.get()
        || item == ModItems.MOTHERBOARD.get()
        // Литография (автор 28.09.2026): вся цепочка — полный гейт «Открытия 3».
        // Чипы chip_1/2/3 пока без JSON-рецептов (их выдаст машина литографии) —
        // крафт-гейт уже стоит, в книгу рецептов они попадут вместе с рецептами машины.
        || item == ModItems.UV_LAMP.get()
        || item == ModItems.CHIP_BLANK.get()
        || item == ModItems.PHOTORESIST.get()
        || item == ModItems.CHIP_BLANKY.get()
        || item == ModItems.CHIP_SOUP.get()
        || item == ModItems.CHIP_1.get()
        || item == ModItems.CHIP_2.get()
        || item == ModItems.CHIP_3.get()
        || item == ModItems.RUBBER_BLOCK_ITEM.get()
        || item == ModItems.THIRD_SILICON_FACTORY.get()
        // ПЦФСОЗ (0.3.109) и экранированная семья + поршни + ящик (0.3.110/0.3.111):
        // полный гейт «Открытия 3» — и ботч, и строка гейта, и Shift-крафт
        // (автор, раунд 12: у 12 новых предметов крафт И рецепт — по Открытию 3).
        || item == com.gonzotech.machines.registry.ModMachines.PCFSOZ_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_WIRE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_HEAT_PIPE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_FLUID_PIPE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_ITEM_PIPE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_WIRE_NODE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_HEAT_NODE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_FLUID_NODE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_ITEM_NODE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_UNIVERSAL_NODE_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_LEAD_PISTON_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_STICKY_LEAD_PISTON_ITEM.get()
        || item == com.gonzotech.machines.registry.ModMachines.THIRD_LEAD_CHEST_ITEM.get();
    }
}
