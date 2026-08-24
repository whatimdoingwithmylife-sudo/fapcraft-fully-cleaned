package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.entity.AllieEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class SummonAlliePacket implements IMessage {
   boolean isValid = false;

   public void fromBytes(ByteBuf byteBuf) {
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
   }

   public static class Handler implements IMessageHandler<SummonAlliePacket, IMessage> {
      public IMessage onMessage(SummonAlliePacket summonAlliePacket, MessageContext messageContext) {
         if (!summonAlliePacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @SummonAllie :(");
            return null;
         }
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            EntityPlayerMP entityPlayerMP = messageContext.getServerHandler().player;
            Vec3d vec3d = entityPlayerMP.getPositionVector().add(-Math.sin((double)entityPlayerMP.rotationYawHead * (Math.PI / 180)) * 2.0, 0.0, Math.cos((double)entityPlayerMP.rotationYawHead * (Math.PI / 180)) * 2.0);
            AllieEntity allieEntity2 = new AllieEntity(entityPlayerMP.world, entityPlayerMP.getHeldItemMainhand());
            allieEntity2.setPartnerUuid(entityPlayerMP.getPersistentID());
            allieEntity2.setPositionAndRotation(vec3d.x, vec3d.y, vec3d.z, entityPlayerMP.rotationYawHead + 180.0f, entityPlayerMP.rotationPitch);
            allieEntity2.setTargetPosition(allieEntity2.getPositionVector());
            allieEntity2.setSyncedYaw(entityPlayerMP.rotationYawHead + 180.0f);
            allieEntity2.setNoGravity(true);
            allieEntity2.noClip = true;
            entityPlayerMP.world.spawnEntity(allieEntity2);
            BlockPos blockPos = allieEntity2.getPosition().add(0, -1, 0);
            if (allieEntity2.world.getBlockState(blockPos).getBlock().equals(Blocks.SAND)) {
               allieEntity2.setCurrentAction(SexAction.SUMMON_SAND);
            } else {
               allieEntity2.setCurrentAction(allieEntity2.isFirstWish() ? SexAction.SUMMON : SexAction.SUMMON_NORMAL);
            }
         });
         return null;
      }

   }
}
