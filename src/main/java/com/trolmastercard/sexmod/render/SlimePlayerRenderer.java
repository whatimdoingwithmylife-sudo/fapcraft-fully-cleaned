package com.trolmastercard.sexmod.render;

import java.util.HashSet;
import javax.vecmath.Vector3f;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class SlimePlayerRenderer extends PlayerGirlGeoRenderer {
   Vector3f slimeScale = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f slimePosition = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f slimeRotation = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f torsoRotation = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f boobsRotation = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f upperBodyRotation = new Vector3f(0.0F, 0.0F, 0.0F);
   Vector3f headRotation = new Vector3f(0.0F, 0.0F, 0.0F);

   public SlimePlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0F, -1.25F, 0.0F);
      GlStateManager.scale(0.8F, 0.8F, 0.8F);
   }

   @Override
   protected void adjustBone(String string, GeoBone bone) {
      if ("slime".equals(string)) {
         this.slimeRotation = new Vector3f(bone.getRotationX(), bone.getRotationY(), bone.getRotationZ());
         this.slimeScale = new Vector3f(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
         this.slimePosition = new Vector3f(bone.getPositionX(), bone.getPositionY(), bone.getPositionZ());
      }

      if ("upperBody".equals(string)) {
         this.upperBodyRotation = new Vector3f(bone.getRotationX(), bone.getRotationY(), bone.getRotationZ());
      }

      if ("torso".equals(string)) {
         this.torsoRotation = new Vector3f(bone.getRotationX(), bone.getRotationY(), bone.getRotationZ());
      }

      if ("head".equals(string)) {
         this.headRotation = new Vector3f(bone.getRotationX(), bone.getRotationY(), bone.getRotationZ());
      }

      if ("boobs".equals(string)) {
         this.boobsRotation = new Vector3f(bone.getRotationX(), bone.getRotationY(), bone.getRotationZ());
      }

      if ("figure".equals(string)) {
         bone.setRotationX(this.slimeRotation.x);
         bone.setRotationY(this.slimeRotation.y);
         bone.setRotationZ(this.slimeRotation.z);
         bone.setScaleX(this.slimeScale.x);
         bone.setScaleY(this.slimeScale.y);
         bone.setScaleZ(this.slimeScale.z);
         bone.setPositionX(this.slimePosition.x);
         bone.setPositionY(this.slimePosition.y);
         bone.setPositionZ(this.slimePosition.z);
      }

      if ("dress".equals(string)) {
         bone.setRotationX(this.upperBodyRotation.x);
         bone.setRotationY(this.upperBodyRotation.y);
         bone.setRotationZ(this.upperBodyRotation.z);
      }

      if ("hat".equals(string)) {
         bone.setRotationX(this.headRotation.x);
         bone.setRotationY(this.headRotation.y);
         bone.setRotationZ(this.headRotation.z);
      }

      if ("boobsSlime".equals(string)) {
         bone.setRotationX(this.boobsRotation.x);
         bone.setRotationY(this.boobsRotation.y);
         bone.setRotationZ(this.boobsRotation.z);
      }

   }

   @Override
   protected void applyItemTilt(boolean flag) {
      super.applyItemTilt(flag);
      if (flag) {
         GlStateManager.translate(0.15F, 0.0F, 0.0F);
         return;
      }

      GlStateManager.translate(-0.02, 0.0, 0.0);
      GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
   }

   @Override
   public HashSet<String> getExcludedBones() {
      HashSet<String> set = super.getExcludedBones();
      set.add("figure");
      return set;
   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (bl && !flag) {
         GlStateManager.translate(-0.025, -0.025, 0.0);
      } else if (!bl && flag) {
         GlStateManager.rotate(120.0F, 0.0F, 1.0F, 0.0F);
      } else if (!bl && !flag) {
         GlStateManager.translate(0.0, 0.4, -0.1);
         GlStateManager.rotate(-30.0F, 1.0F, 0.0F, 0.0F);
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

      float f = flag ? 30.0F : 135.0F;
      GlStateManager.rotate(f, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0, 0.05, -0.05);
   }

}
