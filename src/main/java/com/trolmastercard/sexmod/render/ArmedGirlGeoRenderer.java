package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.util.MatrixUtil;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;

public abstract class ArmedGirlGeoRenderer<G extends RandomizedAppearanceGirlEntity> extends GirlGeoRenderer<G> {
   protected static final Vec3i DEFAULT_BONE_COLOR = new Vec3i(255, 255, 255);
   static HashMap<Integer, Vec3i> boneColorCache = new HashMap<>();

   public ArmedGirlGeoRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   public static void clearBoneColorCache() {
      boneColorCache.clear();
   }

   protected Vec3i getBoneColor(GeoBone bone) {
      String string = bone.getName();
      int i = string.hashCode() + this.girl.getPersistentID().hashCode();
      Vec3i vec3i = boneColorCache.get(i);

      if (vec3i != null) {
         return vec3i;
      }

      vec3i = this.computeBoneColor(string);
      boneColorCache.put(i, vec3i);
      return vec3i;
   }

   protected abstract Vec3i computeBoneColor(String var1);

   protected static void showChildBone(GeoBone bone, int i) {
      List list = bone.childBones;

      for (int i3 = 0; i3 < list.size(); i3++) {
         GeoBone bone2 = (GeoBone)list.get(i3);
         if (i == i3) {
            bone2.setHidden(false);
            return;
         }
      }
   }

   @Override
   protected void renderHeldItem(BufferBuilder bufferBuilder, GeoBone bone) {
      ItemStack itemStack = this.resolveHeldItem(null);
      // BUGFIX (R-b): validate itemStack before using it; getItemRotation() used to be called
      // with a null stack, which can NPE in subclass implementations.
      if (itemStack == null) {
         return;
      }

      float f = this.getItemRenderScale();
      Vec3d vec3d = this.getItemRotation(itemStack);
      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, bone);
      GL11.glEnable(2896);
      GlStateManager.scale(f, f, f);
      GlStateManager.rotate((float)vec3d.x, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate((float)vec3d.y, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate((float)vec3d.z, 0.0F, 0.0F, 1.0F);
      Minecraft.getMinecraft().getItemRenderer().renderItem(this.girl, itemStack, TransformType.THIRD_PERSON_RIGHT_HAND);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GL11.glDisable(2896);
      GlStateManager.popMatrix();
   }

   protected float getItemRenderScale() {
      return 1.0F;
   }

   protected Vec3d getItemRotation(ItemStack itemStack) {
      return new Vec3d(-90.0, 0.0, 0.0);
   }

   protected static GeoBone selectChildBone(GeoBone bone, int i) {
      List list = bone.childBones;
      GeoBone bone2 = null;
      list.sort(Comparator.comparingDouble(GeoBone::getPivotY));

      for (int i3 = 0; i3 < list.size(); i3++) {
         GeoBone bone3 = (GeoBone)list.get(i3);
         if (i == i3) {
            bone2 = bone3;
            bone3.setHidden(false);
         } else {
            bone3.setHidden(true);
         }
      }

      return bone2;
   }

   protected Vec3i adjustBoneColor(Vec3i vec3i) {
      return vec3i;
   }

   @Override
   public void renderBoneRecursively(BufferBuilder bufferBuilder, GeoBone geoBone, float f, float f2, float f3, float f4, double d) {
      if (((RandomizedAppearanceGirlEntity)this.girl).world instanceof DummyWorldClient) {
         return;
      }

      String string = geoBone.getName();
      if (string.equals("weapon")) {
         this.renderHeldItem(bufferBuilder, geoBone);
      }

      if (string.equals("itemRenderer") && ((RandomizedAppearanceGirlEntity)this.girl).getCurrentAction() == SexAction.PAYMENT) {
         this.renderActionItems(bufferBuilder, geoBone);
      }

      this.handleBone(bufferBuilder, geoBone.getName(), geoBone);
       MATRIX_STACK.push();
       MATRIX_STACK.translate(geoBone);
       MATRIX_STACK.moveToPivot(geoBone);
       MATRIX_STACK.rotate(geoBone);
       MATRIX_STACK.scale(geoBone);
       MATRIX_STACK.moveBackFromPivot(geoBone);
       if (!geoBone.isHidden) {
           for (GeoCube object : geoBone.childCubes) {
               MATRIX_STACK.push();
               GlStateManager.pushMatrix();
               this.currentBone = geoBone;
               this.renderTintedCube(bufferBuilder, object, geoBone, f, f2, f3, f4, d);
               GlStateManager.popMatrix();
               MATRIX_STACK.pop();
           }
           for (GeoBone geoBone2 : geoBone.childBones) {
               this.renderBoneRecursively(bufferBuilder, geoBone2, f, f2, f3, f4, d);
           }
       }
       MATRIX_STACK.pop();
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f5, float f6, float f7) {
      this.renderBoneRecursively(bufferBuilder, bone, f, f5, f6, f7, 0.0);
   }

   public void renderTintedCube(BufferBuilder bufferBuilder, GeoCube geoCube, GeoBone geoBone, float f, float f2, float f3, float f4, double d) {
      MATRIX_STACK.moveToPivot(geoCube);
      MATRIX_STACK.rotate(geoCube);
      MATRIX_STACK.moveBackFromPivot(geoCube);
      for (GeoQuad geoQuad : geoCube.quads) {
         if (geoQuad == null) {
            continue;
         }

         Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
         MATRIX_STACK.getNormalMatrix().transform((Tuple3f)vector3f);
         if ((geoCube.size.y == 0.0F || geoCube.size.z == 0.0F) && vector3f.getX() < 0.0F) {
            vector3f.x *= -1.0F;
         }

         if ((geoCube.size.x == 0.0F || geoCube.size.z == 0.0F) && vector3f.getY() < 0.0F) {
            vector3f.y *= -1.0F;
         }

         if ((geoCube.size.x == 0.0F || geoCube.size.y == 0.0F) && vector3f.getZ() < 0.0F) {
            vector3f.z *= -1.0F;
         }

         Vec3i vec3i = this.getBoneColor(geoBone);
           vec3i = this.adjustBoneColor(vec3i);
           Vec3d vec3d = JigglePhysicsHelper.getTintedColor(this, geoBone, new Vec3d((float)vec3i.getX() / 255.0f, (float)vec3i.getY() / 255.0f, (float)vec3i.getZ() / 255.0f), vector3f);
           for (GeoVertex geoVertex : geoQuad.vertices) {
               Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
               MATRIX_STACK.getModelMatrix().transform((Tuple4f)vector4f);
               bufferBuilder.pos(vector4f.getX(), vector4f.getY(), vector4f.getZ()).tex((double)geoVertex.textureU + d, geoVertex.textureV).color((float)vec3d.x, (float)vec3d.y, (float)vec3d.z, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
           }
       }
   }

}
