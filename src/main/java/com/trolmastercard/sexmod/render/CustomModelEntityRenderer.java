package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.data.GirlUuidRegistry;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UploadModelStringPacket;
import com.trolmastercard.sexmod.render.util.GirlFloatFunction;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.WorldUtil;
import net.minecraft.util.math.BlockPos;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;
import software.bernie.geckolib3.util.MatrixStack;
import com.trolmastercard.sexmod.client.gui.CharacterCustomizationScreen;
import com.trolmastercard.sexmod.custommodel.CustomModelLighting;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import org.lwjgl.opengl.GL11;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;

public class CustomModelEntityRenderer extends GeoEntityRenderer<CustomModelEntity> {
   public static final float GUI_PARTIAL_TICKS = 1.876945F;
   public static final float GUI_PREVIEW_PARTIAL_TICKS = 2.876945F;
   Minecraft mc;
   CustomModelEntity currentEntity = null;
   CustomModelManager.b currentModel = null;
   HashMap<String, String> legBoneRemap = new HashMap<>();
   HashMap<String, String> armBoneRemap = new HashMap<>();
   HashMap<String, GirlFloatFunction> lowerArmJiggleFunctions = new HashMap<>();
   public static boolean forceNextRender = false;
   Vec3d lightColor = new Vec3d(1.0, 1.0, 1.0);
   Vec3d lightDirection;

   public CustomModelEntityRenderer(RenderManager renderManager, AnimatedGeoModel<CustomModelEntity> animatedGeoModel) {
      super(renderManager, animatedGeoModel);
      this.mc = Minecraft.getMinecraft();
      this.initBoneRemaps();
   }

   void initBoneRemaps() {
      this.legBoneRemap.put("customLegL", "legL");
      this.legBoneRemap.put("customShinL", "shinL");
      this.legBoneRemap.put("customLegR", "legR");
      this.legBoneRemap.put("customShinR", "shinR");
      this.armBoneRemap.put("top", "upperBody");
      this.armBoneRemap.put("customArmL", "armL");
      this.armBoneRemap.put("customLowerArmL", "lowerArmL");
      this.armBoneRemap.put("customArmR", "armR");
      this.armBoneRemap.put("customLowerArmR", "lowerArmR");
      this.lowerArmJiggleFunctions.put("lowerArmR", var0 -> AngleUtil.toRadians(var0.getRightArmAngle()));
      this.lowerArmJiggleFunctions.put("lowerArmL", var0 -> AngleUtil.toRadians(var0.getLeftArmAngle()));
   }

   boolean removeUnavailableModel(CustomModelEntity customModelEntity) {
      String string = customModelEntity.getModelName();

      if (customModelEntity.hasDirectBone) {
         return false;
      }

      if (CustomModelManager.isModelRegistered(string)) {
         return false;
      }

      if (CustomModelManager.getCurrentServerIp() != null) {
         return true;
      }

      UUID uuid = customModelEntity.getOwnerUuid();
      GirlEntity girl = GirlEntity.getGirlByUuidClient(uuid);

      if (girl == null) {
         return true;
      }

      HashSet set = girl.getCustomModelNames();
      set.remove(string);
      String string2 = GirlEntity.encodeModelSet(set);
      ModNetwork.network.sendToServer(new UploadModelStringPacket(string2, customModelEntity.getOwnerUuid()));
      return true;
   }

   @SideOnly(Side.CLIENT)
   public static void renderAttachedCustomModels(GirlEntity girl, float f) {
      if (girl.isDead) {
         return;
      }

      if (!girl.world.isRemote) {
         return;
      }

      if (!girl.shouldRenderCustomModels()) {
         return;
      }

      RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();

      for (String var4 : girl.getCustomModelNames()) {
         CustomModelEntity customModelEntity = new CustomModelEntity(girl.world, girl.getGirlUuid(), var4);
         forceNextRender = true;
         renderManager.renderEntity(customModelEntity, 0.0, 0.0, 0.0, 0.0F, f, false);
      }
   }

   public boolean shouldRender(CustomModelEntity customModelEntity, ICamera iCamera, double d, double d4, double d5) {
      return super.shouldRender(customModelEntity, iCamera, d, d4, d5);
   }

