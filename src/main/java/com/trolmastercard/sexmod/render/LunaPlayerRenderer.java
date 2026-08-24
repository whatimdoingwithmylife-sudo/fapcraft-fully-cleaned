package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class LunaPlayerRenderer extends PlayerGirlGeoRenderer {
   float headRotationX = 0.0F;

   public LunaPlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0F, -1.0F, 0.0F);
      GlStateManager.scale(0.65F, 0.65F, 0.65F);
   }

   @Override
   protected ItemStack resolveHeldItem(@Nullable ItemStack itemStack) {
      switch (this.girl.getCurrentAction()) {
         case FISHING_IDLE:
         case FISHING_START:
            ItemStack itemStack2 = ((LunaEntity)this.girl).lunaRodStack;
            this.girl.setHeldItem(EnumHand.MAIN_HAND, itemStack2);
            return itemStack2;
         default:
            return itemStack;
      }
   }

   boolean isSentHome() {
      return this.girl.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS);
   }

   @Override
   protected void adjustBone(String string, GeoBone bone) {
      if (Minecraft.getMinecraft().isGamePaused()) {
         return;
      }

      switch (string) {
         case "head":
            this.headRotationX = bone.getRotationX();
            return;
         case "backHair":
            if (this.isSentHome()) {
               return;
            }

            if (this.headRotationX > 0.0F) {
               double d = (double)(this.headRotationX / AngleUtil.toRadians(45.0F));
               float f = (float)MathUtil.lerp(0.0, 0.75, d);
               bone.setPositionZ(f);
               bone.setPositionY(f);
               bone.setRotationX(-this.headRotationX);
            }

            return;
         case "frontHairL":
         case "frontHairR":
            if (this.isSentHome()) {
               return;
            }

            bone.setRotationX(-this.headRotationX);
            return;
      }
   }

   @Override
   protected void applyItemRotation(boolean flag, ItemStack itemStack) {
      super.applyItemRotation(flag, itemStack);
      switch (itemStack.getItem().getItemUseAction(itemStack)) {
         case BLOCK:
         case BOW:
            return;
      }

      float f = flag ? 60.0F : 150.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0, 0.08, -0.05);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
      float f = flag ? 60.0F : 150.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
      if (flag) {
         GlStateManager.translate(0.12, 0.0, 0.0);
      }

   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (!bl && flag) {
         GlStateManager.rotate(120.0F, 0.0F, 1.0F, 0.0F);
      } else if (!bl && !flag) {
         GlStateManager.translate(0.0, 0.3, -0.15);
         GlStateManager.rotate(-45.0F, 1.0F, 0.0F, 0.0F);
      } else if (bl && !flag) {
         GlStateManager.translate(-0.025, -0.05, 0.0);
      }
   }

}
