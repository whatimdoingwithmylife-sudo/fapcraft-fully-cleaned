package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.util.ColorRGBA;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.Vec3d;

public class StrandMeshRenderer {
   public static void renderStrand(BufferBuilder bufferBuilder, Tessellator tessellator, Minecraft minecraft, StrandMeshRenderer.b value) {
      Vec3d[] vec3dArray = new Vec3d[]{
         new Vec3d((double)(-value.f), (double)(-value.a), 0.0),
         new Vec3d((double)(-value.f), (double)value.a, 0.0),
         new Vec3d((double)value.f, (double)value.a, 0.0),
         new Vec3d((double)value.f, (double)(-value.a), 0.0)
      };
      Vec3d vec3d = new Vec3d(0.0, 0.0, (double)(-value.g));
      Vec3d vec3d2 = VectorUtil.scale(vec3d.normalize(), (double)value.e);
      Vec3d[] vec3dArray2 = new Vec3d[4];
      System.arraycopy(vec3dArray, 0, vec3dArray2, 0, 4);
      ArrayList<Vec3d[]> list2 = new ArrayList<>();
      float f4 = (float)minecraft.player.ticksExisted + minecraft.getRenderPartialTicks();

      for (int i5 = 0; i5 <= value.c; i5++) {
         Vec3d[] vec3dArray3 = new Vec3d[4];
         float f5 = 1.0F - (float)i5 / (float)value.c;

         for (int i6 = 0; i6 < 4; i6++) {
            Vec3d vec3d3 = vec3dArray[i6];
            vec3dArray3[i6] = new Vec3d(vec3d3.x * (double)f5, vec3d3.y, vec3d3.z).add(vec3d2);
         }

         list2.add(vec3dArray3);
         vec3d = VectorUtil.rotateXYZ(vec3d, value.i.a(i5, f4), value.b.a(i5, f4), value.d.a(i5, f4));
         vec3d2 = vec3d2.add(vec3d);
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
      drawSegment(bufferBuilder, vec3dArray2, (Vec3d[])list2.get(0), value.h);

      for (int i7 = 0; i7 < value.c - 1; i7++) {
         Vec3d[] vec3dArray4 = (Vec3d[])list2.get(i7);
         Vec3d[] vec3dArray5 = (Vec3d[])list2.get(i7 + 1);
         drawSegment(bufferBuilder, vec3dArray4, vec3dArray5, value.h);
      }

      tessellator.draw();
   }

   static float computeWave(float f, float f5, float f6, int i, float f7) {
      return (float)(Math.sin((double)(f * f5 + f6 * (float)i)) * (double)f7);
   }

   static void drawSegment(BufferBuilder bufferBuilder, Vec3d[] vec3dArray, Vec3d[] vec3dArray2, ColorRGBA color2) {
      bufferBuilder.pos(vec3dArray[1].x, vec3dArray[1].y, vec3dArray[1].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[2].x, vec3dArray[2].y, vec3dArray[2].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[2].x, vec3dArray2[2].y, vec3dArray2[2].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[1].x, vec3dArray2[1].y, vec3dArray2[1].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[0].x, vec3dArray[0].y, vec3dArray[0].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[1].x, vec3dArray[1].y, vec3dArray[1].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[1].x, vec3dArray2[1].y, vec3dArray2[1].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[0].x, vec3dArray2[0].y, vec3dArray2[0].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[2].x, vec3dArray[2].y, vec3dArray[2].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[3].x, vec3dArray[3].y, vec3dArray[3].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[3].x, vec3dArray2[3].y, vec3dArray2[3].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[2].x, vec3dArray2[2].y, vec3dArray2[2].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[0].x, vec3dArray[0].y, vec3dArray[0].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray[3].x, vec3dArray[3].y, vec3dArray[3].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[3].x, vec3dArray2[3].y, vec3dArray2[3].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
      bufferBuilder.pos(vec3dArray2[0].x, vec3dArray2[0].y, vec3dArray2[0].z).color(color2.red, color2.green, color2.blue, color2.alpha).endVertex();
   }

   @FunctionalInterface
   public interface a {
      float a(int var1, float var2);
   }

   public static class b {
      public ColorRGBA h;
      public float e;
      public int c;
      public float g;
      public StrandMeshRenderer.a i;
      public StrandMeshRenderer.a b;
      public StrandMeshRenderer.a d;
      public float f;
      public float a;

      public b(
         ColorRGBA var1,
         float var2,
         int var3,
         float var4,
         StrandMeshRenderer.a var5,
         StrandMeshRenderer.a var6,
         StrandMeshRenderer.a var7,
         float var8,
         float var9
      ) {
         this.h = var1;
         this.e = var2;
         this.c = var3;
         this.g = var4;
         this.i = var5;
         this.b = var6;
         this.d = var7;
         this.f = var8;
         this.a = var9;
      }

      public StrandMeshRenderer.b a() {
         return new StrandMeshRenderer.b(this.h, this.e, this.c, this.g, this.i, this.b, this.d, this.f, this.a);
      }
   }
}
