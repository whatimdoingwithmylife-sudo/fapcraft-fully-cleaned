package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class KoboldEggItemGeoModel extends AnimatedGeoModel<ItemKoboldEgg> {
   public ResourceLocation getModelLocation(ItemKoboldEgg itemKoboldEgg) {
      return new ResourceLocation("sexmod", "geo/kobold/koboldegg.geo.json");
   }

   public ResourceLocation getTextureLocation(ItemKoboldEgg itemKoboldEgg) {
      return new ResourceLocation("sexmod", "textures/entity/kobold/koboldegg.png");
   }

   public ResourceLocation getAnimationFileLocation(ItemKoboldEgg itemKoboldEgg) {
      return new ResourceLocation("sexmod", "animations/kobold/egg.animation.json");
   }
}
