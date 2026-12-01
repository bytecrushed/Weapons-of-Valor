package net.yonchi.refm.registry;

import java.util.List;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.yonchi.refm.registry.entries.RapierAddonItems;
import net.yonchi.refm.registry.entries.RapierModCreativeTabs;
import net.yonchi.refm.registry.entries.RapierModItemPresets;
import net.yonchi.refm.registry.entries.RapierModMovesets;
import net.yonchi.refm.registry.entries.RapierSkills;
import net.yonchi.refm.registry.entries.RapierSounds;

public class RapierModRegistries {
   public static List<DeferredRegister<?>> REGISTRIES = List.of(
      RapierModItemPresets.REGISTRY,
      RapierModMovesets.REGISTRY,
      RapierSkills.REGISTRY,
      RapierSounds.REGISTRY
   );
}
