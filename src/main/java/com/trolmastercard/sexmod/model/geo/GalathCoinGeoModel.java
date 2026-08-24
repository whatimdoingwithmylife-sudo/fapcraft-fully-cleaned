package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.item.ItemGalathCoin;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class GalathCoinGeoModel extends AnimatedGeoModel<ItemGalathCoin> {
   public ResourceLocation getModelLocation(ItemGalathCoin itemGalathCoin) {
      return new ResourceLocation("sexmod", "geo/galath/galath_coin.geo.json");
   }

   public ResourceLocation getTextureLocation(ItemGalathCoin itemGalathCoin) {
      return new ResourceLocation("sexmod", "textures/items/galath_coin/galath_coin.png");
   }

   public ResourceLocation getAnimationFileLocation(ItemGalathCoin itemGalathCoin) {
      return new ResourceLocation("sexmod", "animations/galath/galath_coin.animation.json");
   }
}
