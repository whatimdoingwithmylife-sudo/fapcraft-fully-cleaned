package com.trolmastercard.sexmod.util;

import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class MathUtil {
   public static Vec3d stepTowards(Vec3d vec3d, Vec3d vec3d2, int i) {
      if (i == 0) {
         return vec3d2;
      }

      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      return vec3d.add(vec3d3.x / (double)i, vec3d3.y / (double)i, vec3d3.z / (double)i);
   }

   public static double lerp(double d, double d4, double d5) {
      return d + (d4 - d) * d5;
   }

   public static float lerp(float f, float f4, float f5) {
      return f + (f4 - f) * f5;
   }

   public static float lerpAngle(float f, float f4, double d) {
      float f5 = f4 - f;

      while ((double)f5 < -Math.PI) {
         f5 = (float)((double)f5 + (Math.PI * 2));
      }

      while ((double)f5 >= Math.PI) {
         f5 = (float)((double)f5 - (Math.PI * 2));
      }

      return (float)((double)f + (double)f5 * d);
   }

   public static float lerpAngleDegrees(float f, float f3, double d) {
      double d4 = Math.toRadians((double)f);
      double d5 = Math.toRadians((double)f3);
      return (float)Math.toDegrees((double)lerpAngle((float)d4, (float)d5, d));
   }

   public static Vec3d lerp(Vec3d vec3d, Vec3d vec3d2, double d) {
      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      return vec3d.add(new Vec3d(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d));
   }

   public static FloatVec3 lerp(FloatVec3 floatVec3, FloatVec3 floatVec32, double d) {
      FloatVec3 floatVec33 = floatVec32.subtract(floatVec3);
      return floatVec3.add(floatVec33.scale((float)d));
   }

   public static Vec3i lerp(Vec3i vec3i, Vec3i vec3i2, double d) {
      Vec3d vec3d = new Vec3d((double)(vec3i2.getX() - vec3i.getX()), (double)(vec3i2.getY() - vec3i.getY()), (double)(vec3i2.getZ() - vec3i.getZ()));
      return new Vec3i((double)vec3i.getX() + vec3d.x * d, (double)vec3i.getY() + vec3d.y * d, (double)vec3i.getZ() + vec3d.z * d);
   }

   public static ColorRGBA lerp(ColorRGBA color, ColorRGBA color2, double d) {
      ColorRGBA color3 = new ColorRGBA(color2.red - color.red, color2.green - color.green, color2.blue - color.blue, color2.alpha - color.alpha);
      return new ColorRGBA(
         (int)((double)color.red + (double)color3.red * d),
         (int)((double)color.green + (double)color3.green * d),
         (int)((double)color.blue + (double)color3.blue * d),
         (int)((double)color.alpha + (double)color3.alpha * d)
      );
   }

   public static double easeOutQuart(double d) {
      return 1.0 - Math.pow(1.0 - d, 4.0);
   }

   public static double easeOutCubic(double d) {
      return 1.0 - Math.pow(1.0 - d, 3.0);
   }

   public static double easeOutBack(double d) {
      double d4 = 1.70158;
      double d5 = d4 + 1.0;
      return 1.0 + d5 * Math.pow(d - 1.0, 3.0) + d4 * Math.pow(d - 1.0, 2.0);
   }

   public static double easeInBack(double d) {
      double d4 = 1.70158;
      double d5 = d4 + 1.0;
      return d5 * d * d * d - d4 * d * d;
   }

   public static double easeOutSine(double d) {
      return Math.sin(d * Math.PI / 2.0);
   }

   public static double easeInCubic(double d) {
      return d * d * d;
   }

   public static double easeInOutSine(double d) {
      return -(Math.cos(Math.PI * d) - 1.0) / 2.0;
   }

   public static double easeInSine(double d) {
      return 1.0 - Math.cos(Math.PI * d / 2.0);
   }

   public static double smoothLerp(double d, double d5, double d6) {
      double d7 = (1.0 - Math.cos(d6 * Math.PI)) / 2.0;
      return d * (1.0 - d7) + d5 * d7;
   }

}
