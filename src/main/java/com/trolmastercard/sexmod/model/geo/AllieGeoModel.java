package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerAllieEntity;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import net.minecraft.util.ResourceLocation;

public class AllieGeoModel extends GirlGeoModel {
   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/allie/allie.geo.json"),
         new ResourceLocation("sexmod", "geo/allie/armored.geo.json"),
         new ResourceLocation("sexmod", "geo/allie/allie.geo.json")
      };
   }

   @Override
   public ResourceLocation getModelLocation(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return this.outfitModelLocations[0];
      }

      if (girl.getDataManager().get(GirlEntity.CURRENT_MODEL) > this.outfitModelLocations.length) {
         System.out.println("Girl doesn't have an outfit Nr." + girl.getDataManager().get(GirlEntity.CURRENT_MODEL) + " so im just making her nude lol");
         return this.outfitModelLocations[0];
      }

      if (girl instanceof PlayerAllieEntity) {
         return this.outfitModelLocations[girl.getDataManager().get(GirlEntity.CURRENT_MODEL)];
      }

      if (girl.getDataManager().get(GirlEntity.CURRENT_MODEL) == 1) {
         return this.outfitModelLocations[2];
      }

      return this.outfitModelLocations[0];
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/allie/allie.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/allie/allie.animation.json");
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
      return new String[]{"boobsFlesh", "clothes", "clothesR", "clothesL"};
   }

}
