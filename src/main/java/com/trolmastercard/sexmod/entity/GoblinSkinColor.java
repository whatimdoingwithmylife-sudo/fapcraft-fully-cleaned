package com.trolmastercard.sexmod.entity;

import net.minecraft.util.math.Vec3i;

public enum GoblinSkinColor {
   LIGHT_GREEN(213, 239, 150),
   MEDIUM_GREEN(189, 165, 91),
   DARK_GREEN(160, 183, 135),
   LIGHT_YELLOW(234, 176, 102),
   LIGHT_BLUE(187, 203, 252);

   private final Vec3i color;

   private GoblinSkinColor(int i, int i4, int i5) {
      this.color = new Vec3i(i, i4, i5);
   }

   public Vec3i getColor() {
      return this.color;
   }

   public static int getIndex(GoblinSkinColor goblinSkinColor) {
      int i = 0;

      for (GoblinSkinColor var5 : values()) {
         if (goblinSkinColor == var5) {
            return i;
         }

         i++;
      }

      return i;
   }

}
