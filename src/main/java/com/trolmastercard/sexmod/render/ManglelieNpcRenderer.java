package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.model.geo.ManglelieGeoModel;
import com.trolmastercard.sexmod.render.util.BoneQuadPositions;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import com.trolmastercard.sexmod.render.util.RenderPositionUtil;
import com.trolmastercard.sexmod.util.ColorRGBA;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.MatrixUtil;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.geo.render.built.GeoModel;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.MiscUtil;

public class ManglelieNpcRenderer extends GirlGeoRenderer<ManglelieEntity> {
   static final ColorRGBA CLOTH_BOOB_COLOR = new ColorRGBA(115, 108, 188, 255);
   static final FloatVec3 CLOTH_BOOB_START_SIZE = new FloatVec3(0.05F, 0.04F, 0.0F);
   static final FloatVec3 CLOTH_BOOB_END_SIZE = new FloatVec3(0.0F, 0.065F, 0.0F);
   static final FloatVec3 CLOTH_BOOB_MID_SIZE = new FloatVec3(0.0F, 0.03F, 0.03F);
   static final ColorRGBA SKIRT_DARK_STRIPE_COLOR = new ColorRGBA(63, 59, 150, 255);
   static final ColorRGBA SKIRT_LIGHT_STRIPE_COLOR = new ColorRGBA(79, 74, 188, 255);
   static final float MIN_GALATH_SIZE_TO_RENDER = 0.5F;
   static final float MIN_GALATH_SIZE_TO_DRAW_CLOTHES = 0.5F;
   static final int SKIRT_SEGMENT_COUNT = 40;
   static final float CHEEK_SKIRT_LIFT_FACTOR = 0.01F;
   static final float LEG_SKIRT_LIFT_FACTOR = 0.03F;
   public static final HashSet<String> EXTRA_EXCLUDED_BONES = new HashSet<>(Arrays.asList("boobs2", "booty2", "vagina2", "fuckhole2"));
   boolean excludedBonesInitialized = false;

   public ManglelieNpcRenderer(RenderManager renderManager, AnimatedGeoModel animatedGeoModel, double d) {
      super(renderManager, animatedGeoModel, d);
   }

   @Override
   public HashSet<String> getExcludedBones() {
      if (!this.excludedBonesInitialized) {
         EXTRA_EXCLUDED_BONES.addAll(JigglePhysicsHelper.EXCLUDED_BONES);
         this.excludedBonesInitialized = true;
      }

      return EXTRA_EXCLUDED_BONES;
   }

   public void renderGirl(ManglelieEntity manglelieEntity, double d, double d4, double d5, float f, float f3) {
      if (this.isGalathIntimateWithManglelie(manglelieEntity)) {
         return;
      }

      if (this.isRidingHeadWithoutGalath(manglelieEntity)) {
         return;
      }

      if (isGalathTooSmall(manglelieEntity, 0.5F)) {
         return;
      }

      if (this.isGalathFlying(manglelieEntity)) {
         return;
      }

      super.renderGirl(manglelieEntity, d, d4, d5, f, f3);
      renderClothes(manglelieEntity, f3);
   }

   boolean isGalathFlying(ManglelieEntity manglelieEntity) {
      GalathEntity galathEntity = manglelieEntity.getMommy(false);

      if (galathEntity == null) {
         return false;
      }

      switch (galathEntity.getCurrentAction()) {
         case CONTROLLED_FLIGHT:
         case BOOST:
            return true;
         default:
            return false;
      }

   }

   boolean isRidingHeadWithoutGalath(ManglelieEntity manglelieEntity) {
      if (manglelieEntity.getCurrentAction() != SexAction.RIDE_MOMMY_HEAD) {
         return false;
      }

      if (manglelieEntity.getMommy(false) == null) {
         return true;
      }

      return false;
   }

   boolean isGalathIntimateWithManglelie(ManglelieEntity manglelieEntity) {
      GalathEntity galathEntity = manglelieEntity.getMommy(false);

      if (galathEntity == null) {
         return false;
      }

      if (galathEntity.isDead) {
         manglelieEntity.setMommyUuid(null);
         return false;
      }

      return galathEntity.isWithMang();
   }

   @Override
   public void doRenderShadowAndFire(Entity entity, double d, double d4, double d5, float f, float f3) {
      if (!(entity instanceof ManglelieEntity)) {
         super.doRenderShadowAndFire(entity, d, d4, d5, f, f3);
         return;
      }

      ManglelieEntity manglelieEntity = (ManglelieEntity)entity;

      if (this.isGalathIntimateWithManglelie(manglelieEntity)) {
         return;
      }

      if (manglelieEntity.isRidingMommy()) {
         return;
      }

      super.doRenderShadowAndFire(entity, d, d4, d5, f, f3);
   }

