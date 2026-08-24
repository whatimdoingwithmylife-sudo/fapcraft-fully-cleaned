package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.IGalath;
import com.trolmastercard.sexmod.item.renderer.GalathCoinItemRenderer;
import com.trolmastercard.sexmod.model.geo.GalathGeoModel;
import com.trolmastercard.sexmod.model.geo.ManglelieGeoModel;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.BoneQuadPositions;
import com.trolmastercard.sexmod.render.util.IBoneTintFilter;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import com.trolmastercard.sexmod.render.util.StrandMeshRenderer;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.ColorRGBA;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MatrixUtil;
import com.trolmastercard.sexmod.util.MiscUtil;
import com.trolmastercard.sexmod.util.VectorUtil;
import com.trolmastercard.sexmod.util.YawPitch;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;

public class GalathNpcRenderer extends GirlGeoRenderer<GalathEntity> implements IBoneTintFilter {
   public static final int STAR_SPIKE_COUNT = 14;
   public static final HashSet<String> EXCLUDED_BONES = new HashSet<>(
      Arrays.asList(
         "static",
         "turnable",
         "slip",
         "boobs",
         "booty",
         "vagina",
         "fuckhole",
         "futaBallLR",
         "futaBallLL",
         "coin",
         "pentagram"
      )
   );
   public static final FloatVec3 ZERO_OFFSET = new FloatVec3(0.0F, 0.0F, 0.0F);
   static final ColorRGBA STRAND_COLOR = new ColorRGBA(152, 45, 62, 255);
   static final ColorRGBA HAIR_STRAND_COLOR = new ColorRGBA(84, 66, 88, 255);
   static final YawPitch STAR_ROTATION_RATE_SLOW = new YawPitch(0.25F, 0.125F);
   static final YawPitch STAR_ROTATION_RATE_FAST = new YawPitch(0.375F, 0.125F);
   static final float STAR_ROTATION_STEP = 0.125F;
   static final ResourceLocation STAR_TEXTURE = new ResourceLocation("sexmod", "textures/star.png");
   static final int COIN_GLOW_START_TICK = 105;
   static final int COIN_GLOW_END_TICK = 125;
   static final float HAIR_STRAND_TOP_WIDTH = 0.0296875F;
   static final float HAIR_STRAND_BOTTOM_WIDTH = 0.06484375F;
   static final float HAIR_STRAND_TOP_HEIGHT = 0.026124999F;
   static final float HAIR_STRAND_BOTTOM_HEIGHT = 0.0570625F;
   static final StrandMeshRenderer.b WING_STRANDS_OPEN = new StrandMeshRenderer.b(
      STRAND_COLOR,
      0.1F,
      12,
      0.035F,
      (var0, var1) -> (float)(Math.sin((double)var1 * 0.3 + -0.2 * (double)var0) * 15.0),
      (var0, var1) -> (float)(Math.sin((double)var1 * -0.15 + -0.2 * (double)var0) * 3.0),
      (var0, var1) -> 0.0F,
      0.03F,
      0.005F
   );
   static final StrandMeshRenderer.b WING_STRANDS_CLOSED = new StrandMeshRenderer.b(
      STRAND_COLOR,
      0.0F,
      12,
      0.0F,
      (var0, var1) -> (float)(Math.sin((double)var1 * 0.3 + -0.2 * (double)var0) * 15.0),
      (var0, var1) -> (float)(Math.sin((double)var1 * -0.15 + -0.2 * (double)var0) * 3.0),
      (var0, var1) -> 0.0F,
      0.03F,
      0.005F
   );
   boolean excludedBonesInitialized = false;
   float cachedRenderYaw = 0.0F;

   public GalathNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   // NOTE: In the original obfuscated jar, these three overrides had their logic in
   // ZKM-renamed helper methods (applySyncedYawForRun / applySyncedYawForMasturbate /
   // getRenderOffset), reached via compiler bridges. Restored here as direct overrides
   // — the pre-obfuscation structure.
   @Override
   protected Vec3d adjustRenderOffset(GalathEntity galathEntity, float f, Vec3d vec3d) {
      if (galathEntity.getCurrentAction() == SexAction.RUN) {
         float f3 = galathEntity.getSyncedYaw();
         galathEntity.rotationYaw = f3;
         galathEntity.prevRenderYawOffset = f3;
         galathEntity.renderYawOffset = f3;
         galathEntity.prevRotationYawHead = f3;
         galathEntity.rotationYawHead = f3;
      }

      return vec3d;
   }

