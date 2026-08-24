package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.PlayerKoboldEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import javax.vecmath.Vector4f;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import net.minecraft.item.EnumAction;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.BlockPos;

public class KoboldPlayerRenderer extends TintedPlayerGirlRenderer {
   public KoboldPlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected Vec3i computeBoneColor(String string) {
      EntityDataManager entityDataManager = this.girl.getDataManager();
      EyeAndKoboldColor eyeAndKoboldColor = EyeAndKoboldColor.valueOf((String)entityDataManager.get(KoboldEntity.BODY_COLOR));
      BlockPos blockPos = (BlockPos)entityDataManager.get(KoboldEntity.EYE_COLOR);
      if (KoboldNpcRenderer.MAIN_COLOR_BONES.contains(string)) {
         return eyeAndKoboldColor.getMainColor();
      }

      if (KoboldNpcRenderer.SECONDARY_COLOR_BONES.contains(string)) {
         return eyeAndKoboldColor.getSecondaryColor();
      }

      if ("irisR".equals(string) || "irisL".equals(string)) {
         return blockPos;
      }

      return DEFAULT_BONE_COLOR;
   }

   @Override
   protected Vector4f getBoneTint(String string, float f, float f4, float f5) {
      if ("mouth".equals(string)) {
         String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);
         int i = Integer.parseInt(stringArray[7]);

         if (i == 1) {
            return new Vector4f(f, f4, f5, -0.078125F);
         }

      }

      return super.getBoneTint(string, f, f4, f5);
   }

   @Override
   protected void applyBodyScale() {
      float f = 0.25F - this.girl.getDataManager().get(PlayerKoboldEntity.SIZE);
      GlStateManager.scale(1.0F - f, 1.0F - f, 1.0F - f);
   }

   @Override
   protected void applySkinPassScale() {
      float f = 0.25F - this.girl.getDataManager().get(PlayerKoboldEntity.SIZE);
      double d = 1.0 / (1.0 - (double)f);
      GlStateManager.scale(d, d, d);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0, -0.8F, 0.05);
      GlStateManager.scale(0.5, 0.5, 0.5);
   }

   @Override
   protected void applyItemRotation(boolean bl, ItemStack itemStack) {
      super.applyItemRotation(bl, itemStack);
      if (itemStack.getItem().getItemUseAction(itemStack) == EnumAction.BOW) {
         if (bl) {
            GlStateManager.translate(0.1f, 0.0f, 0.0f);
         } else {
            GlStateManager.rotate(170.0f, 1.0f, 0.0f, 0.0f);
         }

         return;
      }

      float f = bl ? 80.0f : 180.0f;
      GlStateManager.rotate(f, 1.0f, 0.0f, 0.0f);
   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (bl) {
         if (flag) {
            GlStateManager.translate(0.06, 0.0, -0.13);
            GlStateManager.rotate(60.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(38.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
         } else {
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.translate(0.0, (double)-0.3f, -0.13);
         }
      } else if (flag) {
         GlStateManager.rotate(150.0f, 0.0f, 1.0f, 0.0f);
         GlStateManager.translate(0.0, -0.35, 0.0);
      } else {
         GlStateManager.translate(0.0, -0.1, (double)-0.083f);
      }
   }

}
