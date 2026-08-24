package com.trolmastercard.sexmod.util;

public class FloatVec3 {
   public static final FloatVec3 ZERO = new FloatVec3(0.0F, 0.0F, 0.0F);
   public float x;
   public float y;
   public float z;

   public FloatVec3(float f, float f4, float f5) {
      this.x = f;
      this.y = f4;
      this.z = f5;
   }

   public FloatVec3 subtract(FloatVec3 floatVec3) {
      return new FloatVec3(this.x - floatVec3.x, this.y - floatVec3.y, this.z - floatVec3.z);
   }

   public FloatVec3 add(FloatVec3 floatVec3) {
      return new FloatVec3(this.x + floatVec3.x, this.y + floatVec3.y, this.z + floatVec3.z);
   }

   public FloatVec3 scale(float f) {
      return new FloatVec3(this.x * f, this.y * f, this.z * f);
   }
}