   @Override
   protected void onRenderStart(GalathEntity galathEntity) {
      if (galathEntity.getCurrentAction() != SexAction.MASTERBATE) {
         return;
      }

      float f = galathEntity.getSyncedYaw();
      galathEntity.rotationYaw = f;
      galathEntity.prevRenderYawOffset = f;
      galathEntity.renderYawOffset = f;
      galathEntity.prevRotationYawHead = f;
      galathEntity.rotationYawHead = f;
   }

   @Nullable
   @Override
   protected FloatVec3 getOverlayLineColor(GalathEntity galathEntity) {
      if (galathEntity.world instanceof DummyWorldClient) {
         return null;
      }

      if (galathEntity.topless) {
         return null;
      }

      return ZERO_OFFSET;
   }

   @Override
   public HashSet<String> getExcludedBones() {
      if (!this.excludedBonesInitialized) {
         EXCLUDED_BONES.addAll(JigglePhysicsHelper.EXCLUDED_BONES);
         EXCLUDED_BONES.addAll(ManglelieNpcRenderer.EXTRA_EXCLUDED_BONES);
         this.excludedBonesInitialized = true;
      }

      return EXCLUDED_BONES;
   }

   @Override
   protected void drawOverlayLines(Tessellator tessellator, BufferBuilder bufferBuilder, GirlEntity girl, FloatVec3 floatVec3, float f) {
      drawBraStrings(tessellator, bufferBuilder, girl, floatVec3, f);
   }

   public void renderGirl(GalathEntity galathEntity, double d, double d4, double d5, float f, float f3) {
      Vec3d vec3d = computeSwordSlashPosition(galathEntity, f3);

      if (vec3d != null) {
         galathEntity.setTargetPositionDirect(vec3d);
      }

      galathEntity.cameraTargetPosition = vec3d;
      GalathEntity.getSwordSlashFactor(galathEntity, f3);
      this.updateYawFromMotion(galathEntity);
      this.applySyncedYawForRapeCharge(galathEntity);
      super.renderGirl(galathEntity, d, d4, d5, f, f3);
      renderMagicCircle(galathEntity, f3);
      if (galathEntity.isWithMang()) {
         ManglelieNpcRenderer.renderClothes(galathEntity, f3);
      }

   }

   void applySyncedYawForRapeCharge(GalathEntity galathEntity) {
      if (galathEntity.getCurrentAction() != SexAction.RAPE_CHARGE) {
         return;
      }

      galathEntity.renderYawOffset = galathEntity.getSyncedYaw();
      galathEntity.prevRenderYawOffset = galathEntity.renderYawOffset;
   }

   void updateYawFromMotion(GalathEntity galathEntity) {
      if (!galathEntity.getDataManager().get(GalathEntity.KNOCKED_OUT)) {
         return;
      }

      Vec3d vec3d = new Vec3d(galathEntity.lastTickPosX, galathEntity.lastTickPosY, galathEntity.lastTickPosZ);
      Vec3d vec3d2 = galathEntity.getPositionVector().subtract(vec3d);
      if (Math.abs(vec3d2.x) + Math.abs(vec3d2.z) < 0.05F) {
         galathEntity.renderYawOffset = this.cachedRenderYaw;
         galathEntity.prevRenderYawOffset = this.cachedRenderYaw;
         return;
      }

      float f = (float)(AngleUtil.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0);
      galathEntity.renderYawOffset = f;
      galathEntity.prevRenderYawOffset = f;
      this.cachedRenderYaw = f;
   }

