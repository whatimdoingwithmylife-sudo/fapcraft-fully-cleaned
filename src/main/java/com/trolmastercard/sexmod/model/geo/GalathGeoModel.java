package com.trolmastercard.sexmod.model.geo;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.client.camera.CameraAngles;
import com.trolmastercard.sexmod.command.FutaCommand;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.IGalath;
import com.trolmastercard.sexmod.network.DummyWorldClient;
import com.trolmastercard.sexmod.render.util.RenderPositionUtil;
import com.trolmastercard.sexmod.util.AngleUtil;
import com.trolmastercard.sexmod.util.FloatVec3;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib3.core.AnimationState;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.resource.GeckoLibCache;
import software.bernie.shadowed.eliotlash.molang.MolangParser;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.util.MiscUtil;

public class GalathGeoModel extends GirlGeoModel {
   public static ResourceLocation GALATH_TEXTURE = new ResourceLocation("sexmod", "textures/entity/galath/galath.png");
   float lastLickWobble = 0.0F;
   long attackStartTick = -1L;
   long attackEndTick = -1L;

   public GalathGeoModel() {
      this.outfitModelLocations = this.getOutfitModelLocations();
   }

   @Override
   protected ResourceLocation[] getOutfitModelLocations() {
      return new ResourceLocation[]{
         new ResourceLocation("sexmod", "geo/galath/galath.geo.json"),
         new ResourceLocation("sexmod", "geo/galath/galath.geo.json"),
         new ResourceLocation("sexmod", "geo/galath/galath_con_mang.geo.json")
      };
   }

   @Override
   public ResourceLocation getModelLocation(GirlEntity girl) {
      if (girl.world instanceof DummyWorldClient) {
         return this.outfitModelLocations[0];
      }

      if (((IGalath)girl).isWithMang()) {
         return this.outfitModelLocations[2];
      }

      // BUG (suspected): no bounds check on CURRENT_MODEL before indexing
      // outfitModelLocations (the parent's out-of-range fallback is bypassed here),
      // so a CURRENT_MODEL >= 3 would throw an AIOOBE.
      return this.outfitModelLocations[girl.getDataManager().get(GirlEntity.CURRENT_MODEL)];
   }

   @Override
   public ResourceLocation getTexture() {
      return GALATH_TEXTURE;
   }

   @Override
   public ResourceLocation getAnimationLocation(GirlEntity girl) {
      return new ResourceLocation("sexmod", "animations/galath/galath.animation.json");
   }

   @Override
   protected boolean shouldRotateHead(GirlEntity girl) {
      if (!(girl instanceof GalathEntity)) {
         return true;
      }

      GalathEntity galathEntity = (GalathEntity)girl;

      if (galathEntity.isOwned()) {
         return true;
      }

      return galathEntity.getAttackTarget() == null;

   }

   @Override
   public void setLivingAnimations(GirlEntity girl, Integer integer, AnimationEvent animationEvent) {
      this.updateMasturbateMolangValues(girl);
      super.setLivingAnimations(girl, integer, animationEvent);
      this.updateRotationToolFromCameraAngles(girl);
      this.updateRapeChargeBody(girl);
      this.updateAttackSwordBody(girl);
      this.updateKnockoutFlyBody(girl);
      this.updateBraAndNippleBones(girl);
      this.updateWingsVisibility(girl);
      this.hideCoinBone(girl);
      this.updateFutaBones();
      this.cacheBodyPoseToEntity(girl);
      this.updatePussyLickingHead(girl);
      this.updateHugMangTransition(girl);
      if (!(girl instanceof GalathEntity)) {
         return;
      }

      GalathEntity galathEntity = (GalathEntity)girl;

      galathEntity.headPitch = this.getAnimationProcessor().getBone("head").getRotationX();
      if (galathEntity.isWithMang()) {
         ManglelieGeoModel.updateAttachedManglelieBones(galathEntity, this.getAnimationProcessor(), animationEvent.getPartialTick());
      }

   }

   void updatePussyLickingHead(GirlEntity girlEntity) {
      if (!SexAction.isGirlDoingAny(girlEntity, SexAction.PUSSY_LICKING)) {
         return;
      }

      if (!(girlEntity instanceof GalathEntity)) {
         return;
      }

      if (this.mc.isGamePaused()) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone("head");
      float f2 = this.mc.getRenderPartialTicks() + (float)this.mc.player.ticksExisted;
      FloatVec3 floatVec3 = this.calculateLickingHeadAngles((GalathEntity)girlEntity, f2);
      iBone.setRotationX(iBone.getRotationX() + floatVec3.x);
      iBone.setRotationY(iBone.getRotationY() + floatVec3.y);
      iBone.setRotationZ(iBone.getRotationZ() + floatVec3.z);
      if (girlEntity.getCurrentAction() != SexAction.PUSSY_LICKING || ((GalathEntity)girlEntity).pussyLickingActive) {
         return;
      }

      float f = (float)(Math.sin(f2 * 0.3f) * 10.0);
      boolean crossedToPositive = f > 0.0f && this.lastLickWobble < 0.0f;
      boolean crossedToNegative = f < 0.0f && this.lastLickWobble > 0.0f;
      if (crossedToPositive || crossedToNegative) {
         girlEntity.playSoundAt(ModSounds.pickRandomSound(ModSounds.GIRLS_ALLIE_LIPSOUND));
      }
      this.lastLickWobble = f;
   }

