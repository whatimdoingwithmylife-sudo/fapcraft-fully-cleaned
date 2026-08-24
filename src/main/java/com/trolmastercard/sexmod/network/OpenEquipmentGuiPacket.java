package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class OpenEquipmentGuiPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   UUID playerUuid;

   public OpenEquipmentGuiPacket() {
   }

   public OpenEquipmentGuiPacket(UUID uuid, UUID uuid2) {
      this.girlUuid = uuid;
      this.playerUuid = uuid2;
      this.isValid = true;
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

   public static class Handler implements IMessageHandler<OpenEquipmentGuiPacket, IMessage> {
      public IMessage onMessage(OpenEquipmentGuiPacket openEquipmentGuiPacket, MessageContext messageContext) {
         if (!openEquipmentGuiPacket.isValid || messageContext.side != Side.SERVER) {
            return null;
         }
         // BUGFIX (security): sender-trust — the GUI used to open on whatever player the
         // packet named; it now opens on the VERIFIED sender only.
         EntityPlayerMP verifiedSender = messageContext.getServerHandler().player;
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
               if (!girlEntity.world.isRemote && girlEntity.getGirlUuid().equals(openEquipmentGuiPacket.girlUuid)) {
                  verifiedSender.openGui(Main.instance, 0, girlEntity.world, girlEntity.getPosition().getX(), girlEntity.getPosition().getY(), girlEntity.getPosition().getZ());
               }
            }
         });
         return null;
      }

   }
}