   boolean shouldRenderPass(float f) {
      if (f == GUI_PREVIEW_PARTIAL_TICKS) {
         return true;
      }

      if (f == GUI_PARTIAL_TICKS) {
         return true;
      }

      if (forceNextRender) {
         forceNextRender = false;
         return true;
      } else {
         return false;
      }

   }

   void setupLighting(CustomModelManager.b value, CustomModelEntity customModelEntity, float f) {
      if (value == null || value.getLighting() == CustomModelLighting.DEFAULT) {
         this.lightDirection = null;
         return;
      }

      GL11.glDisable(2896);
      this.lightDirection = value.getLighting() == CustomModelLighting.SEXMOD ? WorldUtil.getLightDirection(customModelEntity, f) : null;
   }

   public void doRender(CustomModelEntity customModelEntity, double d, double d2, double d3, float f, float f2) {
      if (!this.shouldRenderPass(f2)) {
         return;
      }

      if (CustomModelManager.modelLoadFailed) {
         return;
      }

      if (this.removeUnavailableModel(customModelEntity)) {
         return;
      }

      customModelEntity.matrixStack = new MatrixStack();
      CustomModelManager.b b2 = CustomModelManager.getModelData(customModelEntity.getModelName());
      this.currentEntity = customModelEntity;
      this.currentModel = b2;
      this.setupLighting(b2, customModelEntity, f2);
      if (f2 == GUI_PARTIAL_TICKS || f2 == GUI_PREVIEW_PARTIAL_TICKS) {
         this.lightColor = new Vec3d(1.0, 1.0, 1.0);
         super.doRender(customModelEntity, d, d2, d3, f, f2);
         GL11.glEnable(2896);
         return;
      }

      UUID uUID = customModelEntity.getOwnerUuid();
      if (uUID == null) {
         return;
      }

      GirlEntity girlEntity2 = GirlEntity.getGirlByUuidClient(uUID);
      if (girlEntity2 == null) {
         return;
      }

      if (b2 != null && !b2.isEnabledWhenNude() && girlEntity2.getCurrentModel() == 0) {
         return;
      }

      EntityLivingBase girlEntity;
      if (!(girlEntity2 instanceof PlayerGirlEntity)) {
         girlEntity = girlEntity2;
      } else {
         UUID ownerUuid = ((PlayerGirlEntity)girlEntity2).getOwnerUuid();
         if (ownerUuid == null) {
            return;
         }

         EntityPlayer player = customModelEntity.world.getPlayerEntityByUUID(ownerUuid);
         girlEntity = player == null ? girlEntity2 : player;
      }

      Vec3d renderPosition = girlEntity2.getCustomModelRenderPosition(this.mc, customModelEntity, girlEntity, f2);
      BlockPos blockPos = new BlockPos(Math.floor(girlEntity.posX), Math.floor(girlEntity.posY), Math.floor(girlEntity.posZ));
      int n = girlEntity.world.getLight(blockPos, true);
      Vec3d vec3d = new Vec3d(1.0, 1.0, 1.0);
      float f3 = MiscUtil.clamp(n, 10.0f, 15.0f) / 15.0f;
      this.lightColor = new Vec3d(vec3d.x * (double)f3, vec3d.y * (double)f3, vec3d.z * (double)f3);
      GlStateManager.pushMatrix();
      GlStateManager.translate(renderPosition.x, renderPosition.y, renderPosition.z);
      if (girlEntity2.shouldBeAtTargetPos()) {
         GlStateManager.rotate(girlEntity2.getSyncedYaw().floatValue(), 0.0f, 1.0f, 0.0f);
      }

      super.doRender(customModelEntity, 0.0, 0.0, 0.0, f, f2);
      GlStateManager.popMatrix();
      GL11.glEnable(2896);
   }

