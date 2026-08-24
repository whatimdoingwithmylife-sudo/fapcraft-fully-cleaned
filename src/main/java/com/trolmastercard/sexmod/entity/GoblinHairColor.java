package com.trolmastercard.sexmod.entity;

import net.minecraft.util.math.Vec3i;

public enum GoblinHairColor {
   PURPLE(103, 39, 123),
   ORANGE(251, 153, 56),
   BLACK(30, 33, 38),
   BLUE(88, 83, 186),
   BROWN(63, 35, 34),
   PINK(247, 102, 109),
   RED(241, 69, 49),
   GREEN(75, 143, 106);

   private final Vec3i color;

   private GoblinHairColor(int i, int i4, int i5) {
      this.color = new Vec3i(i, i4, i5);
   }

   public Vec3i getColor() {
      return this.color;
   }

   public static int getIndex(GoblinHairColor goblinHairColor) {
      int i = 0;

      for (GoblinHairColor var5 : values()) {
         if (goblinHairColor == var5) {
            return i;
         }

         i++;
      }

      return i;
   }

}
