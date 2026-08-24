package com.trolmastercard.sexmod.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class BeePlayerRenderer extends PlayerGirlGeoRenderer {
   public BeePlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected void applyItemRotation(boolean flag, ItemStack itemStack) {
      float f = flag ? 290.0F : 90.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0F, -0.6F, 0.0F);
      GlStateManager.scale(0.4F, 0.4F, 0.4F);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      super.applyItemTilt(flag);
      if (flag) {
         GlStateManager.translate(0.1, 0.0, 0.0);
      }

   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      if (bl) {
         GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.translate(0.0F, -0.14F, -0.17F);
         if (flag) {
            GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.067, 0.0, 0.0);
         }
      } else if (flag) {
         GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.translate(0.0F, 0.165F, 0.0F);
      }
   }

}
