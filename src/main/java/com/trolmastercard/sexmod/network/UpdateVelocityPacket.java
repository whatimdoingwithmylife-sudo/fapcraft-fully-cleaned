package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class UpdateVelocityPacket implements IMessage {
   boolean isValid = false;
   Vec3d velocity;
   UUID girlUuid;

   public UpdateVelocityPacket(Vec3d vec3d, UUID uuid) {
      this.velocity = vec3d;
      this.girlUuid = uuid;
   }

   public UpdateVelocityPacket() {
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.velocity = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeDouble(this.velocity.x);
      byteBuf.writeDouble(this.velocity.y);
      byteBuf.writeDouble(this.velocity.z);
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<UpdateVelocityPacket, IMessage> {
      public IMessage onMessage(UpdateVelocityPacket updateVelocityPacket, MessageContext messageContext) {
         if (!updateVelocityPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @UpdateVelocity :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(updateVelocityPacket.girlUuid);
                if (!(girlEntity instanceof GalathEntity)) {
                    return;
                }

               GalathEntity galathEntity = (GalathEntity)girlEntity;
                if (messageContext.getServerHandler().player.equals(galathEntity.getRidingPlayer())) {
                    galathEntity.applyRiderVelocity(updateVelocityPacket.velocity);
                }

           });
           return null;
       }

   }
}
