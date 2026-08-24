package com.trolmastercard.sexmod.command;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.GoblinEntity;
import java.util.ConcurrentModificationException;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public class LocateGoblinLairCommand extends CommandBase {
   public static final LocateGoblinLairCommand INSTANCE = new LocateGoblinLairCommand();

   @Override
   public String getName() {
      return "locatenearestgoblinlair";
   }

   @Override
   public String getUsage(ICommandSender iCommandSender) {
      return "/locatenearestgoblinlair";
   }

   @Override
   public void execute(MinecraftServer minecraftServer, ICommandSender iCommandSender, String[] stringArray) throws CommandException {
      Entity entity = iCommandSender.getCommandSenderEntity();
      if (entity != null && entity.dimension != 0) {
         String string = entity.dimension == -1 ? (Object)((Object)TextFormatting.RED) + "Nether" : (Object)((Object)TextFormatting.DARK_PURPLE) + "End";
         iCommandSender.sendMessage(new TextComponentString((Object)((Object)TextFormatting.YELLOW) + "goblin lairs don't exist in the " + string));
         return;
      }
      GoblinEntity goblinEntity = null;
      try {
         for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
            if (!(girlEntity instanceof GoblinEntity)) {
               continue;
            }
            GoblinEntity goblinEntity2 = (GoblinEntity)girlEntity;
            if (!goblinEntity2.isQueen) {
               continue;
            }
            if (goblinEntity == null) {
               goblinEntity = goblinEntity2;
               continue;
            }
            if (!(goblinEntity2.getDistanceSq(iCommandSender.getPosition()) < goblinEntity.getDistanceSq(iCommandSender.getPosition()))) continue;
            goblinEntity = goblinEntity2;
         }
      }
      catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; iterating GirlEntity.getAllGirls() while entities unload can skip the nearest-lair search.
      }
      if (goblinEntity == null) {
         iCommandSender.sendMessage(new TextComponentString((Object)((Object)TextFormatting.RED) + "No nearby goblin lair found uwu"));
         return;
      }
      BlockPos blockPos = goblinEntity.getPosition();
      iCommandSender.sendMessage(new TextComponentString(String.format("%sgoblin lair found at %s%s %s%s %s%s", new Object[]{TextFormatting.YELLOW, TextFormatting.RED, blockPos.getX(), TextFormatting.GREEN, blockPos.getY(), TextFormatting.BLUE, blockPos.getZ()})));
   }

}