   public static Vec3d calculateRenderOffset(Minecraft minecraft, CustomModelEntity customModelEntity, EntityLivingBase livingBase, GirlEntity girl, float f) {
      Vec3d vec3d;
      if (girl.shouldBeAtTargetPos()) {
         Vec3d vec3d2 = girl.getTargetPosition();
         float f3 = girl.getSyncedYaw();
         customModelEntity.prevPosX = vec3d2.x;
         customModelEntity.prevPosY = vec3d2.y;
         customModelEntity.prevPosZ = vec3d2.z;
         customModelEntity.lastTickPosX = vec3d2.x;
         customModelEntity.lastTickPosY = vec3d2.y;
         customModelEntity.lastTickPosZ = vec3d2.z;
         customModelEntity.posX = vec3d2.x;
         customModelEntity.posY = vec3d2.y;
         customModelEntity.posZ = vec3d2.z;
         customModelEntity.rotationYaw = f3;
         customModelEntity.prevRotationYaw = f3;
         customModelEntity.rotationYawHead = f3;
         customModelEntity.prevRotationYawHead = f3;
         customModelEntity.renderYawOffset = f3;
         customModelEntity.prevRenderYawOffset = f3;
         customModelEntity.rotationPitch = f3;
         customModelEntity.prevRotationPitch = f3;
         vec3d = vec3d2;
      } else {
         customModelEntity.rotationYaw = livingBase.rotationYaw;
         customModelEntity.prevRotationYaw = livingBase.prevRotationYaw;
         customModelEntity.rotationYawHead = livingBase.rotationYawHead;
         customModelEntity.prevRotationYawHead = livingBase.prevRotationYawHead;
         customModelEntity.renderYawOffset = livingBase.renderYawOffset;
         customModelEntity.prevRenderYawOffset = livingBase.prevRenderYawOffset;
         customModelEntity.rotationPitch = livingBase.rotationPitch;
         customModelEntity.prevRotationPitch = livingBase.prevRotationPitch;
         customModelEntity.prevPosX = livingBase.prevPosX;
         customModelEntity.prevPosY = livingBase.prevPosY;
         customModelEntity.prevPosZ = livingBase.prevPosZ;
         customModelEntity.lastTickPosX = livingBase.lastTickPosX;
         customModelEntity.lastTickPosY = livingBase.lastTickPosY;
         customModelEntity.lastTickPosZ = livingBase.lastTickPosZ;
         customModelEntity.posX = livingBase.posX;
         customModelEntity.posY = livingBase.posY;
         customModelEntity.posZ = livingBase.posZ;
         vec3d = MathUtil.lerp(new Vec3d(livingBase.lastTickPosX, livingBase.lastTickPosY, livingBase.lastTickPosZ), livingBase.getPositionVector(), (double)f);
      }

      EntityPlayerSP playerSp = minecraft.player;
      Vec3d vec3d3 = MathUtil.lerp(new Vec3d(playerSp.lastTickPosX, playerSp.lastTickPosY, playerSp.lastTickPosZ), playerSp.getPositionVector(), (double)f);
      return vec3d.subtract(vec3d3);
   }

   public void render(GeoModel geoModel, CustomModelEntity customModelEntity, float f, float f6, float f7, float f8, float f9) {
      GlStateManager.disableCull();
      GlStateManager.enableRescaleNormal();
      BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      for (GeoBone var10 : geoModel.topLevelBones) {
         if (f != 1.876945F) {
            this.applyBoneTransform(customModelEntity, var10, f);
         }

         customModelEntity.matrixStack.translate(-var10.getPivotX() / 16.0F, -var10.getPivotY() / 16.0F, -var10.getPivotZ() / 16.0F);
         this.renderRecursively(bufferBuilder, var10, f6, f7, f8, f9);
      }

      Tessellator.getInstance().draw();
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableCull();
   }

   EntityLivingBase getTransformSourceEntity(CustomModelEntity customModelEntity) {
      GirlEntity girl = this.getGirlEntity(customModelEntity);

      if (girl == null) {
         return null;
      }

      if (!(girl instanceof PlayerGirlEntity)) {
         return girl;
      }

      EntityPlayer player = customModelEntity.world.getPlayerEntityByUUID(((PlayerGirlEntity)girl).getOwnerUuid());
      return player == null ? girl : player;
   }

   GirlEntity getGirlEntity(CustomModelEntity customModelEntity) {
      UUID uuid = customModelEntity.getOwnerUuid();
      GirlEntity girl = GirlUuidRegistry.get(uuid);

      if (girl != null) {
         return girl;
      }

      return GirlEntity.getGirlByUuidClient(uuid);
   }

   void applyBoneTransform(CustomModelEntity customModelEntity, GeoBone bone, float f) {
      String string = this.getMappedBoneName(customModelEntity);

      if (string == null) {
         return;
      }

      this.applyBoneTransform(customModelEntity, bone, f, string);
   }

