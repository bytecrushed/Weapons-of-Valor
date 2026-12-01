package com.bycrushed.weaponsofvalor.client.model;

import com.bycrushed.weaponsofvalor.WeaponsofValor;
import com.bycrushed.weaponsofvalor.item.ModArmorItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ModArmorModel<T extends ModArmorItem> extends GeoModel<T> {
    private final String modelPath;
    private final String texturePath;

    public ModArmorModel(String modelPath, String texturePath) {
        this.modelPath = modelPath;
        this.texturePath = texturePath;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, this.modelPath);
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return ResourceLocation.fromNamespaceAndPath(WeaponsofValor.MODID, this.texturePath);
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return null;
    }
}
