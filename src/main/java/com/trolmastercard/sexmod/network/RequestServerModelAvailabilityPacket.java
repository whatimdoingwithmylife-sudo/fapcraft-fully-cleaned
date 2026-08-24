package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import java.util.Map;
import com.trolmastercard.sexmod.init.ModNetwork;
import java.util.ArrayList;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class RequestServerModelAvailabilityPacket implements IMessage {
   boolean isValid = false;
   HashMap<String, Float> modelVersions = new HashMap<>();

   public RequestServerModelAvailabilityPacket() {
   }

   public RequestServerModelAvailabilityPacket(HashMap<String, Float> map) {
      this.modelVersions = map;
   }

   public void fromBytes(ByteBuf byteBuf) {
      if (!(Main.proxy instanceof ClientProxy)) {
         this.isValid = true;
         return;
      }

      if (!CustomModelManager.isCurrentServerWhitelisted()) {
         return;
      }

      int i;
      try {
         i = byteBuf.readInt();
      } catch (IndexOutOfBoundsException indexOutOfBoundsException3) {
         this.isValid = true;
         return;
      }

      int i2 = 0;

      while (i2 < i) {
         this.modelVersions.put(ByteBufUtils.readUTF8String(byteBuf), byteBuf.readFloat());
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      if (Main.proxy instanceof ClientProxy) {
         return;
      }

      byteBuf.writeInt(this.modelVersions.size());

      for (Entry<String, Float> var3 : this.modelVersions.entrySet()) {
         ByteBufUtils.writeUTF8String(byteBuf, var3.getKey());
         byteBuf.writeFloat(var3.getValue());
      }
   }

   public static class Handler implements IMessageHandler<RequestServerModelAvailabilityPacket, IMessage> {
      public IMessage onMessage(RequestServerModelAvailabilityPacket requestServerModelAvailabilityPacket, MessageContext messageContext) {
         if (!requestServerModelAvailabilityPacket.isValid) {
            System.out.println("received an invalid Message @RequestServerModelAvailability :(");
            return null;
         }

         if (!messageContext.side.isClient()) {
            // server: reply with the server's model versions
            FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> ModNetwork.network.sendTo((IMessage)new RequestServerModelAvailabilityPacket(CustomModelManager.getModelVersions()), messageContext.getServerHandler().player));
            return null;
         }

         if (!CustomModelManager.isCurrentServerWhitelisted()) {
            return null;
         }

         ArrayList<String> arrayList = new ArrayList<String>();
         for (Map.Entry<String, Float> entry : requestServerModelAvailabilityPacket.modelVersions.entrySet()) {
            String string = entry.getKey();
            if (!CustomModelManager.isModelRegistered(string)) {
               arrayList.add(string);
               continue;
            }

            float f = CustomModelManager.getModelVersion(string);
            float f2 = entry.getValue().floatValue();
            if (f2 > f) {
               arrayList.add(string);
            }
         }
         return new DownloadServerModelPacket(arrayList);
      }

   }
}