   static boolean isGalathTooSmall(GirlEntity girl, float f) {
      if (!(girl instanceof ManglelieEntity)) {
         return false;
      }

      GalathEntity galathEntity = ((ManglelieEntity)girl).getMommy(false);

      if (galathEntity == null) {
         return false;
      }

      if (galathEntity.bodyScaleY < f) {
         return true;
      }

      return false;
   }

   public static void renderClothes(GirlEntity girl, float f) {
      EntityPlayerSP playerSp = mc.player;

      if (playerSp == null) {
         return;
      }

      if (isGalathTooSmall(girl, 0.5F)) {
         return;
      }

      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      GlStateManager.pushMatrix();
      if (girl.isRegistered()) {
         GlStateManager.translate(0.0, 0.01, 0.0);
      } else {
         BoneQuadPositions.applyGirlRenderTranslation(mc, girl, f);
         undoRenderYawRotation(girl, f);
      }

      mc.getTextureManager().bindTexture(LINE_TEXTURE);
      GlStateManager.disableCull();
      GlStateManager.disableLighting();
      drawClothBoobConnectors(girl, bufferBuilder, tessellator, getInterpolatedBodyYaw(girl, f));
      drawSkirt(girl, bufferBuilder, tessellator);
      GlStateManager.popMatrix();
      GlStateManager.enableCull();
      GlStateManager.enableLighting();
   }

   static void undoRenderYawRotation(GirlEntity girl, float f) {
      if (!(girl instanceof ManglelieEntity)) {
         return;
      }

      ManglelieEntity manglelieEntity = (ManglelieEntity)girl;

      if (!manglelieEntity.isRidingMommy()) {
         return;
      }

      if (ManglelieGeoModel.isThreesomeAction(manglelieEntity)) {
         return;
      }

      GalathEntity galathEntity = manglelieEntity.getMommy(false);

      if (galathEntity == null) {
         return;
      }

      GlStateManager.rotate(-MathUtil.lerpAngleDegrees(girl.prevRenderYawOffset, girl.renderYawOffset, (double)f), 0.0F, 1.0F, 0.0F);
   }

   public static boolean isNotInThreesome(GirlEntity girl) {
      if (girl instanceof GalathEntity) {
         girl = ((GalathEntity)girl).getManglelie(false);
      }

      if (girl == null) {
         return false;
      }

      if (!SexAction.isGirlDoingAny((GirlEntity)girl, SexAction.THREESOME_SLOW, SexAction.THREESOME_FAST, SexAction.THREESOME_CUM)) {
         return true;
      }

      return false;
   }

   static void drawSkirt(GirlEntity girl, BufferBuilder bufferBuilder, Tessellator tessellator) {
      if (!isNotInThreesome(girl)) {
         return;
      }

      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
      for (int i = 0; i < SKIRT_SEGMENT_COUNT - 1; i++) {
         drawSkirtSegment(girl, bufferBuilder, i, i + 1);
      }

      drawSkirtSegment(girl, bufferBuilder, SKIRT_SEGMENT_COUNT - 1, 0);
      tessellator.draw();
   }

