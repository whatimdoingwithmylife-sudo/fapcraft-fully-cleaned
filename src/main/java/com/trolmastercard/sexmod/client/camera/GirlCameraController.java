package com.trolmastercard.sexmod.client.camera;

import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent.CameraSetup;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.render.PlayerGirlGeoRenderer;
import javax.vecmath.Vector2f;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.item.ItemBow;

public class GirlCameraController {
   public static final float MARKER_PARTIAL_TICK = 1.2345679F;
   Vec3d savedPlayerPos = null;
   Vec3d savedPlayerLastTickPos = null;
   PlayerGirlEntity lastEyeHeightGirl = null;
   boolean isEyeHeightOverridden = false;

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderPlayerPre(Pre pre) {
      if (pre.getPartialRenderTick() == 1.2345679F) {
         return;
      }

      PlayerGirlEntity.registerOwnedGirls();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(pre.getEntityPlayer().getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      pre.setCanceled(true);
      renderGirlForPlayer(playerGirlEntity, pre.getEntityPlayer(), pre.getX(), pre.getY(), pre.getZ(), pre.getPartialRenderTick());
   }

   @SideOnly(Side.CLIENT)
   public static void renderGirlForPlayer(PlayerGirlEntity playerGirlEntity, EntityPlayer entityPlayer, double d, double d2, double d3, float f) {
      Minecraft minecraft = Minecraft.getMinecraft();
      entityPlayer = playerGirlEntity.resolveRenderedPlayer(entityPlayer);
      if (entityPlayer.isInvisibleToPlayer(minecraft.player) && !playerGirlEntity.shouldRenderInvisiblePlayer()) {
         return;
      }

      RenderManager renderManager = minecraft.getRenderManager();
        playerGirlEntity.rotationYaw = entityPlayer.rotationYaw;
        playerGirlEntity.prevRotationYawHead = entityPlayer.prevRotationYawHead;
        playerGirlEntity.rotationYawHead = entityPlayer.rotationYawHead;
        playerGirlEntity.prevRotationPitch = entityPlayer.prevRotationPitch;
        playerGirlEntity.rotationPitch = entityPlayer.rotationPitch;
        playerGirlEntity.prevRotationYaw = entityPlayer.prevRotationYaw;
        playerGirlEntity.prevPosX = entityPlayer.prevPosX;
        playerGirlEntity.prevPosY = entityPlayer.prevPosY;
        playerGirlEntity.prevPosZ = entityPlayer.prevPosZ;
        playerGirlEntity.lastTickPosX = entityPlayer.lastTickPosX;
        playerGirlEntity.lastTickPosY = entityPlayer.lastTickPosY;
        playerGirlEntity.lastTickPosZ = entityPlayer.lastTickPosZ;
        playerGirlEntity.renderYawOffset = entityPlayer.renderYawOffset;
        playerGirlEntity.prevRenderYawOffset = entityPlayer.prevRenderYawOffset;
        playerGirlEntity.playerSneaking = entityPlayer.isSneaking();
        playerGirlEntity.playerSprinting = entityPlayer.isSprinting();
        playerGirlEntity.playerRiding = entityPlayer.isRiding();
        playerGirlEntity.playerOnGround = entityPlayer.onGround;
      playerGirlEntity.playerUsingItem = entityPlayer.getItemInUseCount() != 0;
      double d4 = entityPlayer.lastTickPosX - entityPlayer.posX;
      double d5 = entityPlayer.posZ - entityPlayer.lastTickPosZ;
      double d6 = Math.PI / 180 * (double)entityPlayer.rotationYaw;
      playerGirlEntity.playerMovementDirection = new Vector2f((float)(d4 * Math.cos(d6) + d5 * Math.sin(d6)), (float)(d4 * Math.sin(d6) + d5 * Math.cos(d6)));
      float f2 = playerGirlEntity.shouldMirrorPlayerActions() ? GirlCameraController.computeRenderYOffset(playerGirlEntity, entityPlayer) : 0.0f;

      PlayerGirlGeoRenderer.pendingForceRender = true;
      renderManager.renderEntity(playerGirlEntity, d, d2 + (double)f2, d3, 90.0f, f, false);
   }

   static float computeRenderYOffset(PlayerGirlEntity playerGirlEntity, EntityPlayer entityPlayer) {
      if (playerGirlEntity.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS).booleanValue()) {
         return 0.0f;
      }

      if ((entityPlayer.getHeldItemMainhand().getItem() instanceof ItemBow || entityPlayer.getHeldItemOffhand().getItem() instanceof ItemBow)
          && playerGirlEntity.playerUsingItem) {
         playerGirlEntity.setCurrentAction(SexAction.BOW);
      }

      if (playerGirlEntity.getCurrentAction() == SexAction.BOW && !playerGirlEntity.playerUsingItem) {
         playerGirlEntity.setCurrentAction(SexAction.NULL);
      }

      if (playerGirlEntity.getCurrentAction() == SexAction.BOW) {
         playerGirlEntity.rotationYaw = playerGirlEntity.rotationYawHead;
         playerGirlEntity.renderYawOffset = playerGirlEntity.rotationYawHead;
         playerGirlEntity.prevRenderYawOffset = playerGirlEntity.prevRotationYawHead;
      }

      if (!playerGirlEntity.playerRiding) {
         return 0.0f;
      }

      return entityPlayer.getRidingEntity() instanceof EntityBoat ? 0.4f : 0.2f;
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderTick(RenderTickEvent renderTickEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.player == null) {
         return;
      }
      if (renderTickEvent.phase == Phase.END) {
         if (this.savedPlayerPos != null) {
            minecraft.player.setPosition(this.savedPlayerPos.x, this.savedPlayerPos.y, this.savedPlayerPos.z);
            minecraft.player.lastTickPosX = this.savedPlayerLastTickPos.x;
            minecraft.player.lastTickPosY = this.savedPlayerLastTickPos.y;
            minecraft.player.lastTickPosZ = this.savedPlayerLastTickPos.z;
            this.savedPlayerPos = null;
            this.savedPlayerLastTickPos = null;
         }
         return;
      }
      if (minecraft.gameSettings.thirdPersonView != 0) {
         return;
      }
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());
      if (playerGirlEntity == null) {
         return;
      }
      if (!playerGirlEntity.shouldOverrideCamera()) {
         return;
      }
      this.savedPlayerPos = minecraft.player.getPositionVector();
      this.savedPlayerLastTickPos = new Vec3d(minecraft.player.lastTickPosX, minecraft.player.lastTickPosY, minecraft.player.lastTickPosZ);
      Vec3d vec3d = playerGirlEntity.getBonePosition("girlCam");
      vec3d = playerGirlEntity.adjustCameraPosition(vec3d, renderTickEvent.renderTickTime);
      vec3d = vec3d.add(MathUtil.lerp(this.savedPlayerLastTickPos, this.savedPlayerPos, (double)renderTickEvent.renderTickTime));
      minecraft.player.posX = vec3d.x;
      minecraft.player.posY = vec3d.y - (double)minecraft.player.getEyeHeight();
      minecraft.player.posZ = vec3d.z;
      minecraft.player.lastTickPosX = vec3d.x;
      minecraft.player.lastTickPosY = vec3d.y - (double)minecraft.player.getEyeHeight();
      minecraft.player.lastTickPosZ = vec3d.z;
      SexAction sexAction = playerGirlEntity.getCurrentAction();
      float girlYaw = playerGirlEntity.getSyncedYaw().floatValue();
      if (playerGirlEntity.handleCameraRotation(sexAction, minecraft.player)) {
         return;
      }
      if (sexAction.flipGirlYaw) {
         girlYaw += 180.0F;
      }
      if (minecraft.player.rotationPitch > sexAction.maxGirlPitch) {
         minecraft.player.rotationPitch = sexAction.maxGirlPitch;
         minecraft.player.prevRotationPitch = sexAction.maxGirlPitch;
      }
      if (minecraft.player.rotationPitch < sexAction.minGirlPitch) {
         minecraft.player.rotationPitch = sexAction.minGirlPitch;
         minecraft.player.prevRotationPitch = sexAction.minGirlPitch;
      }
      if (minecraft.player.rotationYaw > girlYaw + 90.0F) {
         minecraft.player.rotationYaw = girlYaw + 90.0F;
         minecraft.player.prevRotationYaw = girlYaw + 90.0F;
      }
      if (minecraft.player.rotationYaw < girlYaw - 90.0F) {
         minecraft.player.rotationYaw = girlYaw - 90.0F;
         minecraft.player.prevRotationYaw = girlYaw - 90.0F;
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onCameraSetup(CameraSetup cameraSetup) {
      Minecraft minecraft = Minecraft.getMinecraft();

      if (minecraft.player == null) {
         return;
      }

      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      if (!playerGirlEntity.shouldFlipCamera()) {
         return;
      }

      if (!playerGirlEntity.shouldBeAtTargetPos()) {
         return;
      }

      cameraSetup.setRoll(180.0F);
      cameraSetup.setPitch(-cameraSetup.getPitch());
      cameraSetup.setYaw(-cameraSetup.getYaw());
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent renderWorldLastEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();

      if (this.savedPlayerPos == null) {
         return;
      }

      if (minecraft.gameSettings.thirdPersonView != 0) {
         return;
      }

      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      Vec3d vec3d = minecraft.player.getPositionVector();
      Vec3d vec3d2 = MathUtil.lerp(this.savedPlayerLastTickPos, this.savedPlayerPos, (double)renderWorldLastEvent.getPartialTicks());
      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      renderGirlForPlayer(playerGirlEntity, minecraft.player, vec3d3.x, vec3d3.y, vec3d3.z, renderWorldLastEvent.getPartialTicks());
      GlStateManager.enableLighting();
      GlStateManager.enableDepth();
      GlStateManager.enableAlpha();
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderTickEyeHeight(RenderTickEvent renderTickEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.player == null) {
         return;
      }
      if (renderTickEvent.phase == Phase.END) {
         return;
      }
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());
      if (playerGirlEntity == null) {
         if (this.isEyeHeightOverridden) {
            this.isEyeHeightOverridden = false;
            minecraft.player.eyeHeight = minecraft.player.getDefaultEyeHeight();
         }
         return;
      }
      if (playerGirlEntity.shouldBeAtTargetPos()) {
         if (this.isEyeHeightOverridden) {
            this.isEyeHeightOverridden = false;
            minecraft.player.eyeHeight = minecraft.player.getDefaultEyeHeight();
         }
         return;
      }
      if (this.lastEyeHeightGirl != playerGirlEntity) {
         renderGirlForPlayer(playerGirlEntity, minecraft.player, 0.0, 500.0, 0.0, renderTickEvent.renderTickTime);
         this.lastEyeHeightGirl = playerGirlEntity;
      }
      minecraft.player.eyeHeight = playerGirlEntity.getCameraHeight();
      this.isEyeHeightOverridden = true;
   }

}
