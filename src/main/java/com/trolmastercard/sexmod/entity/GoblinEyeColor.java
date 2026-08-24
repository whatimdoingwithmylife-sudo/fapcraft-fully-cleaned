package com.trolmastercard.sexmod.entity;

import net.minecraft.util.math.Vec3i;

public enum GoblinEyeColor {
   RED(255, 0, 0),
   VIOLET(132, 30, 156),
   YELLOW(243, 247, 0),
   BROWN(105, 60, 9),
   TURKEY(0, 206, 217),
   BLUE(0, 0, 255);

   private final Vec3i color;

   private GoblinEyeColor(int i, int i4, int i5) {
      this.color = new Vec3i(i, i4, i5);
   }

   public Vec3i getColor() {
      return this.color;
   }

   public static GoblinEyeColor findByColor(Vec3i vec3i) {
      for (GoblinEyeColor value : values()) {
         if (vec3i.equals(value.getColor())) {
            return value;
         }

      }

      return RED;
   }

   public static int getIndex(GoblinEyeColor goblinEyeColor) {
      int i = 0;

      for (GoblinEyeColor var5 : values()) {
         if (goblinEyeColor == var5) {
            return i;
         }

         i++;
      }

      return i;
   }

}
