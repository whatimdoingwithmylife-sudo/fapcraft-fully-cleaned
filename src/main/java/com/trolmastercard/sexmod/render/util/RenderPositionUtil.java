package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;

public class RenderPositionUtil {
   public static Vec3d getRelativePositionAtEyeHeight(Entity entity, EntityPlayer player, float f) {
      Vec3d vec3d = MathUtil.lerp(
         new Vec3d(entity.lastTickPosX, entity.lastTickPosY + (double)player.getEyeHeight(), entity.lastTickPosZ),
         entity.getPositionVector().add(0.0, (double)player.getEyeHeight(), 0.0),
         (double)f
      );
      Vec3d vec3d2 = MathUtil.lerp(new Vec3d(player.lastTickPosX, player.lastTickPosY, player.lastTickPosZ), player.getPositionVector(), (double)f);
      return vec3d.subtract(vec3d2);
   }

   public static Vec3d getRelativePosition(Entity entity, EntityPlayer player, float f) {
      Vec3d vec3d = getInterpolatedPosition(entity, f);

      if (player == null) {
         return vec3d;
      }

      Vec3d vec3d2 = getInterpolatedPosition(player, f);
      return vec3d.subtract(vec3d2);
   }

   public static Vec3d getInterpolatedPosition(Entity entity, float f) {
      if (!(entity instanceof GirlEntity)) {
         return getLerpedPosition(entity, f);
      }

      GirlEntity girl = (GirlEntity)entity;

      if (!girl.shouldBeAtTargetPos()) {
         return getLerpedPosition(entity, f);
      }

      return girl.getTargetPosition();
   }

   static Vec3d getLerpedPosition(Entity entity, float f) {
      return MathUtil.lerp(new Vec3d(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ), entity.getPositionVector(), (double)f);
   }

   public static void setFullBrightness() {
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
   }

}
