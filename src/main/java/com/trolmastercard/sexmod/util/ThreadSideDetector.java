package com.trolmastercard.sexmod.util;

import com.trolmastercard.sexmod.Main;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class ThreadSideDetector {
   public static boolean isServerThread() {
      String string = Thread.currentThread().getName().toLowerCase();

      if (string.contains("server")) {
         return true;
      }

      if (string.contains("client")) {
         return false;
      }

      MinecraftServer minecraftServer = FMLCommonHandler.instance().getMinecraftServerInstance();

      if (minecraftServer == null) {
         return false;
      }

      boolean flag = minecraftServer.isCallingFromMinecraftThread();
      Main.LOGGER.warn("couldn't clarify if is running on a server or client thread. Came to the solution onServer=" + flag);
      return flag;
   }

}
