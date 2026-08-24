package com.trolmastercard.sexmod.item.renderer;

import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.item.ItemDragonStaff;
import com.trolmastercard.sexmod.model.EnderCrystalCubeModel;
import com.trolmastercard.sexmod.model.geo.DragonStaffGeoModel;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MatrixUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.vecmath.Vector2f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

public class DragonStaffItemRenderer extends GeoItemRenderer<ItemDragonStaff> {
   private static final ResourceLocation ENDER_CRYSTAL_TEXTURE = new ResourceLocation("textures/entity/endercrystal/endercrystal.png");
   private final EnderCrystalCubeModel enderCrystalModel = new EnderCrystalCubeModel();
   static final float TILT_ROTATION_SCALE = 10.0F;
   static final float CRYSTAL_HEIGHT = 1.5F;
   static final float CRYSTAL_BASE_SCALE = 0.175F;
   static final float CRYSTAL_SPIN_SPEED = 0.1F;
   static final float MARKER_SCALE = 0.04F;
   static final float ORBIT_SPIN_SPEED = 8.0F;
   static final float MARKER_DISTANCE = 6.0F;
   static final float TARGET_SPREAD = 1.3F;
   static final Vector2f[] MOVEMENT_DIRECTIONS = new Vector2f[]{
      new Vector2f(1.0F, 0.0F),
      new Vector2f(0.0F, 1.0F),
      new Vector2f(0.0F, 0.0F),
      new Vector2f(0.5F, 0.5F),
      new Vector2f(0.75F, 0.25F),
      new Vector2f(0.25F, 0.75F),
      new Vector2f(0.25F, 0.75F)
   };
   static boolean targetingMode = false;
   Minecraft mc;
   Vector2f holderMoveDelta;
   double renderTime = 0.0;
   EntityPlayer holder;
   ItemStack currentStack;
   static HashMap<ItemStack, Vector3f> crystalTilts = new HashMap<>();

   public DragonStaffItemRenderer() {
      super(new DragonStaffGeoModel());
      this.mc = Minecraft.getMinecraft();
   }

   public static boolean isTargetingMode() {
      return targetingMode;
   }

   public static void toggleTargetingMode() {
      targetingMode = !targetingMode;
   }

