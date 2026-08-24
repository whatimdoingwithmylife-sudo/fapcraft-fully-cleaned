package com.trolmastercard.sexmod.command;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TextComponentString;


import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.client.IClientCommand;

public class WhitelistServerCommand extends CommandBase implements IClientCommand {
   public static final WhitelistServerCommand INSTANCE = new WhitelistServerCommand();

   @Override
   public String getName() {
      return "whitelistserver";
   }

   @Override
   public String getUsage(ICommandSender iCommandSender) {
      return "/whitelistserver";
   }

   public boolean allowUsageWithoutPrefix(ICommandSender iCommandSender, String string) {
      return false;
   }

   @Override
   public boolean checkPermission(MinecraftServer minecraftServer, ICommandSender iCommandSender) {
      return true;
   }

   @Override
   public void execute(MinecraftServer minecraftServer, ICommandSender iCommandSender, String[] stringArray) {
      String string = CustomModelManager.getCurrentServerIp();
      if (string == null) {
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.YELLOW + "This is a multiplayer feature only"));
         return;
      }
      if (CustomModelManager.isServerWhitelisted(string)) {
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.GREEN + "Server is already whitelisted :)"));
         return;
      }
      boolean bl = stringArray.length > 0 && "confirm".equals(stringArray[0]);
      if (!bl) {
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.YELLOW + "By whitelisting this server, you allow the server to send you the custom models that are used on it"));
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.RED + "ONLY WHITELIST SERVERS, WHOSE SERVER OWNER YOU KNOW AND TRUST"));
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.YELLOW + "to confirm your decision type:"));
         iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.GREEN + "/whitelistserver confirm"));
         return;
      }
      CustomModelManager.addServerToWhitelist(string);
      iCommandSender.sendMessage(new TextComponentString((Object)TextFormatting.GREEN + "confirmed :)"));
      CustomModelManager.requestServerModels();
   }


}
