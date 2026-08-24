package com.trolmastercard.sexmod.render.util;

public interface IBoneListProvider {
   default String[] getHelmetBones() {
      return new String[0];
   }

   default String[] getHeadAccessoryBones() {
      return new String[0];
   }

   default String[] getChestArmorBones() {
      return new String[0];
   }

   default String[] getUpperBodyBones() {
      return new String[0];
   }

   default String[] getLegArmorBones() {
      return new String[0];
   }

   default String[] getLowerBodyBones() {
      return new String[0];
   }

   default String[] getShoeBones() {
      return new String[0];
   }

   default String[] getFootBones() {
      return new String[0];
   }
}
