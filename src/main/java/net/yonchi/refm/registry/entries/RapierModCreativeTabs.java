package net.yonchi.refm.registry.entries;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RapierModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "refm");
   public static final Supplier<CreativeModeTab> RAPIERS_TAB = REGISTRY.register(
      "rapiers_tab",
      () -> CreativeModeTab.builder()
            .icon(() -> new ItemStack((ItemLike)RapierAddonItems.IRON_RAPIER.get()))
            .title(Component.translatable("creativetab.rapiers_tab"))
            .displayItems((itemDisplayParameters, output) -> {
               output.accept((ItemLike)RapierAddonItems.IRON_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.GOLDEN_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.DIAMOND_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.NETHERITE_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.ENDERITE_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.WITHERITE_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.OCEANITE_RAPIER.get());
               output.accept((ItemLike)RapierAddonItems.END_UPGRADE.get());
               output.accept((ItemLike)RapierAddonItems.WITHER_UPGRADE.get());
               output.accept((ItemLike)RapierAddonItems.OCEAN_UPGRADE.get());
            })
            .build()
   );

   private RapierModCreativeTabs() {
   }

   public static void register(IEventBus eventBus) {
      REGISTRY.register(eventBus);
   }
}
