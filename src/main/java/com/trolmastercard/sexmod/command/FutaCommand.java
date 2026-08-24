package com.trolmastercard.sexmod.command;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.util.MiscUtil;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ConcurrentModificationException;
import java.util.Random;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.IClientCommand;

public class FutaCommand extends CommandBase implements IClientCommand {
   static final String SETTINGS_FILE = "sexmod/futa";
   static final int PARTICLE_COUNT = 10;
   static final float PARTICLE_SPEED = 0.025F;
   public static boolean futaEnabled = true;
   public static final FutaCommand INSTANCE = new FutaCommand();

   public FutaCommand() {
      String string = "";
      // BUG (suspected): readLine() returns null for an empty settings file — the resulting NPE is swallowed and futaEnabled silently keeps its default.
      try (BufferedReader bufferedReader = new BufferedReader(new FileReader(SETTINGS_FILE))) {
         string = bufferedReader.readLine().toLowerCase();
      } catch (Exception exception) {
         // missing/unreadable settings file (e.g. first run) — keep the default futaEnabled = true
      }

      if ("".equals(string)) {
         return;
      }

      if ("true".equals(string)) {
         futaEnabled = true;
      }

      if ("false".equals(string)) {
         futaEnabled = false;
      }
   }

   @Override
   public String getName() {
      return "futa";
   }

   @Override
   public String getUsage(ICommandSender iCommandSender) {
      return "/futa <true|false>";
   }

   @Override
   public void execute(MinecraftServer minecraftServer, ICommandSender iCommandSender, String[] stringArray) throws CommandException {
      if (stringArray.length < 1) {
         this.sendUsageMessage(iCommandSender);
         return;
      }

      String string = stringArray[0].toLowerCase();

      if ("true".equals(string)) {
         futaEnabled = true;
      } else if ("false".equals(string)) {
         futaEnabled = false;
      } else {
         this.sendUsageMessage(iCommandSender);
         return;
      }

      // BUGFIX (R-d): ZKM's manual close-on-happy-path-only emulation replaced with real try-with-resources (the writer previously leaked on IOException).
      try (FileWriter fileWriter = new FileWriter(SETTINGS_FILE)) {
         fileWriter.write(string);
      } catch (IOException iOException4) {
         iOException4.printStackTrace();
      }

      try {
         for (GirlEntity girl : GirlEntity.getAllGirls()) {
            if (girl.isDead || !girl.world.isRemote || !(girl instanceof GalathEntity)) {
               continue;
            }

            Vec3d vec3d = girl.getBonePosition("cockParticles").add(girl.getPositionVector());
            Random random = girl.getRNG();
            for (int i = 0; i < PARTICLE_COUNT; i++) {
               girl.world
                  .spawnParticle(
                     EnumParticleTypes.DRAGON_BREATH,
                     vec3d.x,
                     vec3d.y,
                     vec3d.z,
                     (double)(random.nextFloat() * PARTICLE_SPEED * (float)MiscUtil.randomSign()),
                     (double)(random.nextFloat() * PARTICLE_SPEED * (float)MiscUtil.randomSign()),
                     (double)(random.nextFloat() * PARTICLE_SPEED * (float)MiscUtil.randomSign())
                  );
            }
         }
      } catch (ConcurrentModificationException concurrentModificationException) {
         // BUG (suspected): CME swallowed by ZKM; iterating GirlEntity.getAllGirls() while entities unload can skip the particle spawn.
         return;
      }
   }

   void sendUsageMessage(ICommandSender iCommandSender) {
      iCommandSender.sendMessage(
         new TextComponentString(
            String.format(
               "%sYou can either do %s/futa true %sor %s/futa false", TextFormatting.YELLOW, TextFormatting.GRAY, TextFormatting.YELLOW, TextFormatting.GRAY
            )
         )
      );
   }

   public boolean allowUsageWithoutPrefix(ICommandSender iCommandSender, String string) {
      return false;
   }

}
