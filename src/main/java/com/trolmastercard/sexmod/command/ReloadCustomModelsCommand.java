package com.trolmastercard.sexmod.command;

import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.RequestServerModelAvailabilityPacket;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class ReloadCustomModelsCommand extends CommandBase {
   public static final ReloadCustomModelsCommand INSTANCE = new ReloadCustomModelsCommand();

   @Override
   public String getName() {
      return "reloadcustommodels";
   }

   @Override
   public String getUsage(ICommandSender iCommandSender) {
      return "/reloadcustommodels";
   }

   @Override
   public int getRequiredPermissionLevel() {
      return 2;
   }

   @Override
   public void execute(MinecraftServer minecraftServer, ICommandSender iCommandSender, String[] stringArray) throws CommandException {
      CustomModelManager.reloadModels(false);

      for (EntityPlayerMP var5 : minecraftServer.getPlayerList().getPlayers()) {
         minecraftServer.addScheduledTask(() -> ModNetwork.network.sendTo(new RequestServerModelAvailabilityPacket(CustomModelManager.getModelVersions()), var5));
      }
   }
}
