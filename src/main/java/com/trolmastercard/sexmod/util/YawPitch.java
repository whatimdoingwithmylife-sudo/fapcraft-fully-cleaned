package com.trolmastercard.sexmod.util;

public class YawPitch {
   public static final YawPitch ZERO = new YawPitch(0.0F, 0.0F);
   public float yaw;
   public float pitch;

   public YawPitch(float f, float f3) {
      this.yaw = f;
      this.pitch = f3;
   }
}
