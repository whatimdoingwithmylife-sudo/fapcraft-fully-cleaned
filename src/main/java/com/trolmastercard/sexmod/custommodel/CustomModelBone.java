package com.trolmastercard.sexmod.custommodel;

import com.trolmastercard.sexmod.ModConstants;

public enum CustomModelBone {
   GIRL_SPECIFIC,
   HEAD(0, "customHead"),
   FOOT_L(60, "customShoeL"),
   FOOT_R(80, "customShoeR"),
   HAND_L(100, "customHandL"),
   HAND_R(120, "customHandR"),
   CUSTOM_BONE(140);

   public static final String SEPARATOR = "#";
   public int buttonIDPlus;
   public int buttonIDMinus;
   public String boneName = null;
   public int iconXPos = 0;

   private CustomModelBone() {
   }

   private CustomModelBone(int i) {
      this.iconXPos = i;
   }

   private CustomModelBone(int i, String string) {
      this.iconXPos = i;
      this.boneName = string;
      this.buttonIDPlus = ++ModConstants.nextModelButtonId;
      this.buttonIDMinus = ++ModConstants.nextModelButtonId;
   }

   public static int getWearableTypeCount() {
      return values().length - 2;
   }
}
