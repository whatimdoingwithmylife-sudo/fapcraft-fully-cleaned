package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.init.ModNetwork;
import java.util.UUID;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GenderSwapPromptManager {
   public static GenderSwapPromptManager INSTANCE;
   private GenderSwapPromptManager.a pendingPrompt;

   public void tick() {
      if (INSTANCE.pendingPrompt == null) {
         return;
      }

      if (--INSTANCE.pendingPrompt.timeLeft <= 0.0F) {
         Minecraft.getMinecraft().player.sendMessage(new TextComponentString(TextFormatting.DARK_PURPLE + I18n.format("genderswap.sexpromt.timeout")));
         this.clearPrompt();
      }

   }

   public GenderSwapPromptManager.a getPendingPrompt() {
      return INSTANCE.pendingPrompt;
   }

   void clearPrompt() {
      INSTANCE.pendingPrompt = null;
   }

   public void showPrompt(@Nonnull GenderSwapPromptManager.a param1) {
      World world = Minecraft.getMinecraft().player.world;
      EntityPlayer femalePlayer = world.getPlayerEntityByUUID(param1.femalePlayerUuid);
      EntityPlayer malePlayer = world.getPlayerEntityByUUID(param1.malePlayerUuid);
      if (malePlayer == null || femalePlayer == null) {
         return;
      }

      TextComponentString promptMessage = new TextComponentString(
         TextFormatting.LIGHT_PURPLE
            + (param1.targetIsFemale ? malePlayer.getName() : femalePlayer.getName())
            + " "
            + TextFormatting.DARK_PURPLE
            + I18n.format("genderswap.sexpromt.playerxaskedfory")
            + " "
            + TextFormatting.LIGHT_PURPLE
            + I18n.format(param1.actionKey));
      TextComponentString autoDeletionMessage = new TextComponentString(
         TextFormatting.DARK_PURPLE + I18n.format("genderswap.sexpromt.autodeletion"));
      TextComponentString acceptDeclineMessage = new TextComponentString(
         TextFormatting.DARK_PURPLE
            + "[ "
            + TextFormatting.LIGHT_PURPLE
            + I18n.format("genderswap.sexpromt.accept")
            + TextFormatting.DARK_PURPLE
            + " | "
            + TextFormatting.LIGHT_PURPLE
            + I18n.format("genderswap.sexpromt.decline")
            + TextFormatting.DARK_PURPLE
            + " ]");
      femalePlayer.sendMessage(promptMessage);
      femalePlayer.sendMessage(autoDeletionMessage);
      femalePlayer.sendMessage(acceptDeclineMessage);
      this.pendingPrompt = param1;
   }

   @SubscribeEvent
   public void onClientChat(ClientChatEvent clientChatEvent) {
      if (INSTANCE.getPendingPrompt() == null) {
         return;
      }

      String string = clientChatEvent.getMessage().toLowerCase();
      if (string.equals(I18n.format("genderswap.sexpromt.accept").toLowerCase())) {
         GenderSwapPromptManager.a var3 = INSTANCE.getPendingPrompt();
         this.sendStartAnimationPacket(var3.actionKey, var3.femalePlayerUuid, var3.malePlayerUuid);
         this.clearPrompt();
         clientChatEvent.setCanceled(true);
      }

      if (string.equals(I18n.format("genderswap.sexpromt.decline").toLowerCase())) {
         Minecraft.getMinecraft()
            .player
            .sendMessage(new TextComponentString(TextFormatting.DARK_PURPLE + I18n.format("genderswap.sexpromt.declineconformation")));
         this.clearPrompt();
         clientChatEvent.setCanceled(true);
      }

   }

   void sendStartAnimationPacket(String string, UUID uuid, UUID uuid2) {
      ModNetwork.network.sendToServer(new StartStandingSexAnimationPacket(uuid, uuid2, string));
   }

   public static class a {
      public String actionKey;
      public UUID malePlayerUuid;
      public UUID femalePlayerUuid;
      public float timeLeft;
      boolean targetIsFemale;

      public a(String string, UUID uuid, UUID uuid2, boolean flag) {
         this.actionKey = string;
         this.malePlayerUuid = uuid;
         this.femalePlayerUuid = uuid2;
         this.timeLeft = 1200.0F;
         this.targetIsFemale = flag;
      }
   }
}
