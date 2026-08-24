package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import java.util.ArrayList;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class CatEatingDonePacket implements IMessage {
   boolean isValid = false;
   UUID girlUuid;

   public CatEatingDonePacket() {
   }

   public CatEatingDonePacket(UUID uuid) {
      this.girlUuid = uuid;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<CatEatingDonePacket, IMessage> {
      public IMessage onMessage(CatEatingDonePacket catEatingDonePacket, MessageContext messageContext) {
         if (!catEatingDonePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @CatEatingDone :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(catEatingDonePacket.girlUuid);
               for (GirlEntity girlEntity : arrayList) {
                    if (girlEntity.world.isRemote) {
                        continue;
                    }

                    if (!(girlEntity instanceof LunaEntity)) {
                        continue;
                    }

                   LunaEntity lunaEntity = (LunaEntity)girlEntity;
                   lunaEntity.onEatingDone();
               }
           });
           return null;
       }

   }
}
