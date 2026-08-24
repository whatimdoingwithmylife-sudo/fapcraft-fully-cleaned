package com.trolmastercard.sexmod.command;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.entity.tribe.TribeTask;
import com.trolmastercard.sexmod.render.GoblinNpcRenderer;
import com.trolmastercard.sexmod.render.GoblinPlayerRenderer;
import com.trolmastercard.sexmod.render.KoboldNpcRenderer;
import com.trolmastercard.sexmod.render.KoboldPlayerRenderer;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class DevDebugCommands {
   static final int DEV_FLOAT_COUNT = 60;
   public static float[] devFloats;

   public DevDebugCommands() {
      if (isDevEnvironment()) {
         devFloats = new float[DEV_FLOAT_COUNT];
      }
   }

   public static boolean isDevEnvironment() {
      return (Boolean)Launch.blackboard.get("fml.deobfuscatedEnvironment");
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientChatResetColor(ClientChatEvent clientChatEvent) {
      if (!isDevEnvironment()) {
         return;
      }

      if (!"resetcolor".equalsIgnoreCase(clientChatEvent.getMessage())) {
         return;
      }

      KoboldNpcRenderer.clearBoneColorCache();
      KoboldPlayerRenderer.clearBoneColorCache();
      GoblinNpcRenderer.clearBoneColorCache();
      GoblinPlayerRenderer.clearBoneColorCache();
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientChatSetFloat(ClientChatEvent clientChatEvent) {
      if (!isDevEnvironment()) {
         return;
      }

      String string = clientChatEvent.getOriginalMessage();
      String[] stringArray = string.split(" ");

      if (stringArray.length != 3) {
         return;
      }

      if (!"set".equalsIgnoreCase(stringArray[0])) {
         return;
      }

      int i;
      float f;
      try {
         i = Integer.parseInt(stringArray[1]);
         f = Float.parseFloat(stringArray[2]);
         if (devFloats.length - 1 < i) {
            return;
         }
      } catch (Exception exception4) {
         return;
      }

      Minecraft.getMinecraft()
         .player
         .sendMessage(new TextComponentString(String.format("%sSet dev float N.%s from %s to %s", TextFormatting.GRAY, i, devFloats[i], f)));
      devFloats[i] = f;
      clientChatEvent.setCanceled(true);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientChatGetFloat(ClientChatEvent clientChatEvent) {
      if (!isDevEnvironment()) {
         return;
      }

      String string = clientChatEvent.getOriginalMessage();
      String[] stringArray = string.split(" ");

      if (stringArray.length != 2) {
         return;
      }

      if (!"get".equalsIgnoreCase(stringArray[0])) {
         return;
      }

      int i;
      try {
         i = Integer.parseInt(stringArray[1]);
         if (devFloats.length - 1 < i) {
            return;
         }
      } catch (Exception exception4) {
         return;
      }

      Minecraft.getMinecraft()
         .player
         .sendMessage(new TextComponentString(String.format("%sdev float N.%s is %s", TextFormatting.YELLOW, i, devFloats[i])));
      clientChatEvent.setCanceled(true);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onLivingHurt(LivingHurtEvent livingHurtEvent) {
      if (!isDevEnvironment()) {
         return;
      }

      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      EntityLivingBase livingBase = livingHurtEvent.getEntityLiving();

      if (!(livingBase instanceof KoboldEntity)) {
         return;
      }

      KoboldEntity koboldEntity = (KoboldEntity)livingBase;
      UUID uuid = TribeManager.getTribeIdForPlayer(playerSp.getPersistentID());

      for (TribeTask var8 : TribeManager.getTasks(uuid)) {
         this.sendDebugMessage("task: " + var8.getKind().name());
         this.sendDebugMessage("workers involved: ");

         for (KoboldEntity var10 : var8.getWorkers()) {
            this.sendDebugMessage(var10.getCharacterName() + " " + var10.getGirlUuid());
         }
      }

      this.sendDebugMessage("tribe contains my exact reference: " + TribeManager.getMembers(uuid).contains(koboldEntity));
      this.sendDebugMessage("tribe contains my ID: ");
      boolean flag = false;

      for (KoboldEntity var16 : TribeManager.getMembers(uuid)) {
         if (var16.getGirlUuid().equals(koboldEntity.getGirlUuid())) {
            flag = true;
         }
      }

      boolean flag2 = false;

      for (Entry<UUID, BlockPos> var18 : TribeManager.getMemberPositions(uuid, playerSp.world).entrySet()) {
         if (var18.getKey().equals(koboldEntity.getGirlUuid())) {
            flag2 = true;
         }
      }

      this.sendDebugMessage("loaded : " + flag);
      this.sendDebugMessage("saved : " + flag2);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onClientChatDebugInfo(ClientChatEvent clientChatEvent) {
      // BUG (suspected): the original code calls isDevEnvironment() but ignores the result —
      // these debug chat commands (time/girls/kobs/setcumtime) run in production builds too.
      isDevEnvironment();

      String string = clientChatEvent.getOriginalMessage().toLowerCase();
      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;

      if ("time".equals(string)) {
         playerSp.sendMessage(new TextComponentString(String.valueOf(playerSp.world.getTotalWorldTime())));
      }

      if ("girls".equals(string)) {
         List<GirlEntity> list = playerSp.world.getEntities(GirlEntity.class, var0 -> true);
         playerSp.sendMessage(new TextComponentString(String.valueOf(list.size())));

         for (GirlEntity girlEntity : list) {
            System.out.printf("%s at %s %s %s\n", girlEntity, girlEntity.posX, girlEntity.posY, girlEntity.posZ);
         }
      }

      if ("kobs".equals(string)) {
         UUID uUID = TribeManager.getTribeIdForPlayer(playerSp.getPersistentID());
         int i = TribeManager.getMemberCount(uUID);

         for (KoboldEntity koboldEntity2 : TribeManager.getMembers(uUID)) {
            this.sendDebugMessage(
               String.format(
                  "alive member %s at %s world.isremote? %s isdead %s girlID %s entityID %s",
                  koboldEntity2.getCharacterName(),
                  koboldEntity2.getPosition(),
                  koboldEntity2.world.isRemote,
                  koboldEntity2.isDead,
                  koboldEntity2.getGirlUuid(),
                  koboldEntity2.getEntityId()
               )
            );
            this.sendDebugMessage(
               playerSp.world.getEntitiesWithinAABB(KoboldEntity.class, new AxisAlignedBB(koboldEntity2.getPosition())).isEmpty()
                     ? "couldn't be located"
                     : "appears to actually exist"
            );
         }

         HashMap<UUID, BlockPos> hashMap = TribeManager.getMemberPositions(uUID, playerSp.world);

         for (Entry<UUID, BlockPos> entry : hashMap.entrySet()) {
            this.sendDebugMessage(String.format("saved pos of %s at %s", entry.getKey().toString(), entry.getValue().toString()));
         }

         this.sendDebugMessage("total amount members: " + i);
      }

      if (string.startsWith("setcumtime ")) {
         String[] stringArray = string.split(" ");

         long l;
         try {
            l = Long.parseLong(stringArray[1]);
         } catch (NullPointerException nullPointerException4) {
            // BUG (suspected): catches NPE instead of NumberFormatException — malformed input is not handled here.
            System.out.println("long: " + stringArray[1]);
            nullPointerException4.printStackTrace();
            return;
         }

         GalathOwnershipData.setLastCumDosageTime(playerSp.getPersistentID(), l);
         playerSp.sendMessage(new TextComponentString("set to: " + l));
      }
   }

   @SideOnly(Side.CLIENT)
   void sendDebugMessage(String string) {
      Minecraft.getMinecraft().player.sendMessage(new TextComponentString(string));
   }

}