   void applyBoneTransform(CustomModelEntity customModelEntity, GeoBone geoBone, float f, String string) {
      GirlEntity girlEntity = this.getGirlEntity(customModelEntity);
      EntityLivingBase entityLivingBase = this.getTransformSourceEntity(customModelEntity);
      // BUG (suspected): girlEntity can be null here (owner girl despawned / not yet synced),
      // which makes getBoneMatrix(...) throw an NPE.
      customModelEntity.matrixStack = girlEntity.getBoneMatrix(string, false);
      if (!(customModelEntity.hasDirectBone && f == GUI_PREVIEW_PARTIAL_TICKS)) {
         return;
      }

      customModelEntity.matrixStack.scale(0.5f, 0.5f, 0.5f);
      customModelEntity.matrixStack.rotateY((float)Math.toRadians(-CharacterCustomizationScreen.previewRotation));
   }

   String getMappedBoneName(CustomModelEntity customModelEntity) {
      if (customModelEntity.hasDirectBone) {
         return customModelEntity.directBone.boneName;
      }

      CustomModelManager.b var2 = CustomModelManager.getModelData(customModelEntity.getModelName());

      if (var2 == null) {
         return null;
      }

      if (CustomModelBone.CUSTOM_BONE.equals(var2.getWearType())) {
         return var2.getCustomBoneName();
      }

      return var2.getWearType().boneName;
   }

   @Override
   public void renderRecursively(BufferBuilder bufferBuilder, GeoBone bone, float f, float f5, float f6, float f7) {
      this.currentEntity.matrixStack.push();
      this.currentEntity.matrixStack.translate(bone);
      this.currentEntity.matrixStack.moveToPivot(bone);
      this.currentEntity.matrixStack.rotate(bone);
      this.currentEntity.matrixStack.scale(bone);
      this.currentEntity.matrixStack.moveBackFromPivot(bone);
      if (!bone.isHidden()) {
         for (GeoCube var8 : bone.childCubes) {
            this.currentEntity.matrixStack.push();
            GlStateManager.pushMatrix();
            this.renderCube(bufferBuilder, var8, f, f5, f6, f7);
            GlStateManager.popMatrix();
            this.currentEntity.matrixStack.pop();
         }
      }

      if (!bone.childBonesAreHiddenToo()) {
         for (GeoBone var11 : bone.childBones) {
            this.renderRecursively(bufferBuilder, var11, f, f5, f6, f7);
         }
      }

      try {
         this.currentEntity.matrixStack.pop();
      } catch (IllegalStateException illegalStateException) {
         // BUG (suspected): IllegalStateException swallowed by ZKM; hides matrix stack push/pop
         // imbalance instead of letting it surface during rendering.
      }
   }

   @Override
   public void renderCube(BufferBuilder bufferBuilder, GeoCube geoCube, float f, float f2, float f3, float f4) {
      this.currentEntity.matrixStack.moveToPivot(geoCube);
      this.currentEntity.matrixStack.rotate(geoCube);
      this.currentEntity.matrixStack.moveBackFromPivot(geoCube);
      for (GeoQuad geoQuad : geoCube.quads) {
         if (geoQuad == null) {
            continue;
         }

         Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
         this.currentEntity.matrixStack.getNormalMatrix().transform((Tuple3f)vector3f);
         if ((geoCube.size.y == 0.0f || geoCube.size.z == 0.0f) && vector3f.getX() < 0.0f) {
            vector3f.x *= -1.0f;
         }

         if ((geoCube.size.x == 0.0f || geoCube.size.z == 0.0f) && vector3f.getY() < 0.0f) {
            vector3f.y *= -1.0f;
         }

         if ((geoCube.size.x == 0.0f || geoCube.size.y == 0.0f) && vector3f.getZ() < 0.0f) {
            vector3f.z *= -1.0f;
         }

         if (this.lightDirection != null) {
                this.lightColor = JigglePhysicsHelper.computeTint(this.lightColor, vector3f, this.lightDirection);
            }

           for (GeoVertex geoVertex : geoQuad.vertices) {
               Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
               this.currentEntity.matrixStack.getModelMatrix().transform((Tuple4f)vector4f);
               bufferBuilder.pos(vector4f.getX(), vector4f.getY(), vector4f.getZ()).tex(geoVertex.textureU, geoVertex.textureV).color((float)this.lightColor.x, (float)this.lightColor.y, (float)this.lightColor.z, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
           }
       }
   }

}
