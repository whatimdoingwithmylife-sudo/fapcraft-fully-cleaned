package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.render.GirlGeoRenderer;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.ColorRGBA;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.core.processor.IBone;

public class BoneQuadPositions {
   public static Vec3d[][] createQuadPositions(
      GirlEntity var0, float var1, String var2, String var3, String var4, float var5, float var6, float var7, float var8, String var9
   ) {
      Vec3d[] var10 = computeCorners(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
      return toQuads10(var10);
   }

   public static Vec3d[][] createQuadPositions(GirlEntity girl, float f, String string, String string2, FloatVec3 floatVec3, FloatVec3 floatVec32) {
      Vec3d[] vec3dArray = computeCorners(girl, f, string, string2, floatVec3, floatVec32);
      return toQuads(vec3dArray);
   }

   static Vec3d[] computeCorners(GirlEntity girlEntity, float f, String string, String string2, FloatVec3 floatVec3, FloatVec3 floatVec32) {
      Vec3d vec3d2 = girlEntity.getBonePosition(string);
      Vec3d vec3d = girlEntity.getBonePosition(string2);
      Vec3d[] vec3dArray = new Vec3d[8];
      if (floatVec3.x == 0.0F && floatVec32.x == 0.0F) {
         vec3dArray[0] = new Vec3d(0.0, floatVec3.y, floatVec3.z);
         vec3dArray[1] = new Vec3d(0.0, -floatVec3.y, floatVec3.z);
         vec3dArray[2] = new Vec3d(0.0, -floatVec3.y, -floatVec3.z);
         vec3dArray[3] = new Vec3d(0.0, floatVec3.y, -floatVec3.z);
         vec3dArray[4] = new Vec3d(0.0, floatVec32.y, floatVec32.z);
         vec3dArray[5] = new Vec3d(0.0, -floatVec32.y, floatVec32.z);
         vec3dArray[6] = new Vec3d(0.0, -floatVec32.y, -floatVec32.z);
         vec3dArray[7] = new Vec3d(0.0, floatVec32.y, -floatVec32.z);
      } else {
         vec3dArray[0] = new Vec3d(floatVec3.x, floatVec3.y, 0.0);
         vec3dArray[1] = new Vec3d(-floatVec3.x, floatVec3.y, 0.0);
         vec3dArray[2] = new Vec3d(-floatVec3.x, -floatVec3.y, 0.0);
         vec3dArray[3] = new Vec3d(floatVec3.x, -floatVec3.y, 0.0);
         vec3dArray[4] = new Vec3d(floatVec32.x, floatVec32.y, 0.0);
         vec3dArray[5] = new Vec3d(-floatVec32.x, floatVec32.y, 0.0);
         vec3dArray[6] = new Vec3d(-floatVec32.x, -floatVec32.y, 0.0);
         vec3dArray[7] = new Vec3d(floatVec32.x, -floatVec32.y, 0.0);
      }

      for (int n = 0; n < vec3dArray.length; ++n) {
         vec3dArray[n] = VectorUtil.rotateYaw(vec3dArray[n], f);
      }

      for (int n = 0; n < 4; ++n) {
         vec3dArray[n] = vec3dArray[n].add(vec3d2);
      }

      for (int n = 4; n < 8; ++n) {
         vec3dArray[n] = vec3dArray[n].add(vec3d);
      }

      return vec3dArray;
   }

   static Vec3d[][] toQuads(Vec3d[] vec3dArray) {
      Vec3d[][] value = new Vec3d[6][4];
      value[0][0] = vec3dArray[0];
      value[0][1] = vec3dArray[1];
      value[0][2] = vec3dArray[2];
      value[0][3] = vec3dArray[3];
      value[1][0] = vec3dArray[4];
      value[1][1] = vec3dArray[5];
      value[1][2] = vec3dArray[6];
      value[1][3] = vec3dArray[7];
      value[2][0] = vec3dArray[1];
      value[2][1] = vec3dArray[2];
      value[2][2] = vec3dArray[6];
      value[2][3] = vec3dArray[5];
      value[3][0] = vec3dArray[3];
      value[3][1] = vec3dArray[7];
      value[3][2] = vec3dArray[4];
      value[3][3] = vec3dArray[0];
      value[4][0] = vec3dArray[1];
      value[4][1] = vec3dArray[0];
      value[4][2] = vec3dArray[4];
      value[4][3] = vec3dArray[5];
      value[5][0] = vec3dArray[2];
      value[5][1] = vec3dArray[3];
      value[5][2] = vec3dArray[7];
      value[5][3] = vec3dArray[6];
      return value;
   }

   static Vec3d[] computeCorners(
      GirlEntity var0, float var1, String var2, String var3, String var4, float var5, float var6, float var7, float var8, String var9
   ) {
      IBone var10 = var0.getAnimationProcessor().getBone(var9);
      if (var10 == null) {
         Vec3d[] var23 = new Vec3d[12];
         Arrays.fill(var23, Vec3d.ZERO);
         return var23;
      } else {
         float var11 = AngleUtil.toDegrees(var10.getRotationY());
         float var12 = AngleUtil.toDegrees(var10.getRotationZ());
         Vec3d var13 = var0.getBonePosition(var2);
         Vec3d var14 = var0.getBonePosition(var3);
         Vec3d var15 = var0.getBonePosition(var4);
         Vec3d[] var16 = new Vec3d[]{
            new Vec3d((double)var5, 0.0, (double)(-var6)),
            new Vec3d((double)(-var5), 0.0, (double)(-var6)),
            new Vec3d((double)(-var5), 0.0, (double)var6),
            new Vec3d((double)var5, 0.0, (double)var6),
            new Vec3d((double)var5, (double)var6, 0.0),
            new Vec3d((double)(-var5), (double)var6, 0.0),
            new Vec3d((double)(-var5), (double)(-var6), 0.0),
            new Vec3d((double)var5, (double)(-var6), 0.0),
            new Vec3d((double)var7, 0.0, (double)(-var8)),
            new Vec3d((double)(-var7), 0.0, (double)(-var8)),
            new Vec3d((double)(-var7), 0.0, (double)var8),
            new Vec3d((double)var7, 0.0, (double)var8)
         };
         int var17;
         for (var17 = 0; var17 < var16.length; var17++) {
            var16[var17] = VectorUtil.rotateYaw(var16[var17], var1);
         }

         for (var17 = 0; var17 < 4; var17++) {
            var16[var17] = VectorUtil.rotateXYZ(var16[var17], 0.0F, var11, var12);
         }

         for (var17 = 0; var17 < 4; var17++) {
            var16[var17] = var16[var17].add(var13);
         }

         for (var17 = 4; var17 < 8; var17++) {
            var16[var17] = var16[var17].add(var14);
         }

         for (var17 = 8; var17 < 12; var17++) {
            var16[var17] = var16[var17].add(var15);
         }

         return var16;

      }
   }

   static Vec3d[][] toQuads10(Vec3d[] vec3dArray) {
      Vec3d[][] value = new Vec3d[10][4];
      value[0][0] = vec3dArray[0];
      value[0][1] = vec3dArray[1];
      value[0][2] = vec3dArray[5];
      value[0][3] = vec3dArray[4];
      value[1][0] = vec3dArray[1];
      value[1][1] = vec3dArray[2];
      value[1][2] = vec3dArray[6];
      value[1][3] = vec3dArray[5];
      value[2][0] = vec3dArray[3];
      value[2][1] = vec3dArray[2];
      value[2][2] = vec3dArray[6];
      value[2][3] = vec3dArray[7];
      value[3][0] = vec3dArray[0];
      value[3][1] = vec3dArray[4];
      value[3][2] = vec3dArray[7];
      value[3][3] = vec3dArray[3];
      value[4][0] = vec3dArray[0];
      value[4][1] = vec3dArray[1];
      value[4][2] = vec3dArray[2];
      value[4][3] = vec3dArray[3];
      value[5][0] = vec3dArray[4];
      value[5][1] = vec3dArray[5];
      value[5][2] = vec3dArray[9];
      value[5][3] = vec3dArray[8];
      value[6][0] = vec3dArray[9];
      value[6][1] = vec3dArray[10];
      value[6][2] = vec3dArray[6];
      value[6][3] = vec3dArray[5];
      value[7][0] = vec3dArray[10];
      value[7][1] = vec3dArray[11];
      value[7][2] = vec3dArray[7];
      value[7][3] = vec3dArray[6];
      value[8][0] = vec3dArray[4];
      value[8][1] = vec3dArray[7];
      value[8][2] = vec3dArray[11];
      value[8][3] = vec3dArray[8];
      value[9][0] = vec3dArray[8];
      value[9][1] = vec3dArray[9];
      value[9][2] = vec3dArray[10];
      value[9][3] = vec3dArray[11];
      return value;
   }

   public static void drawQuads(BufferBuilder bufferBuilder, Vec3d[][] vec3dArrayArray, ColorRGBA color2) {
      for (Vec3d[] var6 : vec3dArrayArray) {
         for (Vec3d var10 : var6) {
            bufferBuilder.pos(var10.x, var10.y, var10.z).tex(0.0, 0.0).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
         }
      }
   }

   public static void applyGirlRenderTranslation(Minecraft minecraft, GirlEntity girl, float f) {
      EntityPlayerSP playerSp = minecraft.player;

      if (playerSp == null) {
         return;
      }

      GlStateManager.translate(0.0, 0.01, 0.0);
      Entity entity = ((GirlGeoRenderer)minecraft.getRenderManager().getEntityRenderObject(girl)).getAnchorEntity(girl);
      Vec3d vec3d2 = girl.shouldBeAtTargetPos()
         ? girl.getTargetPosition()
         : MathUtil.lerp(new Vec3d(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ), entity.getPositionVector(), (double)f);
      Vec3d vec3d3 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      Vec3d vec3d4 = vec3d2.subtract(vec3d3);
      vec3d4 = girl.adjustRenderPosition(vec3d4, f);
      GlStateManager.translate(vec3d4.x, vec3d4.y, vec3d4.z);
   }

}
