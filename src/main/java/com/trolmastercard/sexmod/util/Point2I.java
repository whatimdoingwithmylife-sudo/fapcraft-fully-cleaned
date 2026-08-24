package com.trolmastercard.sexmod.util;

public class Point2I {
   public static final Point2I ORIGIN = new Point2I(0, 0);
   public int x;
   public int y;

   public Point2I(int i, int i3) {
      this.x = i;
      this.y = i3;
   }

   public float distanceTo(int i, int i3) {
      float f = (float)(i - this.x);
      float f3 = (float)(i3 - this.y);
      return (float)Math.sqrt((double)(f * f + f3 * f3));
   }

   @Override
   public String toString() {
      return String.format("(%s, %s)", this.x, this.y);
   }
}
