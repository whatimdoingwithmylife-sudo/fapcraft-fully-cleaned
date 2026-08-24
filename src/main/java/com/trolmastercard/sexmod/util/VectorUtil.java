package com.trolmastercard.sexmod.util;

import javax.vecmath.Vector3f;
import net.minecraft.util.math.Vec3d;

public class VectorUtil {
   public static Vec3d scale(Vec3d vec3d, double d) {
      return new Vec3d(vec3d.x * d, vec3d.y * d, vec3d.z * d);
   }

   public static double dot(Vector3f vector3f, Vec3d vec3d) {
      return (double)vector3f.x * vec3d.x + (double)vector3f.y * vec3d.y + (double)vector3f.z * vec3d.z;
   }

   public static double dot(Vec3d vec3d, Vec3d vec3d2) {
      return vec3d.x * vec3d2.x + vec3d.y * vec3d2.y + vec3d.z * vec3d2.z;
   }

   public static Vec3d cross(Vec3d vec3d, Vec3d vec3d2) {
      return new Vec3d(vec3d.y * vec3d2.z - vec3d.z * vec3d2.y, vec3d.z * vec3d2.x - vec3d.x * vec3d2.z, vec3d.x * vec3d2.y - vec3d.y * vec3d2.x);
   }

   public static Vec3d rotateYaw(double d, double d4, double d5, float f) {
      return rotateYaw(new Vec3d(d, d4, d5), f);
   }

   public static Vec3d rotateYaw(Vec3d vec3d, float f) {
      return rotateYawPitch(vec3d, 0.0F, f);
   }

   public static Vec3d rotateYawPitch(Vec3d vec3d, float f, float f3) {
      Vec3d vec3d2 = new Vec3d(
         vec3d.x,
         vec3d.y * Math.cos((double)f * (Math.PI / 180.0)) - vec3d.z * Math.sin((double)f * (Math.PI / 180.0)),
         vec3d.y * Math.sin((double)f * (Math.PI / 180.0)) + vec3d.z * Math.cos((double)f * (Math.PI / 180.0))
      );
      return new Vec3d(
         -Math.sin((double)(f3 + 90.0F) * (Math.PI / 180.0)) * vec3d2.x - Math.sin((double)f3 * (Math.PI / 180.0)) * vec3d2.z,
         vec3d2.y,
         Math.cos((double)(f3 + 90.0F) * (Math.PI / 180.0)) * vec3d2.x + Math.cos((double)f3 * (Math.PI / 180.0)) * vec3d2.z
      );
   }

   public static Vec3d rotateYawPitch(double d, double d4, double d5, float f, float f3) {
      return rotateYawPitch(new Vec3d(d, d4, d5), f, f3);
   }

   public static Vec3d rotateXYZ(Vec3d vec3d, float f, float f4, float f5) {
      f = AngleUtil.toRadians(f);
      f4 = AngleUtil.toRadians(f4);
      f5 = AngleUtil.toRadians(f5);
      double d = (double)((float)Math.sin((double)f));
      double d10 = (double)((float)Math.cos((double)f));
      double d11 = (double)((float)Math.sin((double)f4));
      double d12 = (double)((float)Math.cos((double)f4));
      double d13 = (double)((float)Math.sin((double)f5));
      double d14 = (double)((float)Math.cos((double)f5));
      double d15 = vec3d.y * d10 - vec3d.z * d;
      double d16 = vec3d.y * d + vec3d.z * d10;
      vec3d = new Vec3d(vec3d.x, d15, d16);
      double d17 = vec3d.x * d12 + vec3d.z * d11;
      d16 = -vec3d.x * d11 + vec3d.z * d12;
      vec3d = new Vec3d(d17, vec3d.y, d16);
      d17 = vec3d.x * d14 - vec3d.y * d13;
      d15 = vec3d.x * d13 + vec3d.y * d14;
      return new Vec3d(d17, d15, vec3d.z);
   }

   public static Vec3d rotate180Y(Vec3d vec3d) {
      return new Vec3d(-vec3d.x, vec3d.y, -vec3d.z);
   }

   public static Vec3d rotate180Z(Vec3d vec3d) {
      return new Vec3d(-vec3d.x, -vec3d.y, vec3d.z);
   }

   public static Vec3d rotate180X(Vec3d vec3d) {
      return new Vec3d(vec3d.x, -vec3d.y, -vec3d.z);
   }

   // BUG (suspected): division by zero — when start and end are equal (d == d4) the
   // denominator is 0 and the returned fraction is NaN (or ±Infinity).
   static double fractionBetween(double d, double d4, double d5) {
      return (d5 - d) / (d4 - d);
   }

   public static double fractionBetweenX(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
      return fractionBetween(vec3d.x, vec3d2.x, vec3d3.x);
   }
}
