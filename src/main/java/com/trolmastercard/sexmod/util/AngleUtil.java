package com.trolmastercard.sexmod.util;

import net.minecraft.util.math.Vec3d;

public class AngleUtil {
   public static double verticalAngleBetween(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d2.x - vec3d.x;
      double d4 = vec3d2.y - vec3d.y;
      double d5 = vec3d2.z - vec3d.z;
      return Math.atan2(d5, Math.sqrt(d * d + d4 * d4));
   }

   public static float wrapAngle(float f) {
      f %= 360.0F;
      if (f < 0.0F) {
         f += 360.0F;
      }

      return f;
   }

   public static float normalizeAngle(float f) {
      float f4;
      float f5 = f4 = f % 360.0F;

      if (f5 >= 0.0F) {
         return f4;
      }

      return f4 + 360.0F;
   }

   public static double normalizeAngle(double d) {
      double d4;
      double d5 = d4 = d % 360.0;

      if (d5 >= 0.0) {
         return d4;
      }

      return d4 + 360.0;
   }

   public static float toRadians(float f) {
      return (float)((Math.PI * 2) / (360.0 / (double)f));
   }

   public static float toRadians(double d) {
      return (float)((Math.PI * 2) / (360.0 / d));
   }

   public static float toDegrees(float f) {
      return (float)((180.0 / Math.PI) * (double)f);
   }

   public static double toDegrees(double d) {
      return (180.0 / Math.PI) * d;
   }

}
