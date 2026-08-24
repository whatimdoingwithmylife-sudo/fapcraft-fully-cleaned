package com.trolmastercard.sexmod.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIWatchClosest2;

public class ToggleableWatchClosestAI extends EntityAIWatchClosest2 {
   public boolean enabled = true;

   public ToggleableWatchClosestAI(EntityLiving living, Class<? extends Entity> entityClass, float f, float f3) {
      super(living, entityClass, f, f3);
   }

   @Override
   public void updateTask() {
      try {
         if (this.enabled) {
            super.updateTask();
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }
   }

   private static RuntimeException propagateRuntimeException(RuntimeException runtimeException) {
      return runtimeException;
   }
}
