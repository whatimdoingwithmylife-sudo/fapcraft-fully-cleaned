package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import javax.vecmath.Vector3f;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.geo.render.built.GeoBone;

public class JigglePhysicsHelper {
   public static final Vec3d LIGHT_TINT = new Vec3d(0.95, 0.65, 0.85);
   public static final Vec3d SHADOW_TINT = new Vec3d(0.0, 0.2, 0.3);
   public static final float TINT_STRENGTH = 0.1F;
   public static final HashSet<String> EXCLUDED_BONES = new HashSet<>(Arrays.asList("boobs", "booty", "vagina", "fuckhole"));
   // BUG (suspected): boneTintCache is static and never cleared; renderer instances are
   // cached forever (leak across RenderManager recreation) and stale tint flags persist.
   protected static HashMap<IBoneTintFilter, HashMap<String, Boolean>> boneTintCache = new HashMap<>();
   public static Vec3d lightDirection;

   static boolean isBoneTinted(IBoneTintFilter iBoneTintFilter, GeoBone bone) {
      HashMap<String, Boolean> map = boneTintCache.get(iBoneTintFilter);
      if (map == null) {
         map = new HashMap<>();
         boolean flag = iBoneTintFilter.shouldTintBone(iBoneTintFilter.getExcludedBones(), bone);
         map.put(bone.getName(), flag);
         boneTintCache.put(iBoneTintFilter, map);
         return flag;
      }

      Boolean boolean2 = map.get(bone.getName());
      if (boolean2 == null) {
         boolean2 = iBoneTintFilter.shouldTintBone(iBoneTintFilter.getExcludedBones(), bone);
         map.put(bone.getName(), boolean2);
      }

      return boolean2;
   }

   public static Vec3d getTintedColor(IBoneTintFilter iBoneTintFilter, GeoBone bone, Vec3d vec3d, Vector3f vector3f) {
      if (!isBoneTinted(iBoneTintFilter, bone)) {
         return vec3d;
      }

      return computeTint(vec3d, vector3f, lightDirection);
   }

   public static Vec3d computeTint(Vec3d vec3d, Vector3f vector3f, Vec3d vec3d2) {
      double d = VectorUtil.dot(vector3f, vec3d2);
      double d3 = MathUtil.easeOutQuart(Math.abs(d));
      d3 *= (double)TINT_STRENGTH;
      if (d > 0.0) {
         return MathUtil.lerp(vec3d, LIGHT_TINT, d3);
      }

      return MathUtil.lerp(vec3d, SHADOW_TINT, d3);
   }

   public static void updateLightDirection(EntityLivingBase livingBase, float f) {
      lightDirection = WorldUtil.getLightDirection(livingBase, f);
   }

   public static void cacheBoneTints(List<IBone> list, HashSet<String> set, IBoneTintFilter iBoneTintFilter) {
      if (boneTintCache.get(iBoneTintFilter) != null) {
         return;
      }

      HashMap<String, Boolean> map = new HashMap<>();

      for (IBone var5 : list) {
         map.put(var5.getName(), iBoneTintFilter.shouldTintBone(set, (GeoBone)var5));
      }

      boneTintCache.put(iBoneTintFilter, map);
   }

}
