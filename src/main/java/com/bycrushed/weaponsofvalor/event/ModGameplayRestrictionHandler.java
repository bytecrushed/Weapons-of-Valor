package com.bycrushed.weaponsofvalor.event;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.bycrushed.weaponsofvalor.item.ModArmorItem;
import com.bycrushed.weaponsofvalor.item.ModItemFilter;
import com.bycrushed.weaponsofvalor.item.ModWeaponItem;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.ArrayList;
import java.util.List;

public class ModGameplayRestrictionHandler {
    private static final RandomSource RANDOM = RandomSource.create();

    public static class ModBusHandler {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
            try {
                event.getParentEntries().removeIf(ModItemFilter::isDisallowedOrRemoved);
                event.getSearchEntries().removeIf(ModItemFilter::isDisallowedOrRemoved);
            } catch (Throwable ignored) {}

            List<ItemStack> parent = new ArrayList<>(event.getParentEntries());
            for (ItemStack stack : parent) {
                if (ModItemFilter.isDisallowedOrRemoved(stack)) {
                    try {
                        event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    } catch (Throwable ignored) {}
                }
            }

            List<ItemStack> search = new ArrayList<>(event.getSearchEntries());
            for (ItemStack stack : search) {
                if (ModItemFilter.isDisallowedOrRemoved(stack)) {
                    try {
                        event.remove(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    } catch (Throwable ignored) {}
                }
            }

            if (CreativeModeTabs.COMBAT.equals(event.getTabKey())) {
                try {
                    event.getParentEntries().removeIf(stack -> ModItemFilter.VANILLA_AXES.contains(stack.getItem()));
                } catch (Throwable ignored) {}

                List<ItemStack> combatParent = new ArrayList<>(event.getParentEntries());
                for (ItemStack stack : combatParent) {
                    if (ModItemFilter.VANILLA_AXES.contains(stack.getItem())) {
                        try {
                            event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                        } catch (Throwable ignored) {}
                    }
                }
            }
        }
    }

    public static class GameBusHandler {
        @SubscribeEvent
        public static void onVillagerTrades(VillagerTradesEvent event) {
            event.getTrades().values().forEach(listings -> {
                listings.removeIf(listing -> {
                    try {
                        MerchantOffer offer = listing.getOffer(null, RANDOM);
                        if (offer != null) {
                            if (ModItemFilter.isDisallowedOrRemoved(offer.getResult())) return true;
                            if (ModItemFilter.isDisallowedOrRemoved(offer.getBaseCostA())) return true;
                            if (ModItemFilter.isDisallowedOrRemoved(offer.getCostB())) return true;
                        }
                    } catch (Throwable ignored) {}
                    return false;
                });
            });
        }

        @SubscribeEvent
        public static void onWandererTrades(WandererTradesEvent event) {
            event.getGenericTrades().removeIf(listing -> {
                try {
                    MerchantOffer offer = listing.getOffer(null, RANDOM);
                    if (offer != null && ModItemFilter.isDisallowedOrRemoved(offer.getResult())) {
                        return true;
                    }
                } catch (Throwable ignored) {}
                return false;
            });
            event.getRareTrades().removeIf(listing -> {
                try {
                    MerchantOffer offer = listing.getOffer(null, RANDOM);
                    if (offer != null && ModItemFilter.isDisallowedOrRemoved(offer.getResult())) {
                        return true;
                    }
                } catch (Throwable ignored) {}
                return false;
            });
        }

        @SubscribeEvent
        public static void onAnvilUpdate(AnvilUpdateEvent event) {
            ItemStack left = event.getLeft();
            ItemStack right = event.getRight();

            // Allow combining identical modded weapons or armors, but block enchanting
            if (left.getItem() instanceof ModWeaponItem || left.getItem() instanceof ModArmorItem) {
                if (left.getItem() == right.getItem() && ModLevellingHandler.canMerge(left, right)) {
                    int levelA = ModLevellingHandler.getLevel(left);
                    int levelB = ModLevellingHandler.getLevel(right);
                    ItemStack higher = (levelA >= levelB) ? left : right;
                    ItemStack result = higher.copy();
                    result.setCount(1);
                    int newLevel = Math.min(99, levelA == levelB ? levelA + 1 : Math.max(levelA, levelB));
                    ModLevellingHandler.setLevel(result, newLevel);

                    int maxDmg = result.getMaxDamage();
                    if (maxDmg > 0) {
                        int remA = left.getMaxDamage() - left.getDamageValue();
                        int remB = right.getMaxDamage() - right.getDamageValue();
                        int bonusRepair = (int) (maxDmg * 0.12);
                        int newRem = Math.min(maxDmg, remA + remB + bonusRepair);
                        result.setDamageValue(Math.max(0, maxDmg - newRem));
                    }

                    event.setOutput(result);
                    event.setCost(levelA == levelB ? Math.max(1, Math.min(30, levelA)) : 1);
                    return;
                }
                event.setCanceled(true);
                return;
            }

            // Block using disallowed weapon/armor enchanted books
            if (ModItemFilter.isDisallowedEnchantedBook(right)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onItemCrafted(net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent event) {
            ItemStack crafted = event.getCrafting();
            if (!crafted.isEmpty() && (crafted.is(net.minecraft.world.item.Items.END_CRYSTAL) || ModItemFilter.isDisallowedOrRemoved(crafted))) {
                crafted.setCount(0);
            }
        }

        @SubscribeEvent
        public static void onAttackEntity(AttackEntityEvent event) {
            ItemStack held = event.getEntity().getMainHandItem();
            if (ModItemFilter.isDisallowedOrRemoved(held)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
            ItemStack stack = event.getItemStack();
            if (ModItemFilter.isDisallowedOrRemoved(stack)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onItemPickup(net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre event) {
            if (ModItemFilter.isDisallowedOrRemoved(event.getItemEntity().getItem())) {
                event.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
                event.getItemEntity().discard();
            }
        }

        @SubscribeEvent
        public static void onFinalizeSpawn(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) {
            net.minecraft.world.entity.Mob mob = event.getEntity();
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                ItemStack equipped = mob.getItemBySlot(slot);
                if (ModItemFilter.isDisallowedOrRemoved(equipped)) {
                    mob.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }
    }
}
