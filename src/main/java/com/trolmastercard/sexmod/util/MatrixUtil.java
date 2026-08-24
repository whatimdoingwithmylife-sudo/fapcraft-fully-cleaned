package com.trolmastercard.sexmod.util;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import javax.vecmath.Matrix4f;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.util.MatrixStack;

public class MatrixUtil {
   public static final float[] matrixArray = new float[16];
   public static final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);
   private static final Matrix4f tempMatrix = new Matrix4f();

   public static void applyBoneTransform(MatrixStack matrixStack, GeoBone bone) {
      tempMatrix.set(matrixStack.getModelMatrix());
      tempMatrix.transpose();
      storeMatrix(matrixArray, tempMatrix);
      ((Buffer)matrixBuffer).clear();
      matrixBuffer.put(matrixArray);
      ((Buffer)matrixBuffer).flip();
      GlStateManager.multMatrix(matrixBuffer);
      GlStateManager.translate(bone.rotationPointX / 16.0F, bone.rotationPointY / 16.0F, bone.rotationPointZ / 16.0F);
   }

   public static void storeMatrix(float[] value, Matrix4f matrix4f) {
      value[0] = matrix4f.m00;
      value[1] = matrix4f.m01;
      value[2] = matrix4f.m02;
      value[3] = matrix4f.m03;
      value[4] = matrix4f.m10;
      value[5] = matrix4f.m11;
      value[6] = matrix4f.m12;
      value[7] = matrix4f.m13;
      value[8] = matrix4f.m20;
      value[9] = matrix4f.m21;
      value[10] = matrix4f.m22;
      value[11] = matrix4f.m23;
      value[12] = matrix4f.m30;
      value[13] = matrix4f.m31;
      value[14] = matrix4f.m32;
      value[15] = matrix4f.m33;
   }

   public static Matrix4f multiply(Matrix4f matrix4f, Matrix4f matrix4f2) {
      Matrix4f matrix4f3 = (Matrix4f)matrix4f2.clone();
      matrix4f3.mul(matrix4f);
      return matrix4f3;
   }
}
