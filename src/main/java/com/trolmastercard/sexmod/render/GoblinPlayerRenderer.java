package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGoblinEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.Arrays;
import java.util.HashSet;
import java.util.UUID;
import javax.annotation.Nullable;
import javax.vecmath.Vector4f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import net.minecraft.item.EnumAction;

public class GoblinPlayerRenderer extends TintedPlayerGirlRenderer {
   PlayerGoblinEntity renderedGoblin = null;
   boolean isShoulderIdlePass = false;
   boolean isPickUpPass = false;
   boolean cachedPartialTicks = false;

   public GoblinPlayerRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
   }

   @Override
   protected Vec3i computeBoneColor(String string) {
      String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);
      if (stringArray.length < 8) {
         return DEFAULT_BONE_COLOR;
      }

      if (string.contains("band")) {
         return GoblinNpcRenderer.BAND_COLOR;
      }

      // BUG (suspected): the length guard only checks < 8, but indices 8/9 are read below;
      // a seed with exactly 8 parts would throw ArrayIndexOutOfBoundsException.
      if (string.contains("eyeColor") || string.contains("eyeColor2")) {
         return GoblinNpcRenderer.parseEyeColor(stringArray[8]);
      }

      if (string.contains("variant") || string.contains("boob")) {
         return GoblinNpcRenderer.parseSkinColor(stringArray[7]);
      }

      if (string.contains("hair")) {
         return GoblinNpcRenderer.parseHairColor(stringArray[6]);
      }

      if (GoblinNpcRenderer.MEAT_BODY_BONES.contains(string)) {
         return GoblinNpcRenderer.parseSkinColor(stringArray[7]);
      }

      if (GoblinNpcRenderer.FACE_DETAIL_BONES.contains(string)) {
         return GoblinNpcRenderer.parseHairColor(stringArray[6]);
      }

      return DEFAULT_BONE_COLOR;
   }

   @Override
   protected Vector4f getBoneTint(String string, float f, float f8, float f9) {
      if (string.startsWith("crown")) {
         ItemStack itemStack = this.girl.getDataManager().get(NpcGirlEntity.HELMET_ITEM);

         if (itemStack.isEmpty()) {
            return super.getBoneTint(string, f, f8, f9);
         }

         ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
         ArmorMaterial armorMaterial = itemArmor.getArmorMaterial();
         float f10 = 0.0F;
         switch (armorMaterial) {
            case GOLD:
               f10 = 1.0F;
               break;
            case CHAIN:
            case IRON:
               f10 = 2.0F;
               break;
            case LEATHER:
               f10 = 4.0F;
               int i = itemArmor.getColor(itemStack);
               float f11 = (float)(i >> 16 & 0xFF) / 255.0F;
               float f12 = (float)(i >> 8 & 0xFF) / 255.0F;
               float f13 = (float)(i & 0xFF) / 255.0F;
               f = f11;
               f8 = f12;
               f9 = f13;
         }

         return new Vector4f(f, f8, f9, 72.0F * f10 / 4096.0F);
      } else {
         return super.getBoneTint(string, f, f8, f9);
      }
   }

   @Override
   protected boolean isArmorBone(String string) {
      if (string.startsWith("crown")) {
         return true;
      }

      return super.isArmorBone(string);
   }

   @Override
   public HashSet<String> getExcludedBones() {
      return new HashSet<>(
         Arrays.asList(
            "boobs",
            "booty",
            "vagina",
            "fuckhole",
            "preggy",
            "LegL",
            "LegR",
            "cheekR",
            "cheekL"
         )
      );
   }

   @Override
   protected void adjustBone(String string, GeoBone bone) {
      String[] stringArray = RandomizedAppearanceGirlEntity.getModelSeedParts(this.girl);

      if (stringArray.length < 8) {
         return;
      }

      switch (string) {
         case "earL":
            GoblinNpcRenderer.updateFreckleBones(bone, stringArray[0], stringArray[1], stringArray[3]);
            break;
         case "earR":
            GoblinNpcRenderer.updateFreckleBones(bone, stringArray[0], stringArray[2], stringArray[4]);
            break;
         case "hair":
            GoblinNpcRenderer.getChildBoneByIndex(bone, stringArray[5]);
            break;
         case "body":
            bone.setPivotY(-0.15F);
            GoblinNpcRenderer.applyShoulderHeadTilt(this.girl, bone);
            break;
         case "LegR":
            GoblinNpcRenderer.applyJiggleRotation(this.isShoulderIdlePass, bone, 25.0F, 25.0F);
            break;
         case "boobR":
            GoblinNpcRenderer.applyJiggleRotation(this.isShoulderIdlePass, bone, 30.0F, 30.0F);
            break;
         case "boobR1":
            GoblinNpcRenderer.applyJiggleRotation(this.isShoulderIdlePass, bone, 10.0F, 15.0F);
            break;
         case "boobR2":
            GoblinNpcRenderer.applyJiggleRotation(this.isShoulderIdlePass, bone, 5.0F, 3.0F);
            break;
      }

      if (string.contains("crown")) {
         GoblinNpcRenderer.updateVariantBoneVisibility(this.girl, bone, stringArray[9]);
      }

   }

   @Override
   public void renderGirl(GirlEntity var1_1, double var2_2, double var4_3, double var6_4, float var8_5, float var9_6) {
      this.cachedPartialTicks = GoblinPlayerRenderer.pendingForceRender;
      this.renderedGoblin = (PlayerGoblinEntity)var1_1;
      this.isShoulderIdlePass = -420.69f == var8_5 && var1_1.getCurrentAction() == SexAction.SHOULDER_IDLE;
      this.isPickUpPass = -420.69f == var8_5 && var1_1.getCurrentAction() == SexAction.PICK_UP;
      this.partialTicks = var9_6;
      GoblinNpcRenderer.cachedRenderYaw = var8_5;
      SexAction var10_7 = var1_1.getCurrentAction();
      UUID var11_8 = this.renderedGoblin.getOwnerUuid();
      if (var1_1.isRegistered()) {
         Vec3d var12_9 = GoblinNpcRenderer.computeShoulderRenderOffset(var1_1.world, var1_1, var11_8, var2_2, var4_3, var6_4);
         var2_2 = var12_9.x;
         var4_3 = var12_9.y;
         var6_4 = var12_9.z;
      }
      if ((var10_7 == SexAction.THROWN || var10_7 == SexAction.START_THROWING) && GoblinPlayerRenderer.mc.gameSettings.thirdPersonView == 0 && var8_5 == -420.69f && !var1_1.isRegistered()) {
         return;
      }
      if (!var1_1.isRegistered()) {
         float var12_10 = var1_1.getSyncedYaw().floatValue();
         var1_1.prevRenderYawOffset = var12_10;
         var1_1.renderYawOffset = var12_10;
      }
      if (GoblinNpcRenderer.isFirstPersonCarryAction(var1_1, var10_7)) {
         if (GoblinPlayerRenderer.mc.player.getPersistentID().equals(var11_8)) {
            if (var8_5 != -420.69f) {
               return;
            }
            var1_1.renderYawOffset = GoblinPlayerRenderer.mc.player.rotationYaw + 180.0f;
            var1_1.prevRenderYawOffset = GoblinPlayerRenderer.mc.player.rotationYaw + 180.0f;
            Vec3d var12_11 = GoblinPlayerRenderer.mc.player.getLookVec();
            GlStateManager.pushMatrix();
            GlStateManager.translate(var12_11.x, var12_11.y + (double)GoblinPlayerRenderer.mc.player.getEyeHeight(), var12_11.z);
            Vec3d var13_17 = GoblinEntity.rotateAroundY(new Vec3d(-Math.abs(GoblinPlayerRenderer.mc.player.rotationPitch), 0.0, 0.0), GoblinPlayerRenderer.mc.player.rotationYaw);
            GlStateManager.rotate(GoblinPlayerRenderer.mc.player.rotationPitch, (float)var13_17.x, 0.0f, (float)var13_17.z);
            var2_2 = 0.0;
            var4_3 = 0.0;
            var6_4 = 0.0;
         } else if (!this.renderedGoblin.getOwnerUuid().equals(GoblinPlayerRenderer.mc.player.getPersistentID())) {
            if (!var1_1.isRegistered() || var11_8 == null || GoblinPlayerRenderer.mc.player.getPersistentID().equals(var11_8)) {
               if (var11_8 != null && !GoblinPlayerRenderer.mc.player.getPersistentID().equals(var11_8)) {
                  EntityPlayer var12_12 = var1_1.world.getPlayerEntityByUUID(var11_8);
                  if (var12_12 != null) {
                     var1_1.renderYawOffset = var12_12.rotationYaw;
                     var1_1.prevRenderYawOffset = var12_12.rotationYaw;
                  }
               } else {
                  var1_1.renderYawOffset = GoblinPlayerRenderer.mc.player.rotationYaw;
                  var1_1.prevRenderYawOffset = GoblinPlayerRenderer.mc.player.rotationYaw;
               }
            }
            Vec3d var12_13 = GoblinNpcRenderer.getRelativePlayerPosition(var1_1, this.renderedGoblin.getOwnerUuid(), var9_6);
            var2_2 = var12_13.x;
            var4_3 = var12_13.y;
            var6_4 = var12_13.z;
         }
      } else if (this.isShoulderIdlePass) {
         GoblinNpcRenderer.applyViewBobbing(var9_6);
         Vec3d var12_14 = new Vec3d(MathUtil.lerp(-0.1f, 0.2f, GoblinPlayerRenderer.mc.gameSettings.fovSetting / 110.0f), 0.0, 0.0);
         var12_14 = GoblinEntity.rotateAroundY(var12_14, GoblinPlayerRenderer.mc.player.rotationYaw);
         var2_2 = var12_14.x;
         var4_3 = var12_14.y;
         var6_4 = var12_14.z;
         var1_1.renderYawOffset = GoblinPlayerRenderer.mc.player.rotationYaw;
         var1_1.prevRenderYawOffset = GoblinPlayerRenderer.mc.player.prevRotationYaw;
         if (GoblinPlayerRenderer.mc.player.isSneaking()) {
            var4_3 -= 0.075;
         }
      } else if (var10_7 == SexAction.SHOULDER_IDLE) {
         if (var11_8 == null) {
            return;
         }
         if (GoblinPlayerRenderer.mc.player.getPersistentID().equals(var11_8) && GoblinPlayerRenderer.mc.gameSettings.thirdPersonView == 0) {
            return;
         }
         EntityPlayer var12_15 = var1_1.world.getPlayerEntityByUUID(var11_8);
         if (var12_15 == null) {
            return;
         }
         Vector4f var13_18 = GoblinNpcRenderer.getRelativePlayerTransform(var12_15, var9_6);
         var2_2 = var13_18.x;
         var4_3 = var13_18.y;
         var6_4 = var13_18.z;
         var1_1.renderYawOffset = var13_18.w;
         if (var12_15.isSneaking()) {
            var4_3 -= 0.32;
         }
      } else if (var10_7 == SexAction.PICK_UP && var11_8 != null) {
         EntityPlayer var12_16 = var1_1.world.getPlayerEntityByUUID(var11_8);
         if (var12_16 != null) {
            var1_1.prevRenderYawOffset = var12_16.prevRotationYawHead;
            var1_1.renderYawOffset = var12_16.rotationYawHead;
         }
      }
      super.renderGirl(var1_1, var2_2, var4_3, var6_4, var8_5, var9_6);
      if (GoblinNpcRenderer.isFirstPersonCarryAction(var1_1, var10_7) && GoblinPlayerRenderer.mc.gameSettings.thirdPersonView == 0 && GoblinPlayerRenderer.mc.player.getPersistentID().equals(var11_8)) {
         GlStateManager.popMatrix();
      }
   }

   @Override
   protected void drawOverlayLines(Tessellator tessellator, BufferBuilder bufferBuilder, GirlEntity girl, FloatVec3 floatVec3, float f) {
      drawBraStrings(tessellator, bufferBuilder, girl, floatVec3, f);
   }

   @Nullable
   @Override
   protected FloatVec3 getOverlayLineColor(GirlEntity girl) {
      if (!this.cachedPartialTicks) {
         return null;
      }

      if (!(girl instanceof PlayerGoblinEntity)) {
         return null;
      }

      PlayerGoblinEntity playerGoblinEntity = (PlayerGoblinEntity)girl;
      UUID uuid = playerGoblinEntity.getOwnerUuid();
      EntityPlayerSP entityPlayerSP = GoblinPlayerRenderer.mc.player;
      if (uuid == null || GoblinPlayerRenderer.mc.gameSettings.thirdPersonView == 0 && entityPlayerSP.getPersistentID().equals(uuid)) {
         return null;
      }

      EntityPlayer entityPlayer = playerGoblinEntity.getOwnerPlayer();
      if (entityPlayer == null) {
         return null;
      }

      ItemStack itemStack = (ItemStack)playerGoblinEntity.getDataManager().get(NpcGirlEntity.CHEST_ITEM);
      if (itemStack.isEmpty()) {
         return null;
      }

      if (!(itemStack.getItem() instanceof ItemArmor)) {
         return null;
      }

      ItemArmor itemArmor = (ItemArmor)itemStack.getItem();
      switch (itemArmor.getArmorMaterial()) {
         case GOLD:
            return new FloatVec3(99.0F, 98.0F, 14.0F);
         case CHAIN:
         case IRON:
            return new FloatVec3(85.0F, 85.0F, 85.0F);
         case LEATHER: {
            int n = itemArmor.getColor(itemStack);
            float f = (float)(n >> 16 & 0xFF);
            float f2 = (float)(n >> 8 & 0xFF);
            float f3 = (float)(n & 0xFF);
            return new FloatVec3(f, f2, f3);
         }
         default:
            return new FloatVec3(23.0F, 100.0F, 93.0F);
      }
   }

   @Override
   protected void applyElytraTransform() {
      GlStateManager.translate(0.0, -0.77, -0.05);
      GlStateManager.scale(0.5, 0.5, 0.5);
   }

   @Override
   protected void applyItemRotation(boolean bl, ItemStack itemStack) {
      super.applyItemRotation(bl, itemStack);
      if (itemStack.getItem().getItemUseAction(itemStack) == EnumAction.BOW) {
         if (bl) {
            GlStateManager.translate(0.1f, 0.0f, 0.0f);
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
         } else {
            GlStateManager.rotate(170.0f, 1.0f, 0.0f, 0.0f);
         }

         return;
      }

      float f = bl ? 70.0f : 180.0f;
      GlStateManager.rotate(f, 1.0f, 0.0f, 0.0f);
      GlStateManager.translate(0.0, 0.05, -0.03);
   }

   @Override
   protected void applyItemTilt(boolean flag) {
   }

   @Override
   protected void applyItemHandTransform(boolean bl, boolean flag) {
      super.applyItemHandTransform(bl, flag);
      if (bl) {
         if (flag) {
            GlStateManager.translate(0.0, 0.2, -0.25);
            GlStateManager.rotate(85.0f, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(38.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
         } else {
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.translate(0.0, -0.265, -0.04);
         }
      } else if (flag) {
         GlStateManager.rotate(0.0f, 1.0f, 0.0f, 0.0f);
         GlStateManager.rotate(150.0f, 0.0f, 1.0f, 0.0f);
         GlStateManager.rotate(0.0f, 0.0f, 0.0f, 1.0f);
         GlStateManager.translate(0.0, -0.33, -0.1);
      } else {
         GlStateManager.translate(-0.02, -0.05, -0.05);
      }
   }

}