   public void render(ItemDragonStaff itemDragonStaff, ItemStack itemStack) {
      EntityPlayer player2 = null;

      for (EntityPlayer var5 : this.mc.world.playerEntities) {
         if (var5.inventory.mainInventory.contains(itemStack)) {
            player2 = var5;
            break;
         }

         if (var5.inventory.offHandInventory.contains(itemStack)) {
            player2 = var5;
            break;
         }
      }

      if (player2 != null) {
         double d = player2.posX - player2.lastTickPosX;
         double d4 = player2.posZ - player2.lastTickPosZ;
         double d5 = (Math.PI / 180.0) * (double)player2.rotationYaw;
         this.holderMoveDelta = new Vector2f((float)(d * Math.cos(d5) + d4 * Math.sin(d5)), (float)(-d * Math.sin(d5) + d4 * Math.cos(d5)));
      } else {
         this.holderMoveDelta = new Vector2f(0.0F, 0.0F);
      }

      if (!Minecraft.getMinecraft().isGamePaused()) {
         this.renderTime = (double)((float)Minecraft.getMinecraft().player.ticksExisted + this.mc.getRenderPartialTicks());
      }

      this.currentStack = itemStack;
      this.holder = player2;
      super.render(itemDragonStaff, itemStack);
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f7, float f8, float f9) {
      if ("staff".equals(bone.getName())) {
         GlStateManager.pushMatrix();
         Tessellator.getInstance().draw();
         MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, bone);
         GlStateManager.translate(0.0, 1.5 + 0.001 * Math.sin(0.005 * this.renderTime) + 0.001, 0.0);
         Vector3f vector3f = crystalTilts.get(this.currentStack);
         GlStateManager.scale(this.getCrystalScale(), this.getCrystalScale(), this.getCrystalScale());
         if (vector3f == null) {
            vector3f = new Vector3f(0.0F, 0.0F, 0.0F);
         }

         float f10 = this.holderMoveDelta.x;
         float f11 = this.holder == null ? 0.0F : (float)(this.holder.posY - this.holder.lastTickPosY);
         Vector3f vector3f3 = new Vector3f(f10, f11, this.holderMoveDelta.y);
         vector3f.add(vector3f3);
         GlStateManager.rotate(vector3f.z * 10.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(vector3f.x * 10.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(-vector3f.y * 10.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate((float)(this.renderTime * 0.1F), 1.0F, 1.0F, 1.0F);
         crystalTilts.put(this.currentStack, vector3f);
         this.mc.getTextureManager().bindTexture(ENDER_CRYSTAL_TEXTURE);
         this.enderCrystalModel.render(Minecraft.getMinecraft().player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
         GlStateManager.popMatrix();
         if (this.holder != null) {
            this.renderTribeMarkers();
         }

         this.mc.getTextureManager().bindTexture(new DragonStaffGeoModel().getTextureLocation(null));
         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      }

      super.renderRecursively(bufferBuilder, bone, f, f7, f8, f9);
   }

   void renderTribeMarkers() {
      ArrayList list2 = new ArrayList();
      ArrayList list22 = new ArrayList();

      for (Vector4d var4 : KoboldEntity.tribeWaypoints) {
         list2.add((int)var4.getW());
         list22.add(new Vec3d(var4.getX(), var4.getY(), var4.getZ()));
      }

      if (list2.size() == 0) {
         return;
      }

      if (targetingMode) {
         this.renderTargetingMarkers(list2, list22);
         return;
      }

      this.renderOrbitingMarkers(list2);
   }

   void renderTargetingMarkers(List<Integer> list, List<Vec3d> list2) {
      for (int i = 0; i < list.size(); i++) {
         float f = MathUtil.lerp(this.holder.prevRotationYawHead, this.holder.rotationYawHead, this.mc.getRenderPartialTicks());
         float f3 = MathUtil.lerp(this.holder.prevRotationPitch, this.holder.rotationPitch, this.mc.getRenderPartialTicks());
         Vec3d vec3d = MathUtil.lerp(
            new Vec3d(this.holder.prevPosX, this.holder.prevPosY + (double)this.holder.getEyeHeight(), this.holder.prevPosZ),
            this.holder.getPositionVector().add(0.0, (double)this.holder.getEyeHeight(), 0.0),
            (double)this.mc.getRenderPartialTicks()
         );
         Vec3d vec3d2 = vec3d.subtract((Vec3d)list2.get(i));
         vec3d2 = VectorUtil.rotateYawPitch(vec3d2, -f3, f);
         // BUG (suspected): if the holder stands exactly on a waypoint, d is 0.0 and all
         // three divisions below produce NaN direction components.
         double d = Math.abs(vec3d2.x) + Math.abs(vec3d2.z) + Math.abs(vec3d2.y);
         double d5 = -vec3d2.x / d;
         double d6 = -vec3d2.y / d;
         double d7 = vec3d2.z / d;
         d5 = this.softenDirection(d5);
         d6 = this.softenDirection(d6);
         d7 = this.softenDirection(d7);
         d5 *= 1.3F;
         d6 *= 1.3F;
         d7 *= 1.3F;
         this.renderTargetingMarker((Integer)list.get(i), (float)d5, (float)d6, (float)d7);
      }
   }

   void renderOrbitingMarkers(List<Integer> list) {
      float f = 1.0F / (float)list.size();
      float f3 = 0.0F;

      for (int i = 0; i < list.size(); i++) {
         f3 += f;
         this.renderOrbitingMarker((Integer)list.get(i), 1.0F - f3, 0.0F + f3, (float)MathUtil.lerp(0.8F, 1.2F, (double)i / (double)list.size()));
      }
   }

   double softenDirection(double d) {
      return d * Math.sqrt(1.0 - d * d / 2.0);
   }

   double getCrystalScale() {
      return 0.175F + 0.025 * Math.sin(0.005 * this.renderTime) + 0.025;
   }

   void renderOrbitingMarker(int i, float f, float f4, float f5) {
      this.renderOrbitingMarker(new ItemStack(Blocks.WOOL, 1, i), f, f4, f5);
   }

   void renderTargetingMarker(int i, float f, float f4, float f5) {
      this.renderTargetingMarker(new ItemStack(Blocks.WOOL, 1, i), f, f4, f5);
   }

   void renderTargetingMarker(ItemStack itemStack, float f, float f4, float f5) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0, 1.5 + 0.001 * Math.sin(0.005 * this.renderTime) + 0.001, 0.0);
      GlStateManager.scale(0.04F, 0.04F, 0.04F);
      GlStateManager.translate(f * 6.0F, f4 * 6.0F, f5 * 6.0F);
      this.mc.getItemRenderer().renderItem(Minecraft.getMinecraft().player, itemStack, TransformType.NONE);
      GlStateManager.popMatrix();
   }

   void renderOrbitingMarker(ItemStack itemStack, float f, float f4, float f5) {
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0, 1.5 + 0.001 * Math.sin(0.005 * this.renderTime) + 0.001, 0.0);
      GlStateManager.scale(0.04F, 0.04F, 0.04F);
      GlStateManager.rotate((float)(this.renderTime * 8.0 * (double)f5), 0.0F, f, f4);
      GlStateManager.translate(6.0F, 0.0F, 0.0F);
      this.mc.getItemRenderer().renderItem(Minecraft.getMinecraft().player, itemStack, TransformType.NONE);
      GlStateManager.popMatrix();
   }

}
