package com.trolmastercard.sexmod.command;

import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UploadModelStringPacket;
import com.trolmastercard.sexmod.util.MiscUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.IClientCommand;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class SetModelCodeCommand extends CommandBase implements IClientCommand {
   public static final SetModelCodeCommand INSTANCE = new SetModelCodeCommand();

   public boolean allowUsageWithoutPrefix(ICommandSender iCommandSender, String string) {
      return false;
   }

   @Override
   public String getName() {
      return "setmodelcode";
   }

   @Override
   public String getUsage(ICommandSender iCommandSender) {
      return "/setmodelcode";
   }

   @Override
   public boolean checkPermission(MinecraftServer minecraftServer, ICommandSender iCommandSender) {
      return true;
   }

   @Override
   public void execute(MinecraftServer minecraftServer, ICommandSender iCommandSender, String[] stringArray) throws CommandException {
      Minecraft minecraft = Minecraft.getMinecraft();
      EntityPlayerSP playerSp = minecraft.player;
      String string = "";
      String string2 = "";
      if (stringArray.length > 0) {
         String[] stringArray2 = stringArray[0].split("\\|");
         string = stringArray2[0];
         if (stringArray2.length > 1) {
            string2 = stringArray2[1];
         }
      }

      RayTraceResult rayTraceResult = Minecraft.getMinecraft().objectMouseOver;
      GirlEntity girl2 = this.getTargetGirl(rayTraceResult);

      if (girl2 == null) {
         playerSp.sendStatusMessage(new TextComponentString("You gotta transform into the girl you want to apply the model-code to"), true);
         return;
      }

      if ("".equals(string2)) {
         ModNetwork.network.sendToServer(new UploadModelStringPacket(string, girl2.getGirlUuid()));
         playerSp.sendStatusMessage(new TextComponentString(this.buildStatusMessage(girl2)), true);
         return;
      }

      ModNetwork.network.sendToServer(new UploadModelStringPacket(string, girl2.getGirlUuid(), GirlEntity.decodeAppearanceIndices(string2)));
      playerSp.sendStatusMessage(new TextComponentString(this.buildStatusMessage(girl2)), true);
   }

   String buildStatusMessage(GirlEntity girl) {
      try {
         if (girl instanceof PlayerGirlEntity) {
            return TextFormatting.YELLOW + "applied model code to your player-" + MiscUtil.capitalize(CharacterType.ofEntity(girl).toString());
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }

      return TextFormatting.YELLOW + "applied model code to this " + girl.getCharacterName();
   }

   @SideOnly(Side.CLIENT)
   GirlEntity getTargetGirl(RayTraceResult rayTraceResult) {
      try {
         if (rayTraceResult == null) {
            return PlayerGirlEntity.getGirlByOwner(Minecraft.getMinecraft().player);
         }
      } catch (RuntimeException runtimeException) {
         throw new RuntimeException(runtimeException);
      }

      try {
         if (GirlEntity.isGirl(rayTraceResult.entityHit)) {
            return (GirlEntity)rayTraceResult.entityHit;
         }
      } catch (RuntimeException runtimeException2) {
         throw new RuntimeException(runtimeException2);
      }

      return PlayerGirlEntity.getGirlByOwner(Minecraft.getMinecraft().player);
   }

}
