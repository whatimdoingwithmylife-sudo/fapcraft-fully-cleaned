package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerSlimeEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import javax.vecmath.Vector3f;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import java.util.Arrays;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;

public class SlimeGeoModel extends GirlGeoModel {
   SexAction[] bedSlimeActions = new SexAction[]{
      SexAction.STARTDOGGY, SexAction.DOGGYCUM, SexAction.DOGGYSLOW, SexAction.DOGGYFAST, SexAction.DOGGYCUM, SexAction.DOGGYSTART, SexAction.WAITDOGGY
   };

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/slime/nude.geo.json"),
         new ResourceLocation("sexmod", "geo/slime/armored.geo.json"),
         new ResourceLocation("sexmod", "geo/slime/dressed.geo.json")
      };
   }

   @Override
   public ResourceLocation getModelLocation(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return this.outfitModelLocations[0];
      }

      // BUGFIX (R-e): off-by-one bounds check (same bug as GirlGeoModel.getModelLocation);
      // AIOOBE when CURRENT_MODEL == outfitModelLocations.length.
      if (girl.getDataManager().get(GirlEntity.CURRENT_MODEL) >= this.outfitModelLocations.length) {
         System.out.println("Girl doesn't have an outfit Nr." + girl.getDataManager().get(GirlEntity.CURRENT_MODEL) + " so im just making her nude lol");
         return this.outfitModelLocations[0];
      }

      if (girl instanceof PlayerSlimeEntity) {
         return this.outfitModelLocations[girl.getDataManager().get(GirlEntity.CURRENT_MODEL)];
      }

      if (girl.getDataManager().get(GirlEntity.CURRENT_MODEL) == 1) {
         return this.outfitModelLocations[2];
      }

      return this.outfitModelLocations[0];
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/slime/slime.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/slime/slime.animation.json");
   }

   @Override
   public void setLivingAnimations(GirlEntity girlEntity, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(girlEntity, n, animationEvent);
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      if (!(girlEntity.world instanceof DummyWorldClient) && animationProcessor.getBone("bedSlime") != null && animationProcessor.getBone("bedSlimeLayer") != null) {
         boolean bedAction = Arrays.asList(this.bedSlimeActions).contains(girlEntity.getCurrentAction());
         animationProcessor.getBone("bedSlime").setHidden(!bedAction);
         animationProcessor.getBone("bedSlimeLayer").setHidden(!bedAction);
      }

      if (girlEntity instanceof PlayerGirlEntity) {
         return;
      }

      this.copyBoneTransformsTo(new String[]{"head"}, "hat");
   }

   void copyBoneTransformsTo(String[] stringArray, String string) {
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone(string);
      IBone[] iBoneArray = new IBone[stringArray.length];
      int i = 0;

      while (i < iBoneArray.length) {
         iBoneArray[i] = animationProcessor.getBone(stringArray[i]);
         i++;
      }

      Vector3f vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
      Vector3f vector3f2 = new Vector3f(0.0F, 0.0F, 0.0F);

      for (IBone var11 : iBoneArray) {
         vector3f.add(new Vector3f(var11.getRotationX(), var11.getRotationY(), var11.getRotationZ()));
         vector3f2.add(new Vector3f(var11.getPositionX(), var11.getPositionY(), var11.getPositionZ()));
      }

      iBone.setRotationX(vector3f.x);
      iBone.setRotationY(vector3f.y);
      iBone.setRotationZ(vector3f.z);
      iBone.setPositionX(vector3f2.x);
      iBone.setPositionY(vector3f2.y);
      iBone.setPositionZ(vector3f2.z);
   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
   }

   @Override
   public String[] getHeadAccessoryBones() {
      return new String[]{"bigblob"};
   }

   @Override
   public String[] getChestArmorBones() {
      return new String[]{"armorShoulderR", "armorShoulderL", "armorChest", "armorBoobs"};
   }

   @Override
   public String[] getUpperBodyBones() {
      return new String[]{"boobsFlesh", "upperBodyL", "upperBodyR", "cloth"};
   }

   @Override
   public String[] getLegArmorBones() {
      // BUG (suspected): "armorPantsLowR" is listed twice; the duplicate slot was
      // probably meant to be a different leg-armor bone.
      return new String[]{"armorBootyR", "armorBootyL", "armorPantsLowL", "armorPantsLowR", "armorPantsLowR", "armorPantsUpR", "armorPantsUpL", "armorHip"};
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"fleshL", "fleshR", "vagina", "curvesL", "curvesR", "kneeL", "kneeR"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorShoesL", "armorShoesR"};
   }

}
