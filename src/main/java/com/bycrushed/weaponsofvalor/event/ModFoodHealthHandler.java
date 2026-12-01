package com.bycrushed.weaponsofvalor.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ModFoodHealthHandler {

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        try {
            event.getServer().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, event.getServer());
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        try {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                serverLevel.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, serverLevel.getServer());
            }
        } catch (Throwable ignored) {}
    }

    private static final java.util.Map<java.util.UUID, FoodRegen> ACTIVE_FOOD_HEALS = new java.util.concurrent.ConcurrentHashMap<>();

    private static class FoodRegen {
        float remainingHeal;
        int remainingTicks;

        FoodRegen(float remainingHeal, int remainingTicks) {
            this.remainingHeal = remainingHeal;
            this.remainingTicks = remainingTicks;
        }
    }

    public static void addFoodHealing(Player player, float amount) {
        if (player.level().isClientSide || amount <= 0) {
            return;
        }
        ACTIVE_FOOD_HEALS.compute(player.getUUID(), (uuid, current) -> {
            if (current == null) {
                return new FoodRegen(amount, 60);
            } else {
                current.remainingHeal += amount;
                current.remainingTicks = 60;
                return current;
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        try {
            Player player = event.getEntity();
            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, serverLevel.getServer());
            }
            FoodData foodData = player.getFoodData();
            foodData.setFoodLevel(20);
            foodData.setSaturation(0.0f);
            foodData.setExhaustion(0.0f);

            ModSprintSpeedHandler.resetBaseSpeed(player);
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        ACTIVE_FOOD_HEALS.remove(event.getEntity().getUUID());
        ModSprintSpeedHandler.resetBaseSpeed(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE_FOOD_HEALS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        FoodData foodData = player.getFoodData();
        if (foodData.getFoodLevel() < 20) {
            foodData.setFoodLevel(20);
        }
        foodData.setSaturation(0.0f);
        foodData.setExhaustion(0.0f);

        if (!player.level().isClientSide) {
            FoodRegen regen = ACTIVE_FOOD_HEALS.get(player.getUUID());
            if (regen != null) {
                if (player.isDeadOrDying() || player.getHealth() >= player.getMaxHealth() || regen.remainingTicks <= 0) {
                    ACTIVE_FOOD_HEALS.remove(player.getUUID());
                } else {
                    float step = regen.remainingHeal / regen.remainingTicks;
                    player.heal(step);
                    regen.remainingHeal -= step;
                    regen.remainingTicks--;
                    if (regen.remainingTicks <= 0 || regen.remainingHeal <= 0) {
                        ACTIVE_FOOD_HEALS.remove(player.getUUID());
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.isUsingItem()) {
            return;
        }

        ItemStack stack = event.getItemStack();
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            if (player.getHealth() < player.getMaxHealth() || food.canAlwaysEat()) {
                player.startUsingItem(event.getHand());
                event.setCancellationResult(InteractionResult.CONSUME);
                event.setCanceled(true);
            } else {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof CakeBlock) {
            Player player = event.getEntity();
            if (player.getHealth() < player.getMaxHealth()) {
                if (!level.isClientSide) {
                    player.awardStat(Stats.EAT_CAKE_SLICE);
                    addFoodHealing(player, 2.0f);
                    int bites = state.getValue(CakeBlock.BITES);
                    level.gameEvent(player, GameEvent.EAT, pos);
                    if (bites < 6) {
                        level.setBlock(pos, state.setValue(CakeBlock.BITES, bites + 1), 3);
                    } else {
                        level.removeBlock(pos, false);
                        level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
                    }
                    level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5f, level.random.nextFloat() * 0.1f + 0.9f);
                }
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            } else {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player player) {
            ItemStack stack = event.getItem();
            FoodProperties food = stack.get(DataComponents.FOOD);
            if (food != null) {
                int nutrition = food.nutrition();
                if (nutrition > 0 && !player.level().isClientSide) {
                    addFoodHealing(player, (float) nutrition);
                }
            }
        }
    }
}
