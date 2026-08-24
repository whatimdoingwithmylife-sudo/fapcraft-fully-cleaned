package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.BeeEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class BeeOpenChestPacket implements IMessage {
   boolean isValid = false;
   UUID girlUuid;
   UUID playerUuid;

   public BeeOpenChestPacket() {
   }

   public BeeOpenChestPacket(UUID uuid, UUID uuid2) {
      this.girlUuid = uuid;
      this.playerUuid = uuid2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.playerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.playerUuid.toString());
   }

   public static class Handler implements IMessageHandler<BeeOpenChestPacket, IMessage> {
      public IMessage onMessage(BeeOpenChestPacket beeOpenChestPacket, MessageContext ctx) {
         if (!beeOpenChestPacket.isValid) {
            System.out.println("received an invalid message @BeeOpenChest :(");
            return null;
         }

         // BUGFIX (security): sender-trust — the chest GUI now opens on the VERIFIED
         // sender only, not whichever player the packet names.
         EntityPlayerMP verifiedSender = ctx.getServerHandler().player;
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            for (GirlEntity var3x : GirlEntity.getGirlsByUuid(beeOpenChestPacket.girlUuid)) {
               if (var3x.world.isRemote) {
                  continue;
               }

               if (!(var3x instanceof BeeEntity)) {
                  continue;
               }

               BeeEntity beeEntity = (BeeEntity)var3x;

               if (!beeEntity.getDataManager().get(BeeEntity.TAMED)) {
                  continue;
               }

               verifiedSender.openGui(Main.instance, 1, var3x.world, var3x.getPosition().getX(), var3x.getPosition().getY(), var3x.getPosition().getZ());
               return;
            }
         });
         return null;
      }

   }
}
