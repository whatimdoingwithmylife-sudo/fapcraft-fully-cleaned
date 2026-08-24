package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.io.FileUtils;

public class DownloadServerModelPacket implements IMessage {
   boolean isValid;
   List<String> modelNames = new ArrayList<>();
   byte[] fileData;
   DownloadServerModelPacket.b fileType;
   String modelName;
   int totalCount = 0;

   public DownloadServerModelPacket() {
   }

   public DownloadServerModelPacket(List<String> list) {
      this.modelNames = list;
   }

   public DownloadServerModelPacket(byte[] value, DownloadServerModelPacket.b value2, String string) {
      this.fileData = value;
      this.fileType = value2;
      this.modelName = string;
   }

   public int getTotalCount() {
      return this.totalCount;
   }

   public void setTotalCount(int i) {
      this.totalCount = i;
   }

   public void fromBytes(ByteBuf byteBuf) {
      if (Main.proxy instanceof ClientProxy) {
         if (!CustomModelManager.isCurrentServerWhitelisted()) {
            return;
         }
         this.modelName = ByteBufUtils.readUTF8String(byteBuf);
         this.fileType = b.valueOf(ByteBufUtils.readUTF8String(byteBuf));
         this.totalCount = byteBuf.readInt();
         int n = byteBuf.readInt();
         this.fileData = new byte[n];
         for (int i = 0; i < n; ++i) {
            this.fileData[i] = byteBuf.readByte();
         }

         this.isValid = true;
         return;
      }
      int n = byteBuf.readInt();
      for (int i = 0; i < n; ++i) {
         this.modelNames.add(ByteBufUtils.readUTF8String(byteBuf));
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      if (Main.proxy instanceof ClientProxy) {
         byteBuf.writeInt(this.modelNames.size());

         for (String var7 : this.modelNames) {
            ByteBufUtils.writeUTF8String(byteBuf, var7);
         }
      } else {
         ByteBufUtils.writeUTF8String(byteBuf, this.modelName);
         ByteBufUtils.writeUTF8String(byteBuf, this.fileType.toString());
         byteBuf.writeInt(this.totalCount);
         byteBuf.writeInt(this.fileData.length);

         for (byte var5 : this.fileData) {
            byteBuf.writeByte(var5);
         }
      }
   }

   public static class Handler implements IMessageHandler<DownloadServerModelPacket, IMessage> {
      static int receivedCount = 0;

      @SideOnly(Side.CLIENT)
      void sendChatMessage(String string) {
         Minecraft.getMinecraft().player.sendMessage(new TextComponentString(string));
      }

      @SideOnly(Side.CLIENT)
      void reloadCustomModels() {
         Minecraft.getMinecraft().addScheduledTask(() -> CustomModelManager.reloadModels(true));
      }

      public IMessage onMessage(DownloadServerModelPacket downloadServerModelPacket, MessageContext messageContext) {
         if (!downloadServerModelPacket.isValid) {
            System.out.println("received an invalid Message @DownloadServerModel :(");
            return null;
         }
         if (!messageContext.side.isClient()) {
            MinecraftServer minecraftServer = FMLCommonHandler.instance().getMinecraftServerInstance();
            minecraftServer.addScheduledTask(() -> {
               List<String> list = downloadServerModelPacket.modelNames;
               ArrayList<DownloadServerModelPacket> arrayList = new ArrayList<DownloadServerModelPacket>();
               for (String string : list) {
                  String string2 = "sexmod_custom_models/" + string;
                  for (b b2 : b.values()) {
                     File file = new File(string2 + "/" + string + b2.ending);
                     if (!file.exists()) {
                        System.out.println(file.getAbsolutePath() + " doesnt exist lol");
                        continue;
                     }
                     byte[] byArray = null;
                     try {
                        byArray = FileUtils.readFileToByteArray(file);
                     }
                     catch (IOException iOException) {
                        throw new RuntimeException(iOException);
                     }
                     if (byArray == null) continue;
                     arrayList.add(new DownloadServerModelPacket(byArray, b2, string));
                  }
               }
               int n = arrayList.size();
               for (DownloadServerModelPacket downloadServerModelPacket2 : arrayList) {
                  downloadServerModelPacket2.setTotalCount(n);
                  minecraftServer.addScheduledTask(() -> ModNetwork.network.sendTo(downloadServerModelPacket2, messageContext.getServerHandler().player));
               }
            });
            return null;
         }
         if (!CustomModelManager.isCurrentServerWhitelisted()) {
            return null;
         }
         String string = downloadServerModelPacket.modelName;
         b b2 = downloadServerModelPacket.fileType;
         byte[] byArray = downloadServerModelPacket.fileData;
         String string2 = CustomModelManager.getModelsFolder() + "/" + string;
         File file = new File(string2);
         file.mkdirs();
         File file2 = new File(string2 + "/" + string + b2.ending);
         try (FileOutputStream fileOutputStream = new FileOutputStream(file2)) {
            fileOutputStream.write(byArray);
         }
         catch (IOException iOException) {
            iOException.printStackTrace();
         }
         int n = 0;
         int n2 = b.values().length;
         for (b b3 : b.values()) {
            if (new File(string2 + "/" + string + b3.ending).exists()) {
               ++n;
            }
         }
         if (n == n2) {
            this.sendChatMessage(String.format("%sSuccessfully downloaded the custom model '%s%s%s'!", TextFormatting.GREEN, TextFormatting.YELLOW, string, TextFormatting.GREEN));
         }
         else {
            this.sendChatMessage(String.format("%sdownloading custom model '%s%s%s' (%s/%s)...", TextFormatting.GRAY, TextFormatting.YELLOW, string, TextFormatting.GRAY, n, n2));
         }
         if (++receivedCount < downloadServerModelPacket.totalCount) {
            return null;
         }
         receivedCount = 0;
         this.reloadCustomModels();
         return null;
      }

   }

   public static enum b {
      CFG(".cfg"),
      PNG(".png"),
      GEO(".geo.json");

      public String ending;

      private b(String string) {
         this.ending = string;
      }
   }
}
