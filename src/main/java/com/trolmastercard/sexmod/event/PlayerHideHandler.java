package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.MathUtil;
import java.util.ConcurrentModificationException;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PlayerHideHandler {
   Vec3d savedPlayerPos = null;
   Vec3d savedLastTickPos = null;

   @SubscribeEvent
   public void onRenderPlayerPre(Pre event) {
      for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
         if (girlEntity.isDead || girlEntity.getPartnerUuid() == null || girlEntity.getCurrentAction() == SexAction.NULL) {
            continue;
         }
         EntityPlayer entityPlayer = event.getEntityPlayer();
         if (!girlEntity.getCurrentAction().hasPlayer) {
            continue;
         }
         if (girlEntity.getPartnerUuid().equals(entityPlayer.getPersistentID()) || girlEntity.getPartnerUuid().equals(entityPlayer.getUniqueID())) {
            event.setCanceled(true);
            return;
         }
      }
   }

   @SubscribeEvent
   public void onRenderHand(RenderHandEvent renderHandEvent) {
      Minecraft minecraft = Minecraft.getMinecraft();
      EntityPlayerSP entityPlayerSP = minecraft.player;
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(entityPlayerSP);
      if (playerGirlEntity != null && playerGirlEntity.shouldBeAtTargetPos()) {
         renderHandEvent.setCanceled(true);
         return;
      }
      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            UUID uUID = girlEntity.getPartnerUuid();
            SexAction sexAction = girlEntity.getCurrentAction();
            if (girlEntity.isDead || uUID == null || sexAction == null) {
               continue;
            }
            if (!sexAction.hasPlayer) {
               continue;
            }
            if (uUID.equals(entityPlayerSP.getUniqueID()) || uUID.equals(entityPlayerSP.getPersistentID())) {
               renderHandEvent.setCanceled(true);
               return;
            }
         }
      }
      catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; iterating GirlEntity.getAllGirls() during rendering can skip the hand-cancel check.
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onRenderTick(RenderTickEvent event) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.player == null) {
         return;
      }
      if (event.phase == TickEvent.Phase.END) {
         if (this.savedPlayerPos != null) {
            minecraft.player.setPosition(this.savedPlayerPos.x, this.savedPlayerPos.y, this.savedPlayerPos.z);
            minecraft.player.lastTickPosX = this.savedLastTickPos.x;
            minecraft.player.lastTickPosY = this.savedLastTickPos.y;
            minecraft.player.lastTickPosZ = this.savedLastTickPos.z;
            this.savedPlayerPos = null;
            this.savedLastTickPos = null;
         }
         return;
      }
      if (minecraft.gameSettings.thirdPersonView != 0) {
         return;
      }
      GirlEntity girlEntity = GirlEntity.getGirlByPartnerUuid(minecraft.player.getPersistentID(), false);
      if (girlEntity == null) {
         return;
      }
      if (!girlEntity.getCurrentAction().useBoyCam) {
         return;
      }
      if (girlEntity.shouldShowPlayer()) {
         return;
      }
      this.savedPlayerPos = minecraft.player.getPositionVector();
      this.savedLastTickPos = new Vec3d(minecraft.player.lastTickPosX, minecraft.player.lastTickPosY, minecraft.player.lastTickPosZ);
      Vec3d boyCamPos;
      if (girlEntity.shouldBeAtTargetPos()) {
         boyCamPos = girlEntity.getBonePosition("boyCam").add(girlEntity.getTargetPosition());
      } else {
         boyCamPos = girlEntity.getBonePosition("boyCam").add(MathUtil.lerp(new Vec3d(girlEntity.lastTickPosX, girlEntity.lastTickPosY, girlEntity.lastTickPosZ), girlEntity.getPositionVector(), (double)event.renderTickTime));
      }
      minecraft.player.posX = boyCamPos.x;
      minecraft.player.posY = boyCamPos.y - (double)minecraft.player.getEyeHeight();
      minecraft.player.posZ = boyCamPos.z;
      minecraft.player.lastTickPosX = boyCamPos.x;
      minecraft.player.lastTickPosY = boyCamPos.y - (double)minecraft.player.getEyeHeight();
      minecraft.player.lastTickPosZ = boyCamPos.z;
   }

}
