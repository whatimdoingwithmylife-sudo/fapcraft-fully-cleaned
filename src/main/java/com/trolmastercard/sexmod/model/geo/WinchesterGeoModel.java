package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.item.ItemWinchester;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class WinchesterGeoModel extends AnimatedGeoModel<ItemWinchester> {
   public ResourceLocation getModelLocation(ItemWinchester itemWinchester) {
      return new ResourceLocation("sexmod", "geo/west/winchester.geo.json");
   }

   public ResourceLocation getTextureLocation(ItemWinchester itemWinchester) {
      return new ResourceLocation("sexmod", "textures/items/winchester/winchester.png");
   }

   public ResourceLocation getAnimationFileLocation(ItemWinchester itemWinchester) {
      return new ResourceLocation("sexmod", "animations/west/winchester.animation.json");
   }
}
