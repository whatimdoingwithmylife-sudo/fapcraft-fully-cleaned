package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.util.ResourceLocation;

public class LunaGeoModel extends GirlGeoModel {
   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{new ResourceLocation("sexmod", "geo/cat/cat.geo.json"), new ResourceLocation("sexmod", "geo/cat/cat.geo.json")};
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/cat/cat.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/cat/cat.animation.json");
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
      return new String[]{"boobsFlesh", "cloth"};
   }

   @Override
   public String[] getLegArmorBones() {
      return new String[]{"armorBootyR", "armorBootyL", "armorPantsLowL", "armorPantsLowR", "armorPantsLowR", "armorPantsUpR", "armorPantsUpL", "armorHip"};
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"fleshL", "fleshR", "vagina", "curvesL", "curvesR", "kneeL", "kneeR", "cloth"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorShoesL", "armorShoesR"};
   }
}
