package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.init.ModNetwork;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import java.util.ArrayList;
import net.minecraftforge.fml.relauncher.Side;

public class ResetGirlPacket implements IMessage {
   boolean isValid;
   UUID girlUuid;
   boolean skipGirlReset;

   public ResetGirlPacket() {
      this.isValid = false;
   }

   public ResetGirlPacket(UUID uuid) {
      this.girlUuid = uuid;
      this.skipGirlReset = false;
      this.isValid = true;
   }

   public ResetGirlPacket(UUID uuid, boolean flag) {
      this.girlUuid = uuid;
      this.skipGirlReset = flag;
      this.isValid = true;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.girlUuid = UUID.fromString(ByteBufUtils.readUTF8String(byteBuf));
      this.skipGirlReset = byteBuf.readBoolean();
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      ByteBufUtils.writeUTF8String(byteBuf, this.girlUuid.toString());
      byteBuf.writeBoolean(this.skipGirlReset);
      this.isValid = true;
   }

   public static class Handler implements IMessageHandler<ResetGirlPacket, IMessage> {
      public static void resetGirl(GirlEntity girl) {
         girl.resetAiTasks();
         if (girl instanceof PlayerGirlEntity && girl.world.getPlayerEntityByUUID(((PlayerGirlEntity)girl).getOwnerUuid()) != null) {
            ModNetwork.network
               .sendTo(
                  new SetPlayerMovementPacket(true),
                  (EntityPlayerMP)FMLCommonHandler.instance()
                     .getMinecraftServerInstance()
                     .getWorld(girl.dimension)
                     .getPlayerEntityByUUID(((PlayerGirlEntity)girl).getOwnerUuid())
               );
            girl.getDataManager().set(GirlEntity.CURRENT_MODEL, 1);
            EntityPlayer player = girl.world.getPlayerEntityByUUID(((PlayerGirlEntity)girl).getOwnerUuid());
            player.capabilities.isFlying = false;
            player.setNoGravity(false);
            player.noClip = false;
            girl.setShouldBeAtTargetPos(false);
            girl.setCurrentAction(SexAction.NULL);
            if (girl.getPartnerUuid() != null) {
               EntityPlayer player2 = girl.world.getPlayerEntityByUUID(girl.getPartnerUuid());

               if (player2 != null) {
                  player2.capabilities.isFlying = false;
                  player2.setNoGravity(false);
                  player2.noClip = false;
               }

            }
         }

         girl.setShouldBeAtTargetPos(false);
         girl.setPartnerUuid(null);
         girl.savedPlayerPosition = null;
         girl.setNoGravity(false);
         girl.noClip = false;
         World world2 = girl.world;
         Vec3d vec3d = girl.getPositionVector();

         while (world2.getBlockState(new BlockPos(vec3d.x, vec3d.y, vec3d.z)).getBlock() != Blocks.AIR) {
            vec3d = vec3d.add(0.0, 1.0, 0.0);
         }

         girl.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      }

      public static void resetPlayer(EntityPlayerMP playerMp) {
         if (playerMp == null) {
            return;
         }

         World world2 = playerMp.world;
         Vec3d vec3d = playerMp.getPositionVector();

         while (world2.getBlockState(new BlockPos(vec3d.x, vec3d.y, vec3d.z)).getBlock() != Blocks.AIR) {
            vec3d = vec3d.add(0.0, 1.0, 0.0);
         }

         playerMp.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
         playerMp.setInvisible(false);
         playerMp.noClip = false;
         playerMp.setNoGravity(false);
         playerMp.capabilities.isFlying = false;
         ModNetwork.network.sendTo(new SetPlayerMovementPacket(true), playerMp);
      }

       public IMessage onMessage(ResetGirlPacket resetGirlPacket, MessageContext messageContext) {
           if (!resetGirlPacket.isValid || messageContext.side != Side.SERVER) {
                System.out.println("recieved an unvalid message @ResetGirl :(");
                return null;

           }
           FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               ArrayList<GirlEntity> arrayList = GirlEntity.getGirlsByUuid(resetGirlPacket.girlUuid);
               for (GirlEntity girlEntity : arrayList) {
                    if (girlEntity.world.isRemote) {
                        continue;
                    }

                    if (girlEntity.getPartnerUuid() != null) {
                        Handler.resetPlayer(FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayerByUUID(girlEntity.getPartnerUuid()));
                    }

                    if (resetGirlPacket.skipGirlReset) {
                        continue;
                    }

                   Handler.resetGirl(girlEntity);
               }
           });
           return null;
       }

   }
}
