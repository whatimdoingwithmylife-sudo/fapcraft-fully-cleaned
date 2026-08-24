package com.trolmastercard.sexmod.client.camera;

public class CameraAngles {
   public double pitchAngle;
   public double yawAngle;
   public double prevPitchAngle;
   public double prevYawAngle;

   public CameraAngles(double d, double d5, double d6, double d7) {
      this.pitchAngle = d;
      this.yawAngle = d5;
      this.prevPitchAngle = d6;
      this.prevYawAngle = d7;
   }
}
