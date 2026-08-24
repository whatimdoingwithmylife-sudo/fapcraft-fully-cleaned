package com.trolmastercard.sexmod;

import com.trolmastercard.sexmod.entity.KoboldEntity;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextFormatting;

public enum EyeAndKoboldColor {
   GREEN(69, 141, 113, 91, 167, 128, 9, TextFormatting.DARK_GREEN),
   YELLOW(241, 177, 77, 255, 226, 170, 4, TextFormatting.YELLOW),
   RED(230, 27, 57, 253, 232, 239, 14, TextFormatting.RED),
   PURPLE(196, 148, 207, 246, 188, 96, 10, TextFormatting.DARK_PURPLE),
   LIGHT_GREEN(170, 208, 47, 230, 214, 104, 5, TextFormatting.GREEN),
   OLD_BLUE(173, 138, 128, 118, 151, 180, 2, TextFormatting.LIGHT_PURPLE),
   DARK_GREY(92, 92, 110, 198, 193, 165, 7, TextFormatting.DARK_GRAY),
   BROWN(200, 145, 112, 253, 228, 198, 12, TextFormatting.GOLD),
   DARK_BLUE(65, 84, 116, 104, 137, 146, 11, TextFormatting.DARK_BLUE),
   LIGHT_BLUE(100, 163, 206, 138, 235, 242, 3, TextFormatting.DARK_AQUA),
   SILVER(136, 136, 134, 255, 255, 255, 0, TextFormatting.GRAY);

   private final Vec3i mainColor;
   private final Vec3i secondaryColor;
   private final int woolMeta;
   private final TextFormatting textColor;

   private EyeAndKoboldColor(int i, int i8, int i9, int i10, int i11, int i12, int i13, TextFormatting textFormatting) {
      this.mainColor = new Vec3i(i, i8, i9);
      this.secondaryColor = new Vec3i(i10, i11, i12);
      this.woolMeta = i13;
      this.textColor = textFormatting;
   }

   public static int indexOf(EyeAndKoboldColor eyeAndKoboldColor) {
      int i = 0;

      for (EyeAndKoboldColor var5 : values()) {
         if (eyeAndKoboldColor == var5) {
            return i;
         }

         i++;
      }

      return i;
   }

   public static EyeAndKoboldColor safeValueOf(String string) {
      try {
         return valueOf(string);
      } catch (IllegalArgumentException illegalArgumentException) {
         return KoboldEntity.DEFAULT_COLOR;
      }
   }

   public static EyeAndKoboldColor safeValueOf(Vec3i vec3i) {
      for (EyeAndKoboldColor value : values()) {
         if (vec3i.equals(value.getMainColor())) {
            return value;
         }

      }

      return KoboldEntity.DEFAULT_COLOR;
   }

   public static EyeAndKoboldColor getColorByWoolId(int i) {
      for (EyeAndKoboldColor value : values()) {
         if (value.getWoolMeta() == i) {
            return value;
         }

      }

      return KoboldEntity.DEFAULT_COLOR;
   }

   public Vec3i getMainColor() {
      return this.mainColor;
   }

   public Vec3i getSecondaryColor() {
      return this.secondaryColor;
   }

   public int getWoolMeta() {
      return this.woolMeta;
   }

   public TextFormatting getTextColor() {
      return this.textColor;
   }

}
