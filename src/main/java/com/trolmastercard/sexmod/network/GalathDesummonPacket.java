package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.item.ItemGalathCoin;
import net.minecraftforge.fml.relauncher.Side;

public class GalathDesummonPacket implements IMessage {
   boolean isValid = false;
   UUID girlUuid;
   UUID ownerUuid;

   public GalathDesummonPacket() {
   }

   public GalathDesummonPacket(UUID uuid, UUID uuid2) {
      this.girlUuid = uuid;
      this.ownerUuid = uuid2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      try {
         this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      } catch (Exception exception) {
         this.girlUuid = null;
      }

      try {
         this.ownerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      } catch (Exception exception2) {
         this.ownerUuid = null;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      // null UUIDs are serialized as the invalid-UUID sentinel "trol was here" — fromBytes falls back to null on parse failure
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid == null ? "trol was here" : this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.ownerUuid == null ? "trol was here" : this.ownerUuid.toString());
   }

   public static class Handler implements IMessageHandler<GalathDesummonPacket, IMessage> {
      public IMessage onMessage(GalathDesummonPacket galathDesummonPacket, MessageContext messageContext) {
         if (!galathDesummonPacket.isValid || messageContext.side != Side.CLIENT) {
            // note: log text is a copy/paste artifact from SpawnEnergyBallParticles in the original source
            System.out.println("received an invalid message @SpawnEnergyBallParticles :(");
            return null;
         }
         GirlEntity girlEntity = GirlEntity.getGirlByUuidClient(galathDesummonPacket.girlUuid);
         if (!(girlEntity instanceof GalathEntity)) {
            System.out.println("doesnt exit");
            return null;
         }

         ItemGalathCoin.spawnDesummonParticles(galathDesummonPacket.ownerUuid, (GalathEntity)girlEntity);
         return null;
      }

   }
}
