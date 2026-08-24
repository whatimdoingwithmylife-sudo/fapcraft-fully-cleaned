package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.HashMap;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.core.processor.IBone;

public class EllieGeoModel extends GirlGeoModel {
   HashMap<Integer, float[]> sitDownHeadYawLimits = new HashMap<Integer, float[]>() {
      {
         this.put(Integer.valueOf(0), new float[]{0.0F, -1.2F, 1.2F});
         this.put(Integer.valueOf(-90), new float[]{2.0F, -71.56F, -68.0F});
         this.put(Integer.valueOf(90), new float[]{-2.0F, 68.0F, 70.5F});
      }
   };

   public EllieGeoModel() {
      this.outfitModelLocations = this.getOutfitModelLocations();
   }

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{new ResourceLocation("sexmod", "geo/ellie/nude.geo.json"), new ResourceLocation("sexmod", "geo/ellie/dressed.geo.json")};
   }

   @Override
   public ResourceLocation getTexture() {
      return new ResourceLocation("sexmod", "textures/entity/ellie/ellie.png");
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/ellie/ellie.animation.json");
   }

   @Override
   public void setLivingAnimations(GirlEntity girlEntity, Integer n, AnimationEvent animationEvent) {
      super.setLivingAnimations(girlEntity, n, animationEvent);
      if (girlEntity.world instanceof DummyWorldClient) {
         return;
      }

      if (girlEntity instanceof PlayerGirlEntity) {
         return;
      }

      if (girlEntity.getCurrentAction() != SexAction.SITDOWNIDLE) {
         return;
      }

      EntityPlayer entityPlayer = girlEntity.world.getClosestPlayerToEntity(girlEntity, 15.0);
      if (entityPlayer == null) {
         return;
      }

      IBone iBone = this.getAnimationProcessor().getBone("head");
      Vec3d vec3d = girlEntity.getPositionVector().subtract(entityPlayer.getPositionVector());
      int i = Math.round(girlEntity.getSyncedYaw().floatValue());
      float f3;
      if (i == 180) {
         f3 = (float)Math.atan2(vec3d.x, vec3d.z) * 1.2f;
         f3 = f3 > 0.0f ? Math.max(1.5f, Math.min(3.14f, f3)) : Math.max(-3.14f, Math.min(-1.5f, f3));
         if (f3 == 1.5f || f3 == 3.14f || f3 == -3.14f || f3 == -1.5f) {
            f3 = 0.0f;
         } else {
            f3 += 3.0f;
         }
      } else {
         // BUG (suspected): sitDownHeadYawLimits only contains the keys 0/-90/90; any other
         // rounded yaw (e.g. 45) makes get(i) return null and NPE on the array access.
         float minYaw = this.sitDownHeadYawLimits.get(i)[1];
         float maxYaw = this.sitDownHeadYawLimits.get(i)[2];
         f3 = ((float)(Math.atan2(vec3d.x, vec3d.z) + (double)this.sitDownHeadYawLimits.get(i)[0]) + girlEntity.getSyncedYaw().floatValue()) * 0.8f;
         f3 = MiscUtil.clamp(f3, minYaw, maxYaw);
         if (f3 == minYaw || f3 == maxYaw) {
            f3 = 0.0f;
         }
      }

      float pitch = f3 == 0.0f ? 0.0f : MiscUtil.clamp((float)((entityPlayer.posY - girlEntity.posY) * 0.5), -0.75f, 0.75f);
      iBone.setRotationY(f3);
      iBone.setRotationX(pitch);
   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
   }

   @Override
   public String[] getHeadAccessoryBones() {
      return new String[]{"headband"};
   }

   @Override
   public String[] getChestArmorBones() {
      return new String[]{"armorShoulderR", "armorShoulderL", "armorChest", "armorBoobs"};
   }

   @Override
   public String[] getUpperBodyBones() {
      return new String[]{"boobsFlesh", "upperBodyL", "upperBodyR"};
   }

   @Override
   public String[] getLegArmorBones() {
      // BUG (suspected): "armorPantsLowR" is listed twice; the duplicate slot was
      // probably meant to be a different leg-armor bone.
      return new String[]{"armorBootyR", "armorBootyL", "armorPantsLowL", "armorPantsLowR", "armorPantsLowR", "armorPantsUpR", "armorPantsUpL", "armorHip"};
   }

   @Override
   public String[] getLowerBodyBones() {
      return new String[]{"fleshL", "fleshR", "vagina", "hotpants", "slip", "curvesL", "curvesR", "kneeL", "kneeR"};
   }

   @Override
   public String[] getShoeBones() {
      return new String[]{"armorShoesL", "armorShoesR"};
   }

}