   @Nullable
   public static Vec3d computeSwordSlashPosition(GalathEntity galathEntity, float f) {
      float f2 = galathEntity.getSwordAttackTicks();
      if (f2 == -1.0F) {
         galathEntity.swordCamStartTick = -1L;
         galathEntity.swordCamEndTick = -1L;
         return null;
      }

      EntityLivingBase entityLivingBase = galathEntity.getAttackTarget();
      if (entityLivingBase == null) {
         return null;
      }

      Vec3d vec3d = MathUtil.lerp(new Vec3d(entityLivingBase.prevPosX, entityLivingBase.prevPosY, entityLivingBase.prevPosZ), entityLivingBase.getPositionVector(), (double)f);
      if (f2 == 24.0F && galathEntity.swordCamStartTick == -1L) {
         galathEntity.swordCamStartTick = GalathNpcRenderer.mc.world.getTotalWorldTime();
         galathEntity.swordCamEndTick = galathEntity.swordCamStartTick + 8L;
      }

      if (MiscUtil.isInRange(f2, 24.0, 32.0)) {
           Vec3d vec3d2 = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 3.0), galathEntity.getSyncedYaw().floatValue() + 180.0f);
           Vec3d vec3d3 = galathEntity.getSyncedPosition();
           Vec3d vec3d4 = vec3d.add(0.0, entityLivingBase.getEyeHeight(), 0.0).add(vec3d2);
           float f3 = ((float)GalathNpcRenderer.mc.world.getTotalWorldTime() + f - (float)galathEntity.swordCamStartTick) / (float)(galathEntity.swordCamEndTick - galathEntity.swordCamStartTick);
           return MathUtil.lerp(vec3d3, vec3d4, (double)f3);
       }
       if (MiscUtil.isInRange(f2, 32.0, 54.0)) {
           Vec3d vec3d5 = VectorUtil.rotateYaw(new Vec3d(0.0, 0.0, 1.5), galathEntity.getSyncedYaw().floatValue() + 180.0f);
           return vec3d.add(vec3d5);
       }
       return null;
   }

   public static void renderMagicCircle(GirlEntity girl, float f) {
      EntityPlayerSP playerSp = mc.player;

      if (playerSp == null) {
         return;
      }

      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      GlStateManager.pushMatrix();
      BoneQuadPositions.applyGirlRenderTranslation(mc, girl, f);
      mc.getTextureManager().bindTexture(LINE_TEXTURE);
      GlStateManager.disableCull();
      GlStateManager.disableLighting();
      renderGiveCoinHairStrands(girl, bufferBuilder, tessellator, MathUtil.lerp(girl.prevRenderYawOffset, girl.renderYawOffset, f));
      renderGiveCoinStar(girl, bufferBuilder, tessellator, f);
      drawStarRing(girl, bufferBuilder, tessellator);
      GlStateManager.popMatrix();
      GlStateManager.enableCull();
      GlStateManager.enableLighting();
   }

   static void renderGiveCoinStar(GirlEntity girl, BufferBuilder bufferBuilder, Tessellator tessellator, float f) {
      if (!(girl instanceof GalathEntity)) {
         return;
      }

      if (!girl.getDataManager().get(GalathEntity.KNOCKED_OUT)) {
         return;
      }

      if (girl.getDataManager().get(GalathEntity.PARALYZED)) {
         return;
      }

      GlStateManager.pushMatrix();
      Vec3d vec3d = girl.getBonePosition("stars");
      GlStateManager.translate(vec3d.x, vec3d.y, vec3d.z);
      float f9 = (float)mc.world.getTotalWorldTime() + f;
      float f10 = (float)(Math.sin((double)f9 * 0.2) * 5.0);
      float f11 = (float)(Math.cos((double)f9 * 0.2) * 5.0);
      float f12 = (float)((double)f9 * 3.0);
      GlStateManager.rotate(f10, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(f12, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(f11, 0.0F, 0.0F, 1.0F);
      float f13 = AngleUtil.toRadians(9.0);
      FloatVec3 floatVec3 = GalathEntity.STAR_RING_COLOR;
      mc.getTextureManager().bindTexture(LINE_TEXTURE);
      bufferBuilder.begin(3, DefaultVertexFormats.POSITION_TEX_COLOR);
      GlStateManager.glLineWidth(getOverlayLineWidth(girl, f, 1.0F, 3.0F));

      for (float f14 = 0.0F; (double)f14 < Math.PI * 2; f14 += f13) {
         double d = Math.sin((double)f14) * 0.3F;
         double d5 = Math.cos((double)f14) * 0.3F;
         bufferBuilder.pos(d, 0.0, d5).tex(0.0, 0.0).color(floatVec3.x, floatVec3.y, floatVec3.z, 1.0F).endVertex();
      }

      tessellator.draw();
      mc.getTextureManager().bindTexture(STAR_TEXTURE);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      f13 = AngleUtil.toRadians(60.0);

      for (float f15 = 0.0F; (double)f15 < Math.PI * 2; f15 += f13) {
         double d6 = Math.sin((double)f15) * 0.3F;
         double d7 = Math.cos((double)f15) * 0.3F;
         bufferBuilder.pos(d6 - 0.1F, 0.1F, d7).tex(0.0, 0.0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
         bufferBuilder.pos(d6 + 0.1F, 0.1F, d7).tex(1.0, 0.0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
         bufferBuilder.pos(d6 + 0.1F, -0.1F, d7).tex(1.0, 1.0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
         bufferBuilder.pos(d6 - 0.1F, -0.1F, d7).tex(0.0, 1.0).color(1.0F, 1.0F, 1.0F, 1.0F).endVertex();
      }

      tessellator.draw();
      GlStateManager.popMatrix();
   }

   static void renderGiveCoinHairStrands(GirlEntity girlEntity, BufferBuilder bufferBuilder, Tessellator tessellator, float f) {
      if (girlEntity.getCurrentAction() == SexAction.GIVE_COIN && SexAction.GIVE_COIN.ticksPlaying[1] > 100) {
         return;
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      Vec3d[][] vec3dArray = BoneQuadPositions.createQuadPositions(girlEntity, f, "hairStrandStartR", "hairStrandMidR", "hairStrandEndR", HAIR_STRAND_TOP_WIDTH, HAIR_STRAND_BOTTOM_WIDTH, HAIR_STRAND_TOP_HEIGHT, HAIR_STRAND_BOTTOM_HEIGHT, "head");
      Vec3d[][] vec3dArray2 = BoneQuadPositions.createQuadPositions(girlEntity, f, "hairStrandStartL", "hairStrandMidL", "hairStrandEndL", HAIR_STRAND_TOP_WIDTH, HAIR_STRAND_BOTTOM_WIDTH, HAIR_STRAND_TOP_HEIGHT, HAIR_STRAND_BOTTOM_HEIGHT, "head");
       BoneQuadPositions.drawQuads(bufferBuilder, vec3dArray, HAIR_STRAND_COLOR);
       BoneQuadPositions.drawQuads(bufferBuilder, vec3dArray2, HAIR_STRAND_COLOR);
       tessellator.draw();
   }

   static void drawStarRing(GirlEntity girl, BufferBuilder bufferBuilder, Tessellator tessellator) {
      if (!((IGalath)girl).isWingsVisible()) {
         return;
      }

      mc.getTextureManager().bindTexture(GalathGeoModel.GALATH_TEXTURE);
      Vec3d[] vec3dArray = new Vec3d[14];
      Vec3d[] vec3dArray2 = new Vec3d[14];
      for (int i = 0; i < STAR_SPIKE_COUNT; i++) {
         vec3dArray[i] = girl.getBonePosition("wingRV" + i);
         vec3dArray2[i] = girl.getBonePosition("wingLV" + i);
      }

      drawQuadStrip(bufferBuilder, tessellator, vec3dArray);
      drawQuadStrip(bufferBuilder, tessellator, vec3dArray2);
   }

   static void drawQuadStrip(BufferBuilder bufferBuilder, Tessellator tessellator, Vec3d[] vec3dArray) {
      bufferBuilder.begin(4, DefaultVertexFormats.POSITION_TEX_COLOR);
      bufferBuilder.pos(vec3dArray[0].x, vec3dArray[0].y, vec3dArray[0].z)
         .tex((double)STAR_ROTATION_RATE_SLOW.yaw, (double)STAR_ROTATION_RATE_SLOW.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[1].x, vec3dArray[1].y, vec3dArray[1].z)
         .tex((double)(STAR_ROTATION_RATE_SLOW.yaw + 0.125F), (double)STAR_ROTATION_RATE_SLOW.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[2].x, vec3dArray[2].y, vec3dArray[2].z)
         .tex((double)(STAR_ROTATION_RATE_SLOW.yaw + 0.125F), (double)(STAR_ROTATION_RATE_SLOW.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[11].x, vec3dArray[11].y, vec3dArray[11].z)
         .tex((double)STAR_ROTATION_RATE_SLOW.yaw, (double)STAR_ROTATION_RATE_SLOW.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[12].x, vec3dArray[12].y, vec3dArray[12].z)
         .tex((double)(STAR_ROTATION_RATE_SLOW.yaw + 0.125F), (double)STAR_ROTATION_RATE_SLOW.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[13].x, vec3dArray[13].y, vec3dArray[13].z)
         .tex((double)(STAR_ROTATION_RATE_SLOW.yaw + 0.125F), (double)(STAR_ROTATION_RATE_SLOW.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      tessellator.draw();
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      bufferBuilder.pos(vec3dArray[3].x, vec3dArray[3].y, vec3dArray[3].z)
         .tex((double)STAR_ROTATION_RATE_FAST.yaw, (double)(STAR_ROTATION_RATE_FAST.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[4].x, vec3dArray[4].y, vec3dArray[4].z)
         .tex((double)STAR_ROTATION_RATE_FAST.yaw, (double)STAR_ROTATION_RATE_FAST.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[5].x, vec3dArray[5].y, vec3dArray[5].z)
         .tex((double)(STAR_ROTATION_RATE_FAST.yaw + 0.125F), (double)STAR_ROTATION_RATE_FAST.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[6].x, vec3dArray[6].y, vec3dArray[6].z)
         .tex((double)(STAR_ROTATION_RATE_FAST.yaw + 0.125F), (double)(STAR_ROTATION_RATE_FAST.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[7].x, vec3dArray[7].y, vec3dArray[7].z)
         .tex((double)STAR_ROTATION_RATE_FAST.yaw, (double)(STAR_ROTATION_RATE_FAST.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[8].x, vec3dArray[8].y, vec3dArray[8].z)
         .tex((double)STAR_ROTATION_RATE_FAST.yaw, (double)STAR_ROTATION_RATE_FAST.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[9].x, vec3dArray[9].y, vec3dArray[9].z)
         .tex((double)(STAR_ROTATION_RATE_FAST.yaw + 0.125F), (double)STAR_ROTATION_RATE_FAST.pitch)
         .color(255, 255, 255, 255)
         .endVertex();
      bufferBuilder.pos(vec3dArray[10].x, vec3dArray[10].y, vec3dArray[10].z)
         .tex((double)(STAR_ROTATION_RATE_FAST.yaw + 0.125F), (double)(STAR_ROTATION_RATE_FAST.pitch + 0.125F))
         .color(255, 255, 255, 255)
         .endVertex();
      tessellator.draw();
   }

   // NOTE: the original obfuscated jar held this logic in a ZKM-renamed method
   // ("render") reached via a compiler bridge from renderTopLevelBones; the
   // decompiler dropped the bridge, which made the coin bone render at its rest
   // pose (8 blocks in front of Galath) at all times. Restored as the direct
   // override — the pre-obfuscation structure. Renders body/steve/body2, and the
   // coin ONLY during the GIVE_COIN action.
   @Override
   protected void renderTopLevelBones(GeoModel geoModel, BufferBuilder bufferBuilder, GalathEntity galathEntity, float f, float f6, float f7, float f8, float f9) {
      GeoBone bone = geoModel.topLevelBones.get(0);
      GeoBone bone2 = null;
      GeoBone bone3 = null;
      GeoBone bone4 = null;
      GeoBone bone5 = null;

      for (GeoBone var15 : bone.childBones) {
         String string = var15.getName();
         switch (string) {
            case "steve":
               bone4 = var15;
               break;
            case "body":
               bone2 = var15;
               break;
            case "coin":
               bone3 = var15;
               break;
            case "body2":
               bone5 = var15;
         }
      }
      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone);
      MATRIX_STACK.moveToPivot(bone);
      MATRIX_STACK.rotate(bone);
      MATRIX_STACK.scale(bone);
      MATRIX_STACK.moveBackFromPivot(bone);
      this.renderRecursively(bufferBuilder, bone2, f, f6, f7, f8);
      Tessellator.getInstance().draw();
      this.renderCoinWithGlow(bufferBuilder, bone3, galathEntity, f9);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      try {
         Minecraft.getMinecraft().renderEngine.bindTexture(this.getSkinTexture(this.girl));
      } catch (IOException iOException2) {
         // Skin download failed — bind vanilla Steve as fallback so the player body
         // doesn't render with the previously-bound entity texture.
         iOException2.printStackTrace();
         Minecraft.getMinecraft().renderEngine.bindTexture(FALLBACK_PLAYER_TEXTURE);
      }

      this.renderRecursively(bufferBuilder, bone4, f, f6, f7, this.girl.getRenderScale());
      Tessellator.getInstance().draw();
      if (bone5 != null) {
         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
         Minecraft.getMinecraft().renderEngine.bindTexture(ManglelieGeoModel.MANGLELIE_TEXTURE);
         this.renderRecursively(bufferBuilder, bone5, f, f6, f7, this.girl.getRenderScale());
         Tessellator.getInstance().draw();
      }

      MATRIX_STACK.pop();
   }

   @Override
   protected void handleBone(BufferBuilder bufferBuilder, String boneName, GeoBone geoBone) {
      switch (boneName) {
         case "hairBack": {
            if (mc.isGamePaused()) {
               break;
            }

            IBone headBone = ((GalathEntity)this.girl).getAnimationProcessor().getBone("head");
            float headRotation = AngleUtil.toDegrees(headBone.getRotationX());
            if (headRotation < 0.0f) {
               geoBone.setRotationX(AngleUtil.toRadians(-headRotation));
               break;
            }

            float liftFactor = Math.min(1.0f, headRotation / 45.0f);
            geoBone.setRotationX(AngleUtil.toRadians(-headRotation));
            geoBone.setPositionY(geoBone.getPositionY() + liftFactor * 1.5f);
            break;
         }
         case "hairDownSideL":
         case "hairDownSideR": {
            if (mc.isGamePaused()) {
               break;
            }

            IBone headBone = ((GalathEntity)this.girl).getAnimationProcessor().getBone("head");
            float headRotation = AngleUtil.toDegrees(headBone.getRotationX());
            if (headRotation < 0.0f) {
               geoBone.setRotationX(AngleUtil.toRadians(-headRotation / 2.0f));
               break;
            }

            float liftFactor = Math.min(1.0f, headRotation / 45.0f);
            geoBone.setRotationX(AngleUtil.toRadians(-headRotation));
            geoBone.setPositionY(geoBone.getPositionY() + liftFactor);
            break;
         }
         case "head": {
            this.applyHeadRotationSway(geoBone);
            SexAction sexAction = ((GalathEntity)this.girl).getCurrentAction();
            if (sexAction == SexAction.FLY || sexAction == SexAction.ATTACK_SWORD) {
               EntityLivingBase attackTarget = ((GalathEntity)this.girl).getAttackTarget();
               if (attackTarget != null) {
                  float partialTicks = mc.getRenderPartialTicks();
                  Vec3d girlPos = MathUtil.lerp(
                     new Vec3d(((GalathEntity)this.girl).lastTickPosX, ((GalathEntity)this.girl).lastTickPosY, ((GalathEntity)this.girl).lastTickPosZ),
                     ((GalathEntity)this.girl).getPositionVector(),
                     (double)partialTicks);
                  // BUG (suspected): look-at math is broken — targetPos interpolates the girl's own
                  // current position instead of attackTarget's, and headPitch is computed but never
                  // applied, so the head never actually pitches toward the target.
                  Vec3d targetPos = MathUtil.lerp(
                     new Vec3d(attackTarget.lastTickPosX, attackTarget.lastTickPosY, attackTarget.lastTickPosZ),
                     ((GalathEntity)this.girl).getPositionVector(),
                     (double)partialTicks);
                  Vec3d lookVec = girlPos.subtract(targetPos);
                  float rotatedZ = (float)VectorUtil.rotateYaw(lookVec, ((GalathEntity)this.girl).renderYawOffset).z;
                  float headPitch = (float)Math.atan2(lookVec.y, (double)rotatedZ);
               }
            }
            break;
         }
         case "weapon": {
            if (((GalathEntity)this.girl).swordAttackActive) {
               GlStateManager.pushMatrix();
               Tessellator.getInstance().draw();
               MatrixUtil.applyBoneTransform(MATRIX_STACK, geoBone);
               GL11.glEnable(2896);
               GlStateManager.scale(1.5, 1.0, 2.0);
               GlStateManager.translate(0.0, 0.0, 0.05);
               GlStateManager.rotate(110.0f, 1.0f, 0.0f, 0.0f);
               Minecraft.getMinecraft().getItemRenderer().renderItem(this.girl, new ItemStack(Items.IRON_SWORD), ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND);
               this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
               bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
               GL11.glDisable(2896);
               GlStateManager.popMatrix();
            }
            break;
         }
         case "tongue":
            this.dispatchStrandRender(bufferBuilder, geoBone);
            break;
         case "mangTongue":
            this.renderActionStrand(bufferBuilder, geoBone);
            break;
         case "head3":
            this.applyHeadBob(geoBone);
            break;
         case "irisL":
         case "irisR":
            this.applySubtleHeadSway(geoBone);
            break;
         case "irsisFaceR2":
         case "irsisFaceR3":
            this.applyStrongHeadSway(geoBone);
            break;
         case "armL":
         case "armR": {
            if (((GalathEntity)this.girl).getCurrentAction() == SexAction.RAPE_CHARGE) {
               EntityLivingBase attackTarget = ((GalathEntity)this.girl).getAttackTarget();
               if (attackTarget != null) {
                  float renderYawOffset = ((GalathEntity)this.girl).renderYawOffset;
                  Vec3d targetDirection = attackTarget.getPositionVector().subtract(((GalathEntity)this.girl).getPositionVector());
                  targetDirection = VectorUtil.rotateYaw(targetDirection, renderYawOffset);
                  double clampedX = -MiscUtil.clamp(targetDirection.x, -1.0, 1.0);
                  geoBone.setRotationZ(geoBone.getRotationZ() + AngleUtil.toRadians(45.0 * clampedX));
               }
            }
            break;
         }
      }

      if (((GalathEntity)this.girl).isWithMang()) {
         ManglelieNpcRenderer.applySkirtPhysics(this.girl, boneName, geoBone, true);
      }
   }

   void dispatchStrandRender(BufferBuilder bufferBuilder, GeoBone bone) {
      if (SexAction.isGirlDoingAny(this.girl, SexAction.PUSSY_LICKING, SexAction.MASTERBATE_SITTING)) {
         this.renderWingStrands(bufferBuilder, bone);
         return;
      }

      if (SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW)) {
         this.renderPulsingStrand(bufferBuilder, bone);
      }

   }

   void renderActionStrand(BufferBuilder bufferBuilder, GeoBone geoBone) {
      if (!SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW) && !((GalathEntity)this.girl).morningBlowjobFast) {
         return;
      }

      float f = ((GalathEntity)this.girl).morningBlowjobFast ? 1.0f - Math.min(0.29f, SexAction.getCurrentAnimationSeconds(this.girl, mc.getRenderPartialTicks())) / 0.29f : 1.0f;
      this.renderAnimatedStrand(bufferBuilder, geoBone, f);
      this.bindTexture(ManglelieGeoModel.MANGLELIE_TEXTURE);
   }

   void applyHeadBob(GeoBone bone) {
      if (!SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW, SexAction.MORNING_BLOWJOB_FAST)) {
         return;
      }

      if (mc.isGamePaused()) {
         return;
      }

      float f = (float)mc.player.ticksExisted + mc.getRenderPartialTicks();
      float f5 = (float)(Math.sin((double)(f * 0.1F)) * 0.1F) + 0.2F;
      float f6 = (float)Math.sin((double)(f * 0.1F)) * 0.1F;

      if (SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW)) {
         bone.setRotationY(bone.getRotationY() + f5);
         bone.setRotationZ(bone.getRotationZ() + f6);
         return;
      }

      if (!this.girl.morningBlowjobFast) {
         return;
      }

      float f7 = 1.0F - Math.min(0.5F, SexAction.getCurrentAnimationSeconds(this.girl, mc.getRenderPartialTicks())) / 0.5F;
      bone.setRotationY(bone.getRotationY() + f5 * f7);
      bone.setRotationZ(bone.getRotationZ() + f6 * f7);
   }

   void applyHeadRotationSway(GeoBone bone) {
      if (!SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW, SexAction.MORNING_BLOWJOB_FAST)) {
         return;
      }

      if (mc.isGamePaused()) {
         return;
      }

      float f = (float)mc.player.ticksExisted + mc.getRenderPartialTicks();
      float f5 = (float)Math.sin((double)(f * -0.1F)) * 0.1F;
      float f6 = (float)Math.sin((double)(f * 0.1F)) * 0.1F;

      if (SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW)) {
         bone.setRotationY(bone.getRotationY() + f5);
         bone.setRotationZ(bone.getRotationZ() + f6);
         return;
      }

      if (!this.girl.morningBlowjobFast) {
         return;
      }

      float f7 = Math.min(0.5F, SexAction.getCurrentAnimationSeconds(this.girl, mc.getRenderPartialTicks())) / 0.5F;
      bone.setRotationY(bone.getRotationY() + f5 * f7);
      bone.setRotationZ(bone.getRotationZ() + f6 * f7);
   }

   void applySubtleHeadSway(GeoBone bone) {
      if (!SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW)) {
         return;
      }

      if (mc.isGamePaused()) {
         return;
      }

      float f = (float)mc.player.ticksExisted + mc.getRenderPartialTicks();
      bone.setPositionX((float)((double)bone.getPositionX() + Math.sin((double)(f * 0.1F)) * -0.1F));
   }

   void applyStrongHeadSway(GeoBone bone) {
      if (!SexAction.isGirlDoingAny(this.girl, SexAction.MORNING_BLOWJOB_SLOW)) {
         return;
      }

      if (mc.isGamePaused()) {
         return;
      }

      float f = (float)mc.player.ticksExisted + mc.getRenderPartialTicks();
      bone.setPositionX((float)((double)bone.getPositionX() + Math.sin((double)(f * 0.1F)) * -0.15F));
   }

   void renderAnimatedStrand(BufferBuilder bufferBuilder, GeoBone bone, float f) {
      float f4 = SexAction.getAnimationProgress(this.girl, mc.getRenderPartialTicks());
      float f5 = f * (float)(0.02F * (-0.4F * Math.cos((Math.PI * 2) * (double)f4 + 1.05) + 0.6F));
      StrandMeshRenderer.b var6 = new StrandMeshRenderer.b(
         STRAND_COLOR,
         0.0F,
         12,
         f5,
         (var2x, var3x) -> f * (float)(Math.cos((Math.PI * 2) * (double)f4 + 0.35F + (double)(-0.2F * (float)var2x)) * -10.0),
         (var0, var1x) -> 0.0F,
         (var2x, var3x) -> f * (float)(Math.cos((Math.PI * 2) * (double)f4 + 1.25 + (double)(-0.1F * (float)var2x)) * -5.0),
         0.03F,
         0.005F
      );
      this.renderStrandMesh(bufferBuilder, bone, var6);
   }

   void renderPulsingStrand(BufferBuilder bufferBuilder, GeoBone bone) {
      float f = SexAction.getAnimationProgress(this.girl, mc.getRenderPartialTicks());
      StrandMeshRenderer.b var4 = new StrandMeshRenderer.b(
         STRAND_COLOR,
         0.0F,
         12,
         0.02F,
         (var1x, var2x) -> (float)(Math.cos((Math.PI * 2) * (double)f + (double)(-0.2F * (float)var1x)) * 15.0),
         (var1x, var2x) -> (float)(Math.cos((Math.PI * 2) * (double)f + (double)(-0.2F * (float)var1x)) * 5.0),
         (var0, var1x) -> 0.0F,
         0.03F,
         0.005F
      );
      this.renderStrandMesh(bufferBuilder, bone, var4);
   }

   void renderWingStrands(BufferBuilder bufferBuilder, GeoBone bone) {
      float f = this.girl.getWingFlapFactor(mc.getRenderPartialTicks());

      if (f == 0.0F) {
         this.renderStrandMesh(bufferBuilder, bone, WING_STRANDS_OPEN);
         return;
      }

      if (f == 1.0F) {
         this.renderStrandMesh(bufferBuilder, bone, WING_STRANDS_CLOSED);
         return;
      }

      StrandMeshRenderer.b var4 = WING_STRANDS_OPEN.a();
      var4.g = MathUtil.lerp(WING_STRANDS_OPEN.g, 0.0F, f);
      var4.e = MathUtil.lerp(WING_STRANDS_OPEN.e, 0.0F, f);
      this.renderStrandMesh(bufferBuilder, bone, var4);
   }

   void renderStrandMesh(BufferBuilder bufferBuilder, GeoBone bone, StrandMeshRenderer.b value) {
      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(MATRIX_STACK, bone);
      GlStateManager.disableCull();
      this.bindTexture(LINE_TEXTURE);
      StrandMeshRenderer.renderStrand(bufferBuilder, Tessellator.getInstance(), mc, value);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GlStateManager.enableCull();
      GlStateManager.popMatrix();
   }

   void renderCoinWithGlow(BufferBuilder bufferBuilder, GeoBone bone, GalathEntity galathEntity, float f) {
      if (galathEntity.getCurrentAction() != SexAction.GIVE_COIN) {
         return;
      }

      currentBufferBuilder = bufferBuilder;
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone);
      MATRIX_STACK.moveToPivot(bone);
      MATRIX_STACK.rotate(bone);
      MATRIX_STACK.scale(bone);
      MATRIX_STACK.moveBackFromPivot(bone);
      if (!this.hiddenBones.contains(bone.getName())) {
         for (GeoCube var6 : bone.childCubes) {
            MATRIX_STACK.push();
            GlStateManager.pushMatrix();
            this.currentBone = bone;
            this.renderCube(bufferBuilder, var6, 1.0F, 1.0F, 1.0F, 1.0F, 0.0);
            GlStateManager.popMatrix();
            MATRIX_STACK.pop();
         }
      }

      Tessellator.getInstance().draw();
      // BUG (suspected): childBones.get(0) throws IndexOutOfBoundsException if the coin bone
      // has no children (e.g. custom/edited model).
      GeoBone bone2 = bone.childBones.get(0);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      GL11.glDisable(2896);
      float f7 = MiscUtil.clamp((float)SexAction.GIVE_COIN.ticksPlaying[1] + f, 105.0F, 125.0F);
      float f8 = (f7 - 105.0F) / 20.0F;
      float f9 = MathUtil.lerp(120.0F, 240.0F, f8);
      FloatVec3 floatVec3 = MathUtil.lerp(GalathCoinItemRenderer.SUMMONED_COLOR, GalathCoinItemRenderer.IDLE_COLOR, (double)f8);
      float f10 = OpenGlHelper.lastBrightnessX;
      float f11 = OpenGlHelper.lastBrightnessY;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f9, f9);
      MATRIX_STACK.push();
      MATRIX_STACK.translate(bone2);
      MATRIX_STACK.moveToPivot(bone2);
      MATRIX_STACK.rotate(bone2);
      MATRIX_STACK.scale(bone2);
      MATRIX_STACK.moveBackFromPivot(bone2);
      if (!this.hiddenBones.contains(bone2.getName())) {
         for (GeoCube var13 : bone2.childCubes) {
            MATRIX_STACK.push();
            GlStateManager.pushMatrix();
            this.currentBone = bone2;
            this.renderCube(bufferBuilder, var13, floatVec3.x, floatVec3.y, floatVec3.z, 1.0F, 0.0);
            GlStateManager.popMatrix();
            MATRIX_STACK.pop();
         }
      }

      MATRIX_STACK.pop();
      MATRIX_STACK.pop();
      Tessellator.getInstance().draw();
      GL11.glEnable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f10, f11);
   }

}