   FloatVec3 calculateLickingHeadAngles(GalathEntity galathEntity, float f) {
      return MathUtil.lerp(this.createLickWobbleAngles(f), FloatVec3.ZERO, (double)galathEntity.getWingFlapFactor(this.mc.getRenderPartialTicks()));
   }

   FloatVec3 createLickWobbleAngles(float f) {
      return new FloatVec3(
         (float)Math.sin((double)(f * 0.3F)) * AngleUtil.toRadians(10.0F),
         (float)Math.sin((double)(f * 0.15F)) * AngleUtil.toRadians(7.0F),
         (float)Math.sin((double)f * -0.15) * AngleUtil.toRadians(7.0F)
      );
   }

   void cacheBodyPoseToEntity(GirlEntity girl) {
      if (!(girl instanceof GalathEntity)) {
         return;
      }

      GalathEntity galathEntity = (GalathEntity)girl;
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone = animationProcessor.getBone("body");
      galathEntity.bodyRotationY = iBone.getRotationY();
      galathEntity.bodyScaleY = iBone.getScaleY();
   }

   void updateHugMangTransition(GirlEntity girl) {
      if (girl.actionController.getAnimationState() != AnimationState.Transitioning) {
         return;
      }

      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      SexAction sexAction = girl.getCurrentAction();
      if (sexAction == SexAction.HUG_MANG) {
         IBone iBone = animationProcessor.getBone("body2");

         if (iBone == null) {
            return;
         }

         iBone.setPositionX(0.0F);
         iBone.setPositionY(-0.53F);
         iBone.setPositionZ(-40.05F);
      }
   }

