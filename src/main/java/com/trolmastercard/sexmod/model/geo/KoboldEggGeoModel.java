package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.KoboldEggEntity;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class KoboldEggGeoModel extends AnimatedGeoModel<KoboldEggEntity> {
   public ResourceLocation getModelLocation(KoboldEggEntity koboldEggEntity) {
      return new ResourceLocation("sexmod", "geo/kobold/koboldegg.geo.json");
   }

   public ResourceLocation getTextureLocation(KoboldEggEntity koboldEggEntity) {
      return new ResourceLocation("sexmod", "textures/entity/kobold/koboldegg.png");
   }

   public ResourceLocation getAnimationFileLocation(KoboldEggEntity koboldEggEntity) {
      return new ResourceLocation("sexmod", "animations/kobold/egg.animation.json");
   }
}
