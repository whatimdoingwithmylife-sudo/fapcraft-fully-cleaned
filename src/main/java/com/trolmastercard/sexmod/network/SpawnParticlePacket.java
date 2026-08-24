package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.ArrayList;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.fml.relauncher.Side;

public class SpawnParticlePacket implements IMessage {
   boolean isValid = false;
   UUID girlUuid;
   String particleName;
   int count;

   public SpawnParticlePacket() {
   }

   public SpawnParticlePacket(UUID uuid, String string) {
      this.girlUuid = uuid;
      this.particleName = string;
      this.count = 1;
   }

   public SpawnParticlePacket(UUID uuid, String string, int i) {
      this.girlUuid = uuid;
      this.particleName = string;
      this.count = i;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.particleName = ByteBufUtils.readUTF8String(byteBuf);
      this.count = byteBuf.readInt();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.particleName);
      byteBuf.writeInt(this.count);
   }

   public static class Handler implements IMessageHandler<SpawnParticlePacket, IMessage> {
      public IMessage onMessage(SpawnParticlePacket spawnParticlePacket, MessageContext messageContext) {
         if (!spawnParticlePacket.isValid || messageContext.side != Side.CLIENT) {
            System.out.println("received an invalid message @SpawnParticle :(");
            return null;
         }
         ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(spawnParticlePacket.girlUuid);
         for (GirlEntity girlEntity : arrayList) {
            if (girlEntity.world.isRemote) {
               for (int i = 0; i < spawnParticlePacket.count; ++i) {
                  GirlEntity.spawnParticles(EnumParticleTypes.getByName(spawnParticlePacket.particleName), girlEntity);
               }
               break;
            }
         }
         return null;
      }

   }
}
