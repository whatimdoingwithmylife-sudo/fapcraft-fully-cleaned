package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.init.ModNetwork;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class SexPromptPacket implements IMessage {
   boolean isValid = false;
   String actionKey;
   UUID malePlayerUuid;
   UUID femalePlayerUuid;
   boolean targetIsFemale;

   public SexPromptPacket() {
   }

   public SexPromptPacket(String string, UUID uuid, UUID uuid2, boolean flag) {
      this.actionKey = string;
      this.malePlayerUuid = uuid;
      this.femalePlayerUuid = uuid2;
      this.targetIsFemale = flag;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.actionKey = ByteBufUtils.readUTF8String(byteBuf);
      this.malePlayerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.femalePlayerUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.targetIsFemale = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.actionKey);
      ByteBufUtils.writeUTF8String(byteBuf, this.malePlayerUuid.toString());
      ByteBufUtils.writeUTF8String(byteBuf, this.femalePlayerUuid.toString());
      byteBuf.writeBoolean(this.targetIsFemale);
   }

   public static class Handler implements IMessageHandler<SexPromptPacket, IMessage> {
      public IMessage onMessage(SexPromptPacket sexPromptPacket, MessageContext ctx) {
         if (!sexPromptPacket.isValid) {
            System.out.println("received an invalid message @SexPrompt :(");
            return null;
         }

         if (ctx.side == Side.CLIENT) {
            GenderSwapPromptManager.INSTANCE
               .showPrompt(new GenderSwapPromptManager.a(sexPromptPacket.actionKey, sexPromptPacket.malePlayerUuid, sexPromptPacket.femalePlayerUuid, sexPromptPacket.targetIsFemale));
            return null;
         }

         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            // BUGFIX (security): sender-trust — the verified sender must be one of the two
            // involved players; a client can no longer prompt two arbitrary players.
            UUID verifiedSenderUuid = ctx.getServerHandler().player.getUniqueID();
            if (!verifiedSenderUuid.equals(sexPromptPacket.femalePlayerUuid) && !verifiedSenderUuid.equals(sexPromptPacket.malePlayerUuid)) {
               return;
            }
            World var2x = ctx.getServerHandler().player.world;
            EntityPlayer var3x = var2x.getPlayerEntityByUUID(sexPromptPacket.femalePlayerUuid);
            EntityPlayer var4x = var2x.getPlayerEntityByUUID(sexPromptPacket.malePlayerUuid);

            if (var3x == null) {
               System.out.println("Sex prompt invalid -> female player not found");
               return;
            }

            if (var4x == null) {
               System.out.println("Sex prompt invalid -> male player not found");
               return;
            }

            EntityPlayer player2 = sexPromptPacket.targetIsFemale ? var3x : var4x;
            ModNetwork.network.sendTo(new SexPromptPacket(sexPromptPacket.actionKey, sexPromptPacket.malePlayerUuid, sexPromptPacket.femalePlayerUuid, sexPromptPacket.targetIsFemale), (EntityPlayerMP)player2);
         });
         return null;
      }

   }
}
