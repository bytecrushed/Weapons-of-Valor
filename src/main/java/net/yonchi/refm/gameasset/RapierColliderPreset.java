package net.yonchi.refm.gameasset;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.minecraft.resources.ResourceLocation;
import yesman.epicfight.api.collider.Collider;
import yesman.epicfight.api.collider.MultiOBBCollider;

public class RapierColliderPreset {
   private static final BiMap<ResourceLocation, Collider> PRESETS = HashBiMap.create();
   public static final Collider RAPIER = registerCollider(
      ResourceLocation.fromNamespaceAndPath("weaponsofvalor", "rapier"), new MultiOBBCollider(3, 0.42, 0.42, 1.16, 0.0, 0.1, -1.0)
   );
   public static final Collider RAPIER_DASH = registerCollider(
      ResourceLocation.fromNamespaceAndPath("weaponsofvalor", "rapier_dash"), new MultiOBBCollider(3, 0.86, 0.52, 1.2, 0.0, 0.1, -1.0)
   );
   public static final Collider KICK = registerCollider(
      ResourceLocation.fromNamespaceAndPath("weaponsofvalor", "kick"), new MultiOBBCollider(3, 0.66, 0.66, 0.66, 0.0, 0.33, -0.99)
   );
   public static final Collider SCREAM = registerCollider(
      ResourceLocation.fromNamespaceAndPath("weaponsofvalor", "scream"), new MultiOBBCollider(3, 6.0, 3.0, 6.0, 0.0, 3.0, 0.0)
   );

   public static Collider registerCollider(ResourceLocation rl, Collider collider) {
      if (PRESETS.containsKey(rl)) {
         throw new IllegalStateException("Collider named " + rl + " already registered.");
      } else {
         PRESETS.put(rl, collider);
         return collider;
      }
   }
}
