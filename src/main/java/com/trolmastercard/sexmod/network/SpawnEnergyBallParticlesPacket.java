package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import com.trolmastercard.sexmod.entity.EnergyBallEntity;

public class SpawnEnergyBallParticlesPacket implements IMessage {
   Vec3d pos;
   boolean ringParticles;
   boolean isValid = false;

   public SpawnEnergyBallParticlesPacket() {
   }

   public SpawnEnergyBallParticlesPacket(Vec3d vec3d, boolean flag) {
      this.pos = vec3d;
      this.ringParticles = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.pos = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
      this.ringParticles = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeDouble(this.pos.x);
      byteBuf.writeDouble(this.pos.y);
      byteBuf.writeDouble(this.pos.z);
      byteBuf.writeBoolean(this.ringParticles);
   }

   public static class Handler implements IMessageHandler<SpawnEnergyBallParticlesPacket, IMessage> {
      public IMessage onMessage(SpawnEnergyBallParticlesPacket spawnEnergyBallParticlesPacket, MessageContext messageContext) {
         if (!spawnEnergyBallParticlesPacket.isValid || messageContext.side != Side.CLIENT) {
            System.out.println("received an invalid message @SpawnEnergyBallParticles :(");
            return null;
         }
         if (spawnEnergyBallParticlesPacket.ringParticles) {
            EnergyBallEntity.spawnSmokeRing(spawnEnergyBallParticlesPacket.pos);
         } else {
            EnergyBallEntity.spawnShatterParticles(spawnEnergyBallParticlesPacket.pos);
         }
         return null;
      }

   }
}
