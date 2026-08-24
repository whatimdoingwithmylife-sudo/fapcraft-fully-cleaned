package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import javax.annotation.Nullable;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class CustomModelGeoModel extends AnimatedGeoModel<CustomModelEntity> {
   public ResourceLocation getModelLocation(CustomModelEntity customModelEntity) {
      if (customModelEntity.hasDirectBone) {
         return new ResourceLocation("sexmod", "geo/cross.geo.json");
      }

      return CustomModelManager.getGeoModelLocation(customModelEntity.getModelName());
   }

   public ResourceLocation getTextureLocation(CustomModelEntity customModelEntity) {
      if (customModelEntity.hasDirectBone) {
         return new ResourceLocation("sexmod", "textures/cross.png");
      }

      return CustomModelManager.getTextureLocation(customModelEntity.getModelName());
   }

   public ResourceLocation getAnimationFileLocation(CustomModelEntity customModelEntity) {
      return new ResourceLocation("sexmod", "animations/slime/slime.animation.json");
   }

   public void setLivingAnimations(CustomModelEntity customModelEntity, Integer integer, @Nullable AnimationEvent animationEvent) {
   }

}
