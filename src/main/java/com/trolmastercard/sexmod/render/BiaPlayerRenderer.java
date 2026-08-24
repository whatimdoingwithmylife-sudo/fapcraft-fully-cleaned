package com.trolmastercard.sexmod.render;

import java.util.Arrays;
import java.util.HashSet;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class BiaPlayerRenderer extends PlayerGirlGeoRenderer {
   public BiaPlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0, -1.0, -0.05);
      GlStateManager.scale(0.65F, 0.65F, 0.65F);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      super.applyItemTilt(flag);
      if (flag) {
         GlStateManager.translate(0.15, 0.0, 0.0);
      }

   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (!bl && !flag) {
         GlStateManager.translate(0.0, -0.1, 0.05);
         GlStateManager.rotate(40.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(0.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(0.0F, 0.0F, 0.0F, 1.0F);
      } else if (bl && !flag) {
         GlStateManager.translate(-0.025, -0.1, 0.0);
      }
   }

   @Override
   public HashSet<String> getExcludedBones() {
      return new HashSet<>(
         Arrays.asList(
            "boobs",
            "booty",
            "vagina",
            "fuckhole",
            "leaf7",
            "leaf8"
         )
      );
   }

}
