package com.taikori.villager2xluck.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradeOffers;
import net.minecraft.village.VillagerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin {

    @Shadow public abstract VillagerData getVillagerData();

    @Unique
    private boolean villager2x_rerolling = false;

    @Unique
    private static final Set<RegistryKey<Enchantment>> RARE_ENCHANTS = Set.of(
            Enchantments.SHARPNESS,
            Enchantments.MENDING,
            Enchantments.UNBREAKING,
            Enchantments.PROTECTION,
            Enchantments.LOOTING,
            Enchantments.FORTUNE,
            Enchantments.EFFICIENCY,
            Enchantments.SILK_TOUCH,
            Enchantments.FEATHER_FALLING,
            Enchantments.POWER,
            Enchantments.INFINITY,
            Enchantments.FIRE_ASPECT,
            Enchantments.SWEEPING_EDGE,
            Enchantments.THORNS,
            Enchantments.DEPTH_STRIDER,
            Enchantments.FROST_WALKER,
            Enchantments.SOUL_SPEED,
            Enchantments.SWIFT_SNEAK,
            Enchantments.WIND_BURST,
            Enchantments.DENSITY,
            Enchantments.BREACH
    );

    @Inject(method = "fillRecipes", at = @At("RETURN"))
    private void onFillRecipes2XLuck(CallbackInfo ci) {
        if (villager2x_rerolling) return;

        VillagerEntity villager = (VillagerEntity) (Object) this;
        TradeOfferList offers = villager.getOffers();
        if (offers == null || offers.isEmpty()) return;

        if (hasRareOrHighLevelTrade(offers)) {
            return;
        }

        VillagerData data = this.getVillagerData();
        Int2ObjectMap<TradeOffers.Factory[]> professionTrades = TradeOffers.PROFESSION_TO_LEVELED_TRADE.get(data.getProfession());
        if (professionTrades == null) return;

        TradeOffers.Factory[] factories = professionTrades.get(data.getLevel());
        if (factories == null || factories.length == 0) return;

        int toRemove = Math.min(2, offers.size());
        for (int i = 0; i < toRemove; i++) {
            offers.remove(offers.size() - 1);
        }

        villager2x_rerolling = true;
        try {
            villager.fillRecipes();
        } finally {
            villager2x_rerolling = false;
        }
    }

    @Unique
    private boolean hasRareOrHighLevelTrade(TradeOfferList offers) {
        int start = Math.max(0, offers.size() - 2);
        for (int i = start; i < offers.size(); i++) {
            TradeOffer offer = offers.get(i);
            ItemStack sellItem = offer.getSellItem();

            ItemEnchantmentsComponent storedEnchants = sellItem.get(DataComponentTypes.STORED_ENCHANTMENTS);
            if (storedEnchants != null && isValuableEnchantSet(storedEnchants)) {
                return true;
            }

            ItemEnchantmentsComponent itemEnchants = sellItem.get(DataComponentTypes.ENCHANTMENTS);
            if (itemEnchants != null && isValuableEnchantSet(itemEnchants)) {
                return true;
            }

            if (sellItem.isOf(Items.DIAMOND_SWORD)
                    || sellItem.isOf(Items.DIAMOND_AXE)
                    || sellItem.isOf(Items.DIAMOND_PICKAXE)
                    || sellItem.isOf(Items.DIAMOND_CHESTPLATE)
                    || sellItem.isOf(Items.NAME_TAG)
                    || sellItem.isOf(Items.BELL)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private boolean isValuableEnchantSet(ItemEnchantmentsComponent enchants) {
        for (RegistryEntry<Enchantment> entry : enchants.getEnchantments()) {
            int level = enchants.getLevel(entry);
            Enchantment enchant = entry.value();

            if (level >= enchant.getMaxLevel()) {
                return true;
            }
            boolean isRare = entry.getKey().map(RARE_ENCHANTS::contains).orElse(false);
            if (isRare && level >= 3) {
                return true;
            }
        }
        return false;
    }
}
