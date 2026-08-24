package com.trolmastercard.sexmod.entity;

import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.MultiPartEntityPart;
import net.minecraft.world.World;

public class ToggleableEntityPart extends MultiPartEntityPart {
   public boolean enabled = false;

   public ToggleableEntityPart(World world) {
      super(null, "", 0.0F, 0.0F);
   }

   public ToggleableEntityPart(IEntityMultiPart iEntityMultiPart, String string, float f, float f3) {
      super(iEntityMultiPart, string, f, f3);
   }

   @Override
   public boolean canBeCollidedWith() {
      return this.enabled;
   }
}
