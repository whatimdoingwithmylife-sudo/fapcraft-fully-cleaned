package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.IKoboldNest;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.AnimationState;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.model.provider.data.EntityModelData;

public class KoboldGeoModel extends GirlGeoModel {
   static final float MAX_EYE_SCALE = 1.2F;
   static final float MIN_EYE_SCALE = 1.0F;

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/kobold/kobold.geo.json"), new ResourceLocation("sexmod", "geo/kobold/armored.geo.json")
      };
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/kobold/kobold.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/kobold/kobold.animation.json");
   }

   @Override
   public void setLivingAnimations(GirlEntity girlEntity, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(girlEntity, n, animationEvent);

      if (girlEntity.world instanceof DummyWorldClient) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      if (girlEntity.isRegistered() || !(girlEntity instanceof KoboldEntity)) {
         animationProcessor.getBone("crown").setHidden(true);
         animationProcessor.getBone("egg").setHidden(true);
      } else {
         animationProcessor.getBone("crown").setHidden(!(Boolean)girlEntity.getDataManager().get(KoboldEntity.IS_LEADER));
         animationProcessor.getBone("egg").setHidden(!((KoboldEntity)girlEntity).renderEgg);
      }

      String[] modelSeedParts = RandomizedAppearanceGirlEntity.getModelSeedParts(girlEntity);
      this.updateUpperHorns(animationProcessor, modelSeedParts[0]);
      this.updateLowerHorns(animationProcessor, modelSeedParts[1]);
      this.scaleBones(animationProcessor, modelSeedParts[2], 0.75F, 1.35F, "boobL", "boobR", "armorBoobs");
      this.scaleBones(animationProcessor, modelSeedParts[3], 1.0F, 1.2F, "eyeL", "eyeR");
      this.updateEyeSpacing(animationProcessor, modelSeedParts[3], 1.0F, 1.2F);
      this.updateArmFreckles(animationProcessor, modelSeedParts[4]);
      this.updateHeadFreckles(animationProcessor, modelSeedParts[5]);
      this.updateBackpackBones(girlEntity, animationProcessor, modelSeedParts[6]);

      switch (girlEntity.getCurrentAction()) {
         case STARTBLOWJOB:
         case SUCKBLOWJOB_BLINK:
         case THRUSTBLOWJOB:
         case CUMBLOWJOB:
            animationProcessor.getBone("tounge").setHidden(false);
            break;
         default:
            animationProcessor.getBone("tounge").setHidden(true);
      }

      this.updateSexPositionOffsets(girlEntity, animationProcessor);
   }

   void updateSexPositionOffsets(GirlEntity girl, AnimationProcessor animationProcessor) {
      if (girl.actionController.getAnimationState() != AnimationState.Transitioning) {
         return;
      }

      float f = girl.getDataManager().get(KoboldEntity.SIZE);
      f = 0.25F - f;
      switch (girl.getCurrentAction()) {
         case SUCKBLOWJOB_BLINK:
         case THRUSTBLOWJOB:
         case CUMBLOWJOB:
            IBone iBone = animationProcessor.getBone("body");
            iBone.setPositionZ(11.43F + f * -7.0F);
            return;
         case KOBOLD_ANAL_SLOW:
         case ANAL_FAST:
         case ANAL_CUM:
         case ANAL_START:
            IBone iBone2 = animationProcessor.getBone("body");
            iBone2.setPositionX(1.78F + f * -1.5F);
            iBone2.setPositionY(13.07F + f * -11.0F);
            iBone2.setPositionZ(2.05F + f * -8.0F);
            return;
         case MATING_PRESS_CUM:
         case MATING_PRESS_HARD:
         case MATING_PRESS_SOFT:
         case MATING_PRESS_START:
            IBone iBone3 = animationProcessor.getBone("body");
            iBone3.setPositionX(0.0F);
            iBone3.setPositionY(2.85F);
            iBone3.setPositionZ(-7.0F + f * 4.7F);
            return;
      }
   }

   void updateBackpackBones(GirlEntity girl, AnimationProcessor animationProcessor, String string) {
      int i = Integer.parseInt(string);
      IBone iBone = animationProcessor.getBone("backpack");
      IBone iBone2 = animationProcessor.getBone("tailpack");

      switch (i) {
         case 0:
            iBone.setHidden(false);
            iBone2.setHidden(true);
            break;
         case 1:
            iBone.setHidden(false);
            iBone2.setHidden(false);
            break;
         case 2:
            iBone.setHidden(true);
            iBone2.setHidden(false);
            break;
         case 3:
            iBone.setHidden(true);
            iBone2.setHidden(true);
            break;
         default:
            break;
      }

      if (girl.getCurrentAction() == SexAction.PAYMENT) {
         iBone.setHidden(false);
      }

   }

   void updateHeadFreckles(AnimationProcessor animationProcessor, String string) {
      int i = Integer.parseInt(string);
      animationProcessor.getBone("frecklesHR1").setHidden(i != 1);
      animationProcessor.getBone("frecklesHL1").setHidden(i != 1);
      animationProcessor.getBone("frecklesHL2").setHidden(i != 2);
      animationProcessor.getBone("frecklesHR2").setHidden(i != 2);
   }

   void updateArmFreckles(AnimationProcessor animationProcessor, String string) {
      int i = Integer.parseInt(string);
      animationProcessor.getBone("frecklesAR1").setHidden(i != 1);
      animationProcessor.getBone("frecklesAL1").setHidden(i != 1);
      animationProcessor.getBone("frecklesAL2").setHidden(i != 2);
      animationProcessor.getBone("frecklesAR2").setHidden(i != 2);
   }

   void updateEyeSpacing(AnimationProcessor animationProcessor, String string, float f, float f4) {
      if (Minecraft.getMinecraft().isGamePaused()) {
         return;
      }

      float f5 = Float.parseFloat(string);
      f5 /= 100.0F;
      f5 = f + (f4 - f) * f5 - 1.0F;
      IBone iBone = animationProcessor.getBone("eyeL");
      iBone.setPositionX(iBone.getPositionX() + f5);
      IBone iBone2 = animationProcessor.getBone("eyeR");
      iBone2.setPositionX(iBone2.getPositionX() - f5);
   }

   void scaleBones(AnimationProcessor animationProcessor, String string, float f, float f4, String... var5) {
      float f5 = Float.parseFloat(string);
      f5 /= 100.0F;
      f5 = f + (f4 - f) * f5;

      for (String var10 : var5) {
         IBone iBone = animationProcessor.getBone(var10);

         if (iBone == null) {
            continue;
         }

         iBone.setScaleX(f5);
         iBone.setScaleY(f5);
         iBone.setScaleZ(f5);
      }
   }

   void updateLowerHorns(AnimationProcessor animationProcessor, String string) {
      List list = this.getNumberedBones(animationProcessor, "hornDL");
      List list2 = this.getNumberedBones(animationProcessor, "hornDR");
      this.hideAllBones(list);
      this.hideAllBones(list2);
      int i = Integer.parseInt(string);
      animationProcessor.getBone("hornDL" + i).setHidden(false);
      animationProcessor.getBone("hornDR" + i).setHidden(false);
   }

   void updateUpperHorns(AnimationProcessor animationProcessor, String string) {
      List list = this.getNumberedBones(animationProcessor, "hornUL");
      List list2 = this.getNumberedBones(animationProcessor, "hornUR");
      this.hideAllBones(list);
      this.hideAllBones(list2);
      int i = Integer.parseInt(string);
      animationProcessor.getBone("hornUL" + i).setHidden(false);
      animationProcessor.getBone("hornUR" + i).setHidden(false);
   }

   List<IBone> getNumberedBones(AnimationProcessor animationProcessor, String string) {
      ArrayList list2 = new ArrayList();
      int i = 0;

      while (true) {
         IBone iBone = animationProcessor.getBone(string + i);

         if (iBone == null) {
            return list2;
         }

         list2.add(iBone);
         i++;
      }
   }

   void hideAllBones(List<IBone> list) {
      for (IBone var3 : list) {
         var3.setHidden(true);
      }
   }

   @Override
   protected void applyHeadRotation(GirlEntity girl, AnimationProcessor animationProcessor, AnimationEvent animationEvent) {
      if (girl.world instanceof DummyWorldClient) {
         return;
      }

      if (girl.getCurrentAction() != SexAction.NULL) {
         return;
      }

      // BUG (suspected): "< 0.0" is applied to a sum of Math.abs() values, which can never
      // be negative, so this first disjunct is dead code — the head rotation is really
      // gated only by the onGround and hasRoofAbove conditions.
      if (Math.abs(girl.prevPosX - girl.posX) + Math.abs(girl.prevPosZ - girl.posZ) < 0.0
         || girl.onGround && Math.abs(Math.abs(girl.prevPosY) - Math.abs(girl.posY)) > 0.1F
         || !((IKoboldNest)girl).hasRoofAbove()) {
         EntityModelData entityModelData = (EntityModelData)animationEvent.getExtraDataOfType(EntityModelData.class).get(0);
         IBone iBone = animationProcessor.getBone("head");
         iBone.setRotationY(entityModelData.netHeadYaw * ((float)Math.PI / 180));
         iBone.setRotationX(entityModelData.headPitch * ((float)Math.PI / 180));
         IBone iBone2 = animationProcessor.getBone("body");
         if (iBone2 == null) {
            iBone2 = animationProcessor.getBone("dd");
         }
         iBone2.setRotationY(0.0F);
      }
   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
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
      // BUG (suspected): "armorPantsLowR" is listed twice; one of the two entries was
      // probably meant to be a different bone (e.g. the left-side "armorPantsUpL" variant).
      return new String[]{
         "armorBootyR",
         "armorBootyL",
         "armorPantsLowL",
         "armorPantsLowR",
         "armorPantsLowR",
         "armorPantsUpR",
         "armorPantsUpL",
         "armorHip",
         "armorKneeR",
         "armorKneeL"
      };
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"fleshL", "fleshR", "vagina", "fuckhole", "curvesL", "curvesR", "kneeL", "kneeR"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorShoesL", "armorShoesR"};
   }

   @Override
   public String[] getFootBones() {
      return new String[]{"toesR", "toesL"};
   }

}
