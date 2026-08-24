package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class UploadModelStringPacket implements IMessage {
   boolean isValid = false;
   String modelString;
   List<Integer> customizationValues = new ArrayList<>();
   UUID girlUuid;

   public UploadModelStringPacket() {
   }

   public UploadModelStringPacket(String string, UUID uuid) {
      this.modelString = string;
      this.girlUuid = uuid;
   }

   public UploadModelStringPacket(String string, UUID uuid, List<Integer> list) {
      this.modelString = string;
      this.girlUuid = uuid;
      this.customizationValues = list;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.modelString = ByteBufUtils.readUTF8String(byteBuf);
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      int i = byteBuf.readInt();
      int i2 = 0;

      while (i2 < i) {
         this.customizationValues.add(byteBuf.readInt());
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.modelString);
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      byteBuf.writeInt(this.customizationValues.size());

      for (int var3 : this.customizationValues) {
         byteBuf.writeInt(var3);
      }
   }

   public static class Handler implements IMessageHandler<UploadModelStringPacket, IMessage> {
      public IMessage onMessage(UploadModelStringPacket uploadModelStringPacket, MessageContext messageContext) {
         if (!uploadModelStringPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @UploadModelString :(");
            return null;
         }
         // BUGFIX (security): sender-trust — model uploads are now restricted to the
         // girl's master/partner (or anyone if the girl is unclaimed), and a null girl
         // is rejected instead of NPE-ing.
         UUID verifiedSenderUuid = messageContext.getServerHandler().player.getUniqueID();
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            GirlEntity girlEntity = GirlEntity.getGirlByUuidServer(uploadModelStringPacket.girlUuid);
            if (girlEntity == null) {
               // BUGFIX: null-check — getGirlByUuidServer may return null and validateCustomizationValues would NPE.
               return;
            }
            UUID girlMasterUuid = girlEntity.getMasterUuid();
            UUID girlPartnerUuid = girlEntity.getPartnerUuid();
            boolean senderOwnsGirl = girlMasterUuid == null
                    || girlMasterUuid.equals(verifiedSenderUuid)
                    || (girlPartnerUuid != null && girlPartnerUuid.equals(verifiedSenderUuid));
            if (!senderOwnsGirl) {
               return;
            }
            boolean hasCustomizationValues = uploadModelStringPacket.customizationValues.size() > 0;
            boolean customizationValuesValid = false;
            if (hasCustomizationValues) {
               customizationValuesValid = this.validateCustomizationValues(girlEntity, uploadModelStringPacket.customizationValues);
               if (customizationValuesValid) {
                  girlEntity.applyAppearanceIndices(uploadModelStringPacket.customizationValues);
               }
            }
            if (!(girlEntity instanceof PlayerGirlEntity)) {
               girlEntity.setCustomModel(uploadModelStringPacket.modelString);
               return;
            }

            EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
            NBTTagCompound nBTTagCompound = entityPlayerMP.getEntityData();
            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(entityPlayerMP);
            if (playerGirlEntity == null) {
               return;
            }

            CharacterType characterType = CharacterType.ofEntity(playerGirlEntity);
            nBTTagCompound.setString("sexmod:CustomModel" + characterType.toString(), uploadModelStringPacket.modelString);
            if (hasCustomizationValues && customizationValuesValid) {
               nBTTagCompound.setString("sexmod:GirlSpecific" + characterType.toString(), GirlEntity.encodeAppearanceIndices(uploadModelStringPacket.customizationValues));
            }
         });
         return null;
      }

      boolean validateCustomizationValues(GirlEntity girl, List<Integer> list) {
         ArrayList list2 = girl.getAppearanceOptionCounts();

         try {
            for (int i = 0; i < list2.size(); i++) {
               if ((Integer)list2.get(i) <= (Integer)list.get(i)) {
                  return false;
               }
            }
            return true;
         } catch (IndexOutOfBoundsException indexOutOfBoundsException2) {
            // BUG (suspected): IndexOutOfBounds swallowed by ZKM; list shorter than the girl's option counts is treated as invalid.
            return false;
         }
      }

   }
}
