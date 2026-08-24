package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.trolmastercard.sexmod.client.gui.HornyMeterHudOverlay;
import com.trolmastercard.sexmod.entity.GirlEntity;

public class AnimationInputLock {
   private static boolean inputEnabled = true;
   public static boolean sneaking = false;
   public static boolean jumping = false;
   public static MovementInput movementInput;

   @SubscribeEvent
   public void onInputUpdate(InputUpdateEvent inputUpdateEvent) {
      movementInput = inputUpdateEvent.getMovementInput();
      sneaking = AnimationInputLock.movementInput.sneak;
      jumping = AnimationInputLock.movementInput.jump;
      if (inputEnabled) {
         return;
      }

      if (AnimationInputLock.movementInput.jump) {
         PlayerGirlEntity.endInteractionForLocalPlayer();
      }

      if (AnimationInputLock.movementInput.sneak) {
         GirlEntity.triggerAlternateAction(Minecraft.getMinecraft().player.getPersistentID());
      }

      if (AnimationInputLock.movementInput.jump && HornyMeterHudOverlay.hornyLevel >= 1.0) {
         GirlEntity.triggerOrgasmForPartner(Minecraft.getMinecraft().player.getPersistentID());
      }

      AnimationInputLock.movementInput.backKeyDown = false;
       AnimationInputLock.movementInput.forwardKeyDown = false;
       AnimationInputLock.movementInput.leftKeyDown = false;
       AnimationInputLock.movementInput.rightKeyDown = false;
       AnimationInputLock.movementInput.sneak = false;
       AnimationInputLock.movementInput.jump = false;
       AnimationInputLock.movementInput.moveForward = 0.0f;
       AnimationInputLock.movementInput.moveStrafe = 0.0f;
       Minecraft.getMinecraft().player.setVelocity(0.0, 0.0, 0.0);
   }

   public static boolean isInputEnabled() {
      return inputEnabled;
   }

   public static void setInputEnabled(boolean flag) {
      inputEnabled = flag;
      if (!flag) {
         showJumpExitHint();
      }

   }

   @SideOnly(Side.CLIENT)
   static void showJumpExitHint() {
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;

      if (!PlayerGirlEntity.hasGirlForPlayer(playerSp)) {
         return;
      }

      playerSp.sendStatusMessage(new TextComponentString("Jump to get out of the animation"), true);
   }

   @SubscribeEvent
   public void onMouseEvent(MouseEvent mouseEvent) {
      if (!inputEnabled && mouseEvent.isButtonstate()) {
         mouseEvent.setCanceled(true);
      }
   }

}
