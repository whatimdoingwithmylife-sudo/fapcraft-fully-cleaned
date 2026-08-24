package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.item.ItemLunaRod;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class CatActivateFishingPacket implements IMessage {
   boolean isValid = false;
   UUID girlUuid;

   public CatActivateFishingPacket() {
   }

   public CatActivateFishingPacket(UUID uuid) {
      this.girlUuid = uuid;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<CatActivateFishingPacket, IMessage> {
      public IMessage onMessage(CatActivateFishingPacket catActivateFishingPacket, MessageContext messageContext) {
         if (!catActivateFishingPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @CatActivateFishing :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(catActivateFishingPacket.girlUuid);
            for (GirlEntity girlEntity : arrayList) {
               if (girlEntity.world.isRemote) {
                  continue;
               }

               if (!(girlEntity instanceof LunaEntity)) {
                  continue;
               }

               LunaEntity lunaEntity = (LunaEntity)girlEntity;
               // BUG (suspected): lunaRodStack may be null/empty — getItem() on it would NPE.
               ItemStack itemStack = lunaEntity.lunaRodStack;
               ItemLunaRod itemLunaRod = (ItemLunaRod)itemStack.getItem();
               itemLunaRod.castOrRetrieveHook(messageContext.getServerHandler().player.world, lunaEntity, EnumHand.MAIN_HAND);
            }
         });
         return null;
      }

   }
}
