package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class UpdateEquipmentPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   NBTTagCompound equipmentNbt;

   public UpdateEquipmentPacket() {
   }

   public UpdateEquipmentPacket(UUID uuid, NBTTagCompound nbt) {
      this.girlUuid = uuid;
      this.equipmentNbt = nbt;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.equipmentNbt = ByteBufUtils.readTag(byteBuf);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      ByteBufUtils.writeTag(byteBuf, this.equipmentNbt);
   }

   public static class Handler implements IMessageHandler<UpdateEquipmentPacket, IMessage> {
      public IMessage onMessage(UpdateEquipmentPacket updateEquipmentPacket, MessageContext ctx) {
         if (!updateEquipmentPacket.isValid) {
            System.out.println("received an invalid message @UpdateEquipment :(");
            return null;
         }

         UUID verifiedSenderUuid = ctx.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            // BUGFIX (security): sender-trust — only the girl's master/partner (or anyone,
            // if the girl is unclaimed) may overwrite her equipment now.
            for (GirlEntity var3x : GirlEntity.getGirlsByUuid(updateEquipmentPacket.girlUuid)) {
               if (var3x instanceof NpcGirlEntity) {
                  UUID masterUuid = var3x.getMasterUuid();
                  UUID partnerUuid = var3x.getPartnerUuid();
                  boolean senderOwnsGirl = masterUuid == null
                          || masterUuid.equals(verifiedSenderUuid)
                          || (partnerUuid != null && partnerUuid.equals(verifiedSenderUuid));
                  if (!senderOwnsGirl) {
                     continue;
                  }
                  ((NpcGirlEntity)var3x).equipmentInventory.deserializeNBT(updateEquipmentPacket.equipmentNbt);
               }

            }
         });
         return null;
      }

   }
}