   void updateMasturbateMolangValues(GirlEntity girl) {
      if (ClientProxy.IS_PRELOADING) {
         return;
      }

      if (girl.getCurrentAction() != SexAction.MASTERBATE) {
         return;
      }

      Object object = girl.getMasterPlayer();
      if (object == null) {
         object = this.mc.player;
      }

      MolangParser molangParser = GeckoLibCache.getInstance().parser;
      Vec3d vec3d = RenderPositionUtil.getRelativePositionAtEyeHeight(girl, (EntityPlayer)object, this.mc.getRenderPartialTicks())
         .add(girl.getBonePosition("head"));
      float f = (float)AngleUtil.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - girl.getSyncedYaw();
      float f3 = (float)AngleUtil.toDegrees(Math.atan2(vec3d.y, Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z)));
      double d = Math.abs(vec3d.x) + Math.abs(vec3d.y) + Math.abs(vec3d.z);
      double d4 = d * 7.0 + -20.0;
      double d5 = d * 5.0 + -20.0;
      molangParser.setValue("pitch", d4 + (double)f3 - 80.0);
      molangParser.setValue("armpitch", d5 + (double)f3 + -110.0);
      molangParser.setValue("armyaw", (double)(f + 80.0F));
      molangParser.setValue("yaw", (double)(f + 90.0F));
   }

   void updateFutaBones() {
      if (ClientProxy.IS_PRELOADING) {
         return;
      }

      this.getAnimationProcessor().getBone("futaCock").setHidden(!FutaCommand.futaEnabled);
      this.getAnimationProcessor().getBone("futaBallLL").setHidden(!FutaCommand.futaEnabled);
      this.getAnimationProcessor().getBone("futaBallLR").setHidden(!FutaCommand.futaEnabled);
   }

   void hideCoinBone(GirlEntity girl) {
      if (!(girl instanceof PlayerGirlEntity)) {
         return;
      }

      this.getAnimationProcessor().getBone("coin").setHidden(true);
   }

   void updateWingsVisibility(GirlEntity girl) {
      this.getAnimationProcessor().getBone("wings").setHidden(!((IGalath)girl).isWingsVisible());
   }

   void updateBraAndNippleBones(GirlEntity girlEntity) {
      AnimationProcessor animationProcessor = this.getAnimationProcessor();
      IBone iBone4 = animationProcessor.getBone("nippleR");
      IBone iBone5 = animationProcessor.getBone("nippleL");
      IBone iBone6 = animationProcessor.getBone("braBoobL");
      IBone iBone7 = animationProcessor.getBone("braBoobR");
      IBone iBone8 = animationProcessor.getBone("slip");
      boolean flag3 = ((IGalath)((Object)girlEntity)).isNaked();
      boolean flag4 = SexAction.isGirlDoingAny(girlEntity, SexAction.PUSSY_LICKING, SexAction.MASTERBATE_SITTING, SexAction.MASTERBATE_SITTING_CUM);
      if (iBone4 == null) {
         return;
      }

      if (iBone6 == null) {
         return;
      }

      iBone4.setHidden(!flag3);
      iBone5.setHidden(!flag3);
      iBone6.setHidden(flag3);
      iBone7.setHidden(flag3);
      iBone8.setHidden(flag3 || flag4);
   }

   void updateKnockoutFlyBody(GirlEntity girl) {
      if (!(girl instanceof GalathEntity)) {
         return;
      }

      if (!girl.getDataManager().get(GalathEntity.KNOCKED_OUT)) {
         return;
      }

      if (girl.getCurrentAction() != SexAction.KNOCK_OUT_FLY) {
         return;
      }

      IBone iBone = this.getAnimationProcessor().getBone("body");
      Vec3d vec3d = new Vec3d(girl.lastTickPosX, girl.lastTickPosY, girl.lastTickPosZ);
      Vec3d vec3d2 = girl.getPositionVector().subtract(vec3d);
      boolean flag2 = Math.abs(vec3d2.x) + Math.abs(vec3d2.z) < 0.01F;

      if (flag2) {
         iBone.setRotationX(AngleUtil.toRadians(-90.0F));
         iBone.setPositionY(0.0F);
         iBone.setPositionZ(0.0F);
         return;
      }

      Vec3d vec3d3 = computeCurrentMotionAngles(girl);
      iBone.setRotationX(-((float)vec3d3.x));
      iBone.setPositionY((float)vec3d3.y);
      iBone.setPositionZ((float)vec3d3.z);
   }

   void updateRapeChargeBody(GirlEntity girl) {
      if (!(girl instanceof GalathEntity)) {
         return;
      }

      if (girl.getCurrentAction() != SexAction.RAPE_CHARGE) {
         return;
      }

      Vec3d vec3d = computeCurrentMotionAngles(girl);
      IBone iBone = this.getAnimationProcessor().getBone("body");
      IBone iBone2 = this.getAnimationProcessor().getBone("rotationTool");
      iBone2.setRotationX((float)vec3d.x);
      iBone.setPositionY((float)vec3d.y);
      iBone.setPositionZ((float)vec3d.z);
      float f = girl.getDataManager().get(GalathEntity.RAPE_ORBIT_PROGRESS);
      iBone.setRotationY(AngleUtil.toRadians(f * 180.0F));
   }

   void updateAttackSwordBody(GirlEntity girlEntity) {
      if (!(girlEntity instanceof GalathEntity)) {
         return;
      }

      GalathEntity galathEntity = (GalathEntity)girlEntity;
      if (galathEntity.getCurrentAction() != SexAction.ATTACK_SWORD) {
         this.attackStartTick = -1L;
         this.attackEndTick = -1L;
         return;
      }

      int n = galathEntity.getSwordAttackTicks();
      if (n == 24 && this.attackStartTick == -1L) {
         this.attackStartTick = this.mc.world.getTotalWorldTime();
         this.attackEndTick = this.attackStartTick + 8L;
      }

      if (!MiscUtil.isInRange(n, 24.0, 32.0)) {
         return;
      }

       IBone iBone = this.getAnimationProcessor().getBone("body");
       Vec3d vec3d = GalathGeoModel.computeMotionAnglesToGirl(galathEntity, galathEntity.getSyncedPosition());
       float f = ((float)Minecraft.getMinecraft().world.getTotalWorldTime() + this.mc.getRenderPartialTicks() - (float)this.attackStartTick) / (float)(this.attackEndTick - this.attackStartTick);
       vec3d = MathUtil.lerp(vec3d, Vec3d.ZERO, (double)f);
       iBone.setRotationX((float)vec3d.x);
       iBone.setPositionY((float)vec3d.y);
       iBone.setPositionZ((float)vec3d.z);
   }

   void updateRotationToolFromCameraAngles(GirlEntity girlEntity) {
      float f = 0.0F;

      switch (girlEntity.getCurrentAction()) {
         case BOOST:
            if (SexAction.BOOST.ticksPlaying[1] > 13 && SexAction.BOOST.ticksPlaying[1] < 40) {
               f = 45.0F;
            }
            break;
         case FLY:
         case CONTROLLED_FLIGHT:
            break;
         default:
            return;
      }

      float f2 = Minecraft.getMinecraft().getRenderPartialTicks();
      IBone iBone = this.getAnimationProcessor().getBone("rotationTool");
      CameraAngles cameraAngles = ((IGalath)girlEntity).getCameraAngles();
      iBone.setRotationX((float)MathUtil.lerp(cameraAngles.prevPitchAngle + (double)f, cameraAngles.pitchAngle + (double)f, (double)f2));
      iBone.setRotationZ((float)MathUtil.lerp(cameraAngles.prevYawAngle, cameraAngles.yawAngle, (double)f2));
   }

   @Override
   public String[] getHelmetBones() {
      return new String[]{"armorHelmet"};
   }

}
