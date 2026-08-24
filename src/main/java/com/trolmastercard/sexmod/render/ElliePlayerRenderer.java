package com.trolmastercard.sexmod.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class ElliePlayerRenderer extends PlayerGirlGeoRenderer {
   public ElliePlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0F, -1.5F, 0.0F);
   }

   @Override
   protected void applyItemRotation(boolean flag, ItemStack itemStack) {
      super.applyItemRotation(flag, itemStack);
      switch (itemStack.getItem().getItemUseAction(itemStack)) {
         case BLOCK:
         case BOW:
            return;
      }

      float f = flag ? 90.0F : 180.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
      if (flag) {
         GlStateManager.translate(0.0, 0.23900000452995301, -0.1F);
         return;
      }

      GlStateManager.translate(0.0, 0.1, -0.07);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      float f = flag ? 90.0F : 180.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
      if (flag) {
         GlStateManager.translate(0.2, -0.2, 0.0);
      }

   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      if (bl) {
         GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
         GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
         if (flag) {
            GlStateManager.rotate(-90.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(-20.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.translate(0.4f, 0.0f, 0.228f);
         }
      } else {
         GlStateManager.translate(0.0f, 0.282f, 0.141f);
         if (flag) {
            GlStateManager.translate(0.165, (double)-0.45f, 0.0);
            GlStateManager.rotate(-90.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(-90.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(-27.0f, 0.0f, 1.0f, 0.0f);
         } else {
            GlStateManager.translate(0.0, 0.0, -0.05);
         }
      }
   }

}
