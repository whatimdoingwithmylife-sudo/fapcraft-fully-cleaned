package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.GirlEnderPearl;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import java.util.ArrayList;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class SendCompanionHomePacket implements IMessage {
   boolean isValid;
   UUID girlUuid;

   public SendCompanionHomePacket() {
   }

   public SendCompanionHomePacket(UUID uuid) {
      this.girlUuid = uuid;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
   }

   public static class Handler implements IMessageHandler<SendCompanionHomePacket, IMessage> {
      public IMessage onMessage(SendCompanionHomePacket sendCompanionHomePacket, MessageContext messageContext) {
         if (!sendCompanionHomePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @SendCompanionHome :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(sendCompanionHomePacket.girlUuid);
               for (GirlEntity girlEntity : arrayList) {
                    if (girlEntity.world.isRemote) {
                        continue;
                    }

                    if (girlEntity.getCurrentAction() != SexAction.THROW_PEARL) {
                        girlEntity.setCurrentAction(SexAction.THROW_PEARL);
                        girlEntity.setSyncedYaw((float)Math.atan2(girlEntity.posZ - girlEntity.homePos.z, girlEntity.posX - girlEntity.homePos.x) * 57.29578f + 90.0f);
                        girlEntity.setTargetPosition(girlEntity.getPositionVector());
                        girlEntity.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, true);
                        girlEntity.thrownPearl = null;
                        continue;
                    }

                   if (girlEntity.thrownPearl == null) {
                       float f = (float)girlEntity.getPositionVector().distanceTo(girlEntity.homePos);
                       girlEntity.thrownPearl = new GirlEnderPearl(girlEntity.world, girlEntity);
                       girlEntity.thrownPearl.shoot(girlEntity.homePos.x - girlEntity.posX, girlEntity.homePos.y - girlEntity.posY, girlEntity.homePos.z - girlEntity.posZ, Math.min(4.0f, f * 0.1f), 0.0f);
                       girlEntity.world.spawnEntity(girlEntity.thrownPearl);
                       continue;
                   }
                   WorldServer worldServer = (WorldServer)girlEntity.world;
                    for (int i = 0; i < 32; ++i) {
                        worldServer.spawnParticle(EnumParticleTypes.PORTAL, false, girlEntity.posX, girlEntity.posY + ModConstants.RANDOM.nextDouble() * 2.0, girlEntity.posZ, 32, 0.2, 0.2, 0.2, ModConstants.RANDOM.nextGaussian(), new int[0]);
                    }

                   girlEntity.setPosition(girlEntity.homePos.x, girlEntity.homePos.y, girlEntity.homePos.z);
                   girlEntity.thrownPearl = null;
                   girlEntity.setCurrentAction(SexAction.NULL);
                   girlEntity.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, false);
                   girlEntity.resetMasterState();
               }
           });
           return null;
       }

   }
}
