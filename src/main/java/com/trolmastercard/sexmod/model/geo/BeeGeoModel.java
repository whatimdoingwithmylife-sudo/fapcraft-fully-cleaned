package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

public class BeeGeoModel extends GirlGeoModel {
   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{new ResourceLocation("sexmod", "geo/bee/bee.geo.json"), new ResourceLocation("sexmod", "geo/bee/armored.geo.json")};
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/bee/bee.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/bee/bee.animation.json");
   }

   @Override
   public void setLivingAnimations(GirlEntity girlEntity, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(girlEntity, n, animationEvent);
      if (girlEntity.world instanceof DummyWorldClient) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone("chest");
      if (iBone == null) {
         return;
      }

      boolean chestAnimation = girlEntity.movementController.getCurrentAnimation() != null && girlEntity.movementController.getCurrentAnimation().animationName.contains("chest");
      iBone.setHidden(!chestAnimation);
   }

   @Override
   protected void applyHeadRotation(GirlEntity girlEntity, AnimationProcessor animationProcessor, AnimationEvent animationEvent) {
      if (girlEntity.world instanceof DummyWorldClient) {
         return;
      }

      SexAction sexAction = girlEntity.getCurrentAction();
      if (sexAction != SexAction.NULL && sexAction != SexAction.ATTACK && sexAction != SexAction.BOW) {
         return;
      }

      EntityModelData entityModelData = (EntityModelData)animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
      IBone iBone2 = animationProcessor.getBone("neck");
      iBone2.setRotationY(entityModelData.netHeadYaw * 0.5f * ((float)Math.PI / 180));
      IBone iBone3 = animationProcessor.getBone("head");
      iBone3.setRotationY(entityModelData.netHeadYaw * ((float)Math.PI / 180));
      iBone3.setRotationX(1.0f + entityModelData.headPitch * ((float)Math.PI / 180));
      IBone iBone = animationProcessor.getBone("body");
      if (iBone == null) {
         iBone = animationProcessor.getBone("dd");
      }
      iBone.setRotationY(0.0f);
   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
   }

   @Override
   public String[] getHeadAccessoryBones() {
      return new String[]{"band", "feeler", "feeler2", "brow", "brow2", "brow3", "brow4"};
   }

   @Override
   public String[] getChestArmorBones() {
      return new String[]{"armorShoulderR", "armorShoulderL", "armorChest", "armorBoobs"};
   }

   @Override
   public String[] getUpperBodyBones() {
      return new String[]{"boobsFlesh", "upperBodyL", "upperBodyR"};
   }

   @Override
   public String[] getLegArmorBones() {
      // BUG (suspected): "armorPantsLowR" is listed twice; the duplicate slot was
      // probably meant to be a different leg-armor bone.
      return new String[]{"armorBootyR", "armorBootyL", "armorPantsLowL", "armorPantsLowR", "armorPantsLowR", "armorPantsUpR", "armorPantsUpL", "armorHip"};
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"sideL", "sideR", "fleshL", "fleshR", "vagina", "curvesL", "curvesR", "kneeL", "kneeR"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorShoesL", "armorShoesR"};
   }

}
