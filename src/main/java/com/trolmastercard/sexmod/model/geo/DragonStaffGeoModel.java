package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.item.ItemDragonStaff;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class DragonStaffGeoModel extends AnimatedGeoModel<ItemDragonStaff> {
   public ResourceLocation getModelLocation(ItemDragonStaff itemDragonStaff) {
      return new ResourceLocation("sexmod", "geo/kobold/staff.geo.json");
   }

   public ResourceLocation getTextureLocation(ItemDragonStaff itemDragonStaff) {
      return new ResourceLocation("sexmod", "textures/entity/kobold/staff.png");
   }

   public ResourceLocation getAnimationFileLocation(ItemDragonStaff itemDragonStaff) {
      return new ResourceLocation("sexmod", "animations/kobold/staff.animation.json");
   }
}