   static void drawSkirtSegment(GirlEntity girl, BufferBuilder bufferBuilder, int i, int i3) {
      Vec3d vec3d = girl.getBonePosition("skirt_" + i + "_0");
      Vec3d vec3d2 = girl.getBonePosition("skirt_" + i + "_1");
      Vec3d vec3d3 = girl.getBonePosition("skirt_" + i + "_2");
      Vec3d vec3d4 = girl.getBonePosition("skirt_" + i3 + "_0");
      Vec3d vec3d5 = girl.getBonePosition("skirt_" + i3 + "_1");
      Vec3d vec3d6 = girl.getBonePosition("skirt_" + i3 + "_2");

      ColorRGBA color3 = i % 2 == 0 ? SKIRT_LIGHT_STRIPE_COLOR : SKIRT_DARK_STRIPE_COLOR;
      bufferBuilder.pos(vec3d.x, vec3d.y, vec3d.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d2.x, vec3d2.y, vec3d2.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d5.x, vec3d5.y, vec3d5.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d4.x, vec3d4.y, vec3d4.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d2.x, vec3d2.y, vec3d2.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d5.x, vec3d5.y, vec3d5.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d6.x, vec3d6.y, vec3d6.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
      bufferBuilder.pos(vec3d3.x, vec3d3.y, vec3d3.z).color(color3.red, color3.green, color3.blue, color3.alpha).endVertex();
   }

   @Override
   protected void handleBone(BufferBuilder bufferBuilder, String string, GeoBone geoBone) {
      ManglelieNpcRenderer.applySkirtPhysics(this.girl, string, geoBone, false);
      Entity entity = ((ManglelieEntity)this.girl).getCombatTarget();
      if (entity == null) {
         return;
      }

      if ("weapon".equals(string) && ((ManglelieEntity)this.girl).isEntityInFrontOfMommy(entity, mc.getRenderPartialTicks())) {
         this.renderBowItem(bufferBuilder, geoBone, true);
      } else if ("offhand".equals(string) && !((ManglelieEntity)this.girl).isEntityInFrontOfMommy(entity, mc.getRenderPartialTicks())) {
         this.renderBowItem(bufferBuilder, geoBone, false);
      }
   }

   void renderBowItem(BufferBuilder bufferBuilder, GeoBone bone, boolean flag) {
      ItemRenderer itemRenderer = Minecraft.getMinecraft().getItemRenderer();
      GlStateManager.pushMatrix();
      Tessellator.getInstance().draw();
      MatrixUtil.applyBoneTransform(IGeoRenderer.MATRIX_STACK, bone);
      GL11.glEnable(2896);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      if (flag) {
         GlStateManager.translate(-0.01, 0.0, 0.0);
         GlStateManager.rotate(120.0F, 1.0F, 0.0F, 0.0F);
      } else {
         GlStateManager.translate(0.15, 0.0, -0.05);
         GlStateManager.rotate(-140.0F, 1.0F, 0.0F, 0.0F);
      }

      GlStateManager.scale(0.7, 0.7, 0.7);
      ItemStack itemStack = new ItemStack(Items.BOW);
      float f = this.girl.getArrowWindupProgress(mc.getRenderPartialTicks());
      if (f < 1.0F) {
         float f3 = (float)MathUtil.easeOutQuart((double)f);
         this.girl.setActiveItemStackUseCount((int)(11.0F * (1.0F - f3) + 71980.0F));
         this.girl.setActiveItemStackDirect(itemStack);
         this.girl.setActiveHand(EnumHand.MAIN_HAND);
         this.girl.swingHand();
      } else {
         this.girl.setActiveItemStackDirect(ItemStack.EMPTY);
         this.girl.resetHandSwing();
      }

      itemRenderer.renderItem(this.girl, itemStack, TransformType.THIRD_PERSON_RIGHT_HAND);
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
      this.bindTexture(Objects.requireNonNull(this.getEntityTexture(this.girl)));
      GL11.glDisable(2896);
      GlStateManager.popMatrix();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
   }

   public static void applySkirtPhysics(GirlEntity girlEntity, String string, GeoBone geoBone, boolean bl) {
      if (!string.contains("skirt_")) {
         return;
      }

      int n = ManglelieNpcRenderer.parseSkirtIndex(string);
      if (MiscUtil.isInRange(n, 17.0, 35.0)) {
         if (mc.isGamePaused()) {
            return;
         }

         // BUG (suspected): getBone(cheekL/cheekR) returns null and NPEs if the current
         // model does not define those bones (e.g. a foreign model wearing skirt bones).
         String string2 = (n < 26 ? "cheekL" : "cheekR") + (bl ? "2" : "");
         float f = AngleUtil.toDegrees(girlEntity.getAnimationProcessor().getBone(string2).getRotationX());
         if (f < 0.0f) {
            return;
         }

         geoBone.setPositionY(geoBone.getPositionY() + f * 0.01f);
         return;
      }

      if (MiscUtil.isInRange(n, 1.0, 11.0) && string.endsWith("1")) {
         String string2 = (n < 6 ? "legR" : "legL") + (bl ? "2" : "");
         float f = AngleUtil.toDegrees(girlEntity.getAnimationProcessor().getBone(string2).getRotationX());
         if (f < 0.0f) {
            return;
         }

         geoBone.setRotationX(AngleUtil.toRadians(f));
         geoBone.setPositionY(AngleUtil.toRadians(f * 0.03f));
      }
   }

   static int parseSkirtIndex(String string) {
      int i = string.indexOf(95);
      int i3 = string.indexOf(95, i + 1);

      if (i == -1 || i3 == -1) {
         return -1;
      }

      String string2 = string.substring(i + 1, i3);

      try {
         return Integer.parseInt(string2);
      } catch (NumberFormatException numberFormatException2) {
         return -1;
      }
   }

   protected void renderTopLevelBones(GeoModel geoModel, BufferBuilder bufferBuilder, ManglelieEntity manglelieEntity, float f, float f6, float f7, float f8, float f9) {
      if (!ManglelieGeoModel.isThreesomeAction(manglelieEntity)) {
         super.renderTopLevelBones(geoModel, bufferBuilder, manglelieEntity, f, f6, f7, f8, f9);
         return;
      }

      GeoBone bone = geoModel.topLevelBones.get(0);
      GeoBone bone2 = null;
      GeoBone bone3 = null;

      for (GeoBone var13 : bone.childBones) {
         switch (var13.getName()) {
            case "steve":
               bone3 = var13;
               break;
            case "body2":
               bone2 = var13;
               break;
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
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);

      try {
         Minecraft.getMinecraft().renderEngine.bindTexture(this.getSkinTexture(this.girl));
      } catch (IOException iOException3) {
         // Skin download failed — bind vanilla Steve as fallback.
         iOException3.printStackTrace();
         Minecraft.getMinecraft().renderEngine.bindTexture(FALLBACK_PLAYER_TEXTURE);
      }

      this.renderRecursively(bufferBuilder, bone3, f, f6, f7, this.girl.getRenderScale());
      Tessellator.getInstance().draw();
      MATRIX_STACK.pop();
   }

   static void drawClothBoobConnectors(GirlEntity girl, BufferBuilder bufferBuilder, Tessellator tessellator, float f) {
      bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      Vec3d[][] var4 = BoneQuadPositions.createQuadPositions(girl, f, "clothBoobLconStart", "clothBoobLconEnd", CLOTH_BOOB_START_SIZE, CLOTH_BOOB_END_SIZE);
      Vec3d[][] var5 = BoneQuadPositions.createQuadPositions(girl, f, "clothBoobRconStart", "clothBoobRconEnd", CLOTH_BOOB_START_SIZE, CLOTH_BOOB_END_SIZE);
      Vec3d[][] var6 = BoneQuadPositions.createQuadPositions(girl, f, "clothBoobMidconStart", "clothBoobMidconEnd", CLOTH_BOOB_MID_SIZE, CLOTH_BOOB_MID_SIZE);
      BoneQuadPositions.drawQuads(bufferBuilder, var4, CLOTH_BOOB_COLOR);
      BoneQuadPositions.drawQuads(bufferBuilder, var5, CLOTH_BOOB_COLOR);
      BoneQuadPositions.drawQuads(bufferBuilder, var6, CLOTH_BOOB_COLOR);
      tessellator.draw();
   }

   @Override
   public boolean shouldTintBone(HashSet set, GeoBone bone) {
      while (bone.parent != null) {
         String string = bone.getName();

         if (string.contains("clothBoob")) {
            return true;
         }

         if (set.contains(string)) {
            return false;
         }

         if (string.startsWith("armor")) {
            return false;
         }

         bone = bone.parent;
      }

      return true;
   }

   protected Vec3d adjustRenderOffset(ManglelieEntity manglelieEntity, float f, Vec3d vec3d) {
      if (manglelieEntity.getCurrentAction() == SexAction.RUN) {
         float f3 = manglelieEntity.getSyncedYaw();
         manglelieEntity.rotationYaw = f3;
         manglelieEntity.prevRenderYawOffset = f3;
         manglelieEntity.renderYawOffset = f3;
         manglelieEntity.prevRotationYawHead = f3;
         manglelieEntity.rotationYawHead = f3;
         return vec3d;
      } else {
         if (isRidingGalath(manglelieEntity)) {
            GalathEntity galathEntity = manglelieEntity.getMommy(false);

            if (galathEntity != null) {
               copyGalathHeadYaw(galathEntity, f, manglelieEntity);
               return getMangPosRenderOffset(galathEntity, f);
            }

         }

         return vec3d;
      }
   }

   public static void copyGalathHeadYaw(GalathEntity galathEntity, float f, EntityLivingBase livingBase) {
      boolean flag = galathEntity.shouldBeAtTargetPos();
      float f6 = flag ? galathEntity.getSyncedYaw() : galathEntity.rotationYawHead;
      float f7 = flag ? galathEntity.getSyncedYaw() : galathEntity.prevRotationYawHead;
      Float float2 = GalathEntity.getSwordSlashFactor(galathEntity, f);
      if (float2 != null) {
         f6 = float2;
         f7 = float2;
      }

      livingBase.rotationYaw = f6;
      livingBase.prevRenderYawOffset = f7;
      livingBase.renderYawOffset = f6;
      livingBase.prevRotationYawHead = f7;
      livingBase.rotationYawHead = f6;
   }

   public static boolean isRidingGalath(ManglelieEntity manglelieEntity) {
      return manglelieEntity.isRidingMommy() && !ManglelieGeoModel.isThreesomeAction(manglelieEntity);
   }

   public static Vec3d getMangPosRenderOffset(GalathEntity galathEntity, float f) {
      return RenderPositionUtil.getRelativePosition(galathEntity, mc.player, f).add(galathEntity.getBonePosition("mangPos"));
   }

   public static Vec3d getMangPosWorldPos(GalathEntity galathEntity, float f) {
      return RenderPositionUtil.getInterpolatedPosition(galathEntity, f).add(galathEntity.getBonePosition("mangPos"));
   }

}
