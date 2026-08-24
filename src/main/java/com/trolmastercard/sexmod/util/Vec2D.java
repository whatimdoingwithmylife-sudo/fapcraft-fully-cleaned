package com.trolmastercard.sexmod.util;

public class Vec2D {
   public double x;
   public double y;

   public Vec2D(double d, double d3) {
      this.x = d;
      this.y = d3;
   }

   public Vec2D subtract(Vec2D vec2D) {
      return new Vec2D(this.x - vec2D.x, this.y - vec2D.y);
   }
}
