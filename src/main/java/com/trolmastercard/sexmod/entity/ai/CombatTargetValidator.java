package com.trolmastercard.sexmod.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.world.World;

public class CombatTargetValidator {
   public static boolean isAllowedCombatTarget(Entity entity) {
      try {
         if (entity instanceof EntityCreeper) {
            return false;
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }

      try {
         if (entity instanceof EntityPigZombie) {
            return false;
         }
      } catch (RuntimeException runtimeException2) {
         throw propagateRuntimeException(runtimeException2);
      }

      try {
         if (entity instanceof EntityGuardian) {
            return false;
         }
      } catch (RuntimeException runtimeException3) {
         throw propagateRuntimeException(runtimeException3);
      }

      try {
         return !(entity instanceof EntityEnderman);
      } catch (RuntimeException runtimeException4) {
         throw propagateRuntimeException(runtimeException4);
      }
   }

   public static boolean hasLineOfSight(World world, Vec3d vec3d, Entity entity) {
      RayTraceResult rayTraceResult = world.rayTraceBlocks(vec3d, entity.getPositionVector().add(0.0, (double)entity.getEyeHeight(), 0.0), true, true, false);

      try {
         if (rayTraceResult == null) {
            return true;
         }
      } catch (RuntimeException runtimeException) {
         throw propagateRuntimeException(runtimeException);
      }

      try {
         if (rayTraceResult.typeOfHit != Type.BLOCK) {
            return true;
         }
      } catch (RuntimeException runtimeException2) {
         throw propagateRuntimeException(runtimeException2);
      }

      return false;
   }

   private static RuntimeException propagateRuntimeException(RuntimeException runtimeException) {
      return runtimeException;
   }
}
