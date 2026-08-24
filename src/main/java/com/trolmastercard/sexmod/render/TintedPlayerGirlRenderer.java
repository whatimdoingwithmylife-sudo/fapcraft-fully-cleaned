package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemShield;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public abstract class TintedPlayerGirlRenderer extends PlayerGirlGeoRenderer {
   protected static final Vec3i DEFAULT_BONE_COLOR = new Vec3i(255, 255, 255);
   static HashMap<Integer, Vec3i> boneColorCache = new HashMap<>();

   public TintedPlayerGirlRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel) {
      super(renderManager, animatedGeoModel);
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

   protected void showChildBone(GeoBone bone, int i) {
      List list = bone.childBones;

      for (int i3 = 0; i3 < list.size(); i3++) {
         GeoBone bone2 = (GeoBone)list.get(i3);
         if (i == i3) {
            bone2.setHidden(false);
            return;
         }
      }
   }

   protected float getItemRenderScale() {
      return 1.0F;
   }

   protected Vec3d getItemRotation(ItemStack itemStack) {
      return new Vec3d(-90.0, 0.0, 0.0);
   }

   protected GeoBone selectChildBone(GeoBone bone, int i) {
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
   public void renderRecursively(BufferBuilder var1_1, GeoBone var2_2, float var3_3, float var4_4, float var5_5, float var6_6) {
      String var7_7 = var2_2.getName();
      if (this.sneaking) {
         if (var7_7.equals("upperBody")) {
            var2_2.setRotationX(var2_2.getRotationX() - 0.5f);
         }
         if (var7_7.equals("head")) {
            var2_2.setRotationX(var2_2.getRotationX() + 0.5f);
         }
         if (var7_7.equals("legL") || var7_7.equals("legR")) {
            var2_2.setPositionZ(var2_2.getPositionZ() + 1.0f);
         }
      }
      if (var7_7.equals("head")) {
         this.renderElytra(var1_1, var2_2, Color.ofRGB(var3_3, var4_4, var5_5));
      }
      this.adjustBone(var7_7, var2_2);
      this.renderBoneExtras(var7_7, var2_2, this.playerGirl, var1_1);
      if (this.usingItem && (this.mainhandStack.getItem() instanceof ItemBow || this.offhandStack.getItem() instanceof ItemBow)) {
         if (var7_7.equals("armR")) {
            var2_2.setRotationX(var2_2.getRotationX() - this.girl.rotationPitch / 50.0f);
         }
         if (var7_7.equals("armL")) {
            var2_2.setRotationY(var2_2.getRotationY() - this.girl.rotationPitch / 50.0f);
         }
         // BUG (suspected): this mainhand/offhand swap runs for EVERY bone while a bow is used,
         // so the rendered stack depends on the parity of bones processed before "weapon"/"offhand"
         // are reached. The original intent was probably a single swap per frame.
         if (this.offhandStack.getItem() instanceof ItemBow) {
            ItemStack var8_8 = this.offhandStack;
            this.offhandStack = this.mainhandStack;
            this.mainhandStack = var8_8;
         }
      }
      if (this.usingItem && this.mainhandStack.getItem() instanceof ItemShield) {
         if (var7_7.equals("armR")) {
            var2_2.setRotationZ(0.0f);
            var2_2.setRotationX(0.5f);
         } else if (this.offhandStack.getItem() instanceof ItemShield && var7_7.equals("armL")) {
            var2_2.setRotationZ(0.0f);
            var2_2.setRotationX(0.5f);
         }
      }
      if (var7_7.equals("weapon") && !this.mainhandStack.isEmpty()) {
         this.renderItemInHand(var1_1, var2_2, false);
      }
      if (var7_7.equals("offhand") && !this.offhandStack.isEmpty()) {
         this.renderItemInHand(var1_1, var2_2, true);
      }
      TintedPlayerGirlRenderer.MATRIX_STACK.push();
      TintedPlayerGirlRenderer.MATRIX_STACK.translate(var2_2);
      TintedPlayerGirlRenderer.MATRIX_STACK.moveToPivot(var2_2);
      TintedPlayerGirlRenderer.MATRIX_STACK.rotate(var2_2);
      TintedPlayerGirlRenderer.MATRIX_STACK.scale(var2_2);
      TintedPlayerGirlRenderer.MATRIX_STACK.moveBackFromPivot(var2_2);
      if ("Head2".equals(var7_7) && !this.shouldRenderHead2()) {
         TintedPlayerGirlRenderer.MATRIX_STACK.pop();
         return;
      }
      if (("neck".equals(var7_7) || "head".equals(var7_7)) && !this.shouldRenderHead()) {
         TintedPlayerGirlRenderer.MATRIX_STACK.pop();
         return;
      }
      if (!var2_2.isHidden) {
         Vector4f var8_8 = this.getBoneTint(var7_7, var3_3, var4_4, var5_5);
         var3_3 = var8_8.x;
         var4_4 = var8_8.y;
         var5_5 = var8_8.z;
         double var9_10 = var8_8.w;
         if (!this.hiddenBones.contains(var7_7)) {
            for (Object var12_12 : var2_2.childCubes) {
               TintedPlayerGirlRenderer.MATRIX_STACK.push();
               GlStateManager.pushMatrix();
               this.currentBone = var2_2;
               this.renderTintedCube(var1_1, (GeoCube)var12_12, var2_2, var3_3, var4_4, var5_5, var6_6, var9_10);
               GlStateManager.popMatrix();
               TintedPlayerGirlRenderer.MATRIX_STACK.pop();
            }
         }
         for (Object var12_12 : var2_2.childBones) {
            if (var9_10 == 0.0) {
               this.renderRecursively(var1_1, (GeoBone)var12_12, var3_3, var4_4, var5_5, var6_6);
            } else {
               this.renderBoneRecursively(var1_1, (GeoBone)var12_12, var3_3, var4_4, var5_5, var6_6, var9_10);
            }
         }
      }
      try {
         TintedPlayerGirlRenderer.MATRIX_STACK.pop();
      }
      catch (IllegalStateException var8_9) {
         // BUG (suspected): IllegalStateException swallowed by ZKM; hides MATRIX_STACK push/pop
         // imbalance instead of letting it surface during rendering.
      }
   }

   public void renderTintedCube(BufferBuilder bufferBuilder, GeoCube geoCube, GeoBone geoBone, float f, float f2, float f3, float f4, double d) {
      MATRIX_STACK.moveToPivot(geoCube);
      MATRIX_STACK.rotate(geoCube);
      MATRIX_STACK.moveBackFromPivot(geoCube);
      for (GeoQuad geoQuad : geoCube.quads) {
         if (geoQuad == null) continue;
         Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
         MATRIX_STACK.getNormalMatrix().transform((Tuple3f)vector3f);
         if (geoCube.size.y == 0.0f || geoCube.size.z == 0.0f) {
            if (vector3f.getX() < 0.0f) {
               vector3f.x *= -1.0f;
            }
         }
         if (geoCube.size.x == 0.0f || geoCube.size.z == 0.0f) {
            if (vector3f.getY() < 0.0f) {
               vector3f.y *= -1.0f;
            }
         }
         if (geoCube.size.x == 0.0f || geoCube.size.y == 0.0f) {
            if (vector3f.getZ() < 0.0f) {
               vector3f.z *= -1.0f;
            }
         }
         Vec3d vec3d;
         if (this.isArmorBone(geoBone.getName())) {
            vec3d = new Vec3d(f, f2, f3);
         } else {
            Vec3i vec3i = this.getBoneColor(geoBone);
            vec3i = this.adjustBoneColor(vec3i);
            vec3d = JigglePhysicsHelper.getTintedColor(this, geoBone, new Vec3d((float)vec3i.getX() / 255.0f, (float)vec3i.getY() / 255.0f, (float)vec3i.getZ() / 255.0f), vector3f);
         }
         for (GeoVertex geoVertex : geoQuad.vertices) {
            Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
            MATRIX_STACK.getModelMatrix().transform((Tuple4f)vector4f);
            bufferBuilder.pos((double)vector4f.getX(), (double)vector4f.getY(), (double)vector4f.getZ()).tex((double)geoVertex.textureU + d, (double)geoVertex.textureV).color((float)vec3d.x, (float)vec3d.y, (float)vec3d.z, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
         }
      }
   }

   protected boolean isArmorBone(String string) {
      return string.startsWith("armor");
   }

}
