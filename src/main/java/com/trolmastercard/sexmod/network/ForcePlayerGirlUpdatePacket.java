package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.SexAction;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import net.minecraftforge.fml.relauncher.Side;

public class ForcePlayerGirlUpdatePacket implements IMessage {
   boolean isValid = false;
   UUID ownerUuid;
   int outfitIndex;
   SexAction action;

   public ForcePlayerGirlUpdatePacket() {
   }

   public ForcePlayerGirlUpdatePacket(UUID uuid, int i, SexAction sexAction) {
      this.ownerUuid = uuid;
      this.outfitIndex = i;
      this.action = sexAction;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.ownerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.outfitIndex = byteBuf.readInt();
      this.action = SexAction.valueOf(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.ownerUuid.toString());
      byteBuf.writeInt(this.outfitIndex);
      ByteBufUtils.writeUTF8String(byteBuf, this.action.toString());
   }

   public static class Handler implements IMessageHandler<ForcePlayerGirlUpdatePacket, IMessage> {
      public IMessage onMessage(ForcePlayerGirlUpdatePacket forcePlayerGirlUpdatePacket, MessageContext messageContext) {
         if (!forcePlayerGirlUpdatePacket.isValid || messageContext.side != Side.CLIENT) {
            System.out.println("received an invalid message @ForcePlayerGirlUpdate :(");
            return null;
         }
         // BUG (suspected): client-side handler mutates entity DataManager directly on the netty thread instead of scheduling via Minecraft.addScheduledTask.
         PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(forcePlayerGirlUpdatePacket.ownerUuid);
         if (playerGirlEntity == null) {
            return null;
         }

         playerGirlEntity.getDataManager().set(GirlEntity.CURRENT_ACTION, forcePlayerGirlUpdatePacket.action.toString());
         playerGirlEntity.getDataManager().set(GirlEntity.CURRENT_MODEL, forcePlayerGirlUpdatePacket.outfitIndex);
         return null;
      }

   }
}
