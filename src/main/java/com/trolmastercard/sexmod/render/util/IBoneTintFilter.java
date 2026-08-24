package com.trolmastercard.sexmod.render.util;

import java.util.HashSet;
import software.bernie.geckolib3.geo.render.built.GeoBone;

public interface IBoneTintFilter {
   default HashSet<String> getExcludedBones() {
      return JigglePhysicsHelper.EXCLUDED_BONES;
   }

   default boolean shouldTintBone(HashSet<String> var1, GeoBone var2) {
      while (var2.parent != null) {
         String var3 = var2.getName();

         if (var1.contains(var3)) {
            return false;
         }

         if (var3.startsWith("armor")) {
            return false;
         }

         var2 = var2.parent;
      }

      return true;
   }
}
