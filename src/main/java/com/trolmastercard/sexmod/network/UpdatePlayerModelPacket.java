package com.trolmastercard.sexmod.network;

import com.google.common.base.Optional;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Constructor;
import java.util.ConcurrentModificationException;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;

public class UpdatePlayerModelPacket implements IMessage {
   boolean isValid = false;
   CharacterType characterType;

   public UpdatePlayerModelPacket() {
   }

   public UpdatePlayerModelPacket(CharacterType characterType2) {
      this.characterType = characterType2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      String string = ByteBufUtils.readUTF8String(byteBuf);
      this.characterType = "player".equals(string) ? null : CharacterType.valueOf(string);
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      if (this.characterType == null) {
         ByteBufUtils.writeUTF8String(byteBuf, "player");
         return;
      }

      ByteBufUtils.writeUTF8String(byteBuf, this.characterType.toString());
   }

   public static class Handler implements IMessageHandler<UpdatePlayerModelPacket, IMessage> {
      public IMessage onMessage(UpdatePlayerModelPacket param1, MessageContext param2) {
         if (!param1.isValid || param2.side != Side.SERVER) {
            System.out.println("received an invalid message @UpdatePlayerModel :(");
            return null;
         }

         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            EntityPlayerMP player = param2.getServerHandler().player;
            World world = player.world;
            UUID ownerUuid = param2.getServerHandler().player.getPersistentID();
            PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(ownerUuid);
            if (playerGirlEntity != null) {
               try {
                  for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
                     if (!girlEntity.world.isRemote && girlEntity.getGirlUuid().equals(playerGirlEntity.getGirlUuid())) {
                        world.removeEntity(girlEntity);
                     }
                  }
               } catch (ConcurrentModificationException concurrentModificationException) {
                  // BUG (suspected): CME swallowed by ZKM; removing entities while iterating GirlEntity.getAllGirls() can skip removals.
               }

               playerGirlEntity.onRemoved();
               PlayerGirlEntity.girlsByOwnerUuid.remove(ownerUuid);
               GirlEntity.getAllGirls().remove(playerGirlEntity);
               playerGirlEntity.setOwnerUuid(Optional.absent());
            }

            CharacterType characterType = param1.characterType;
            if (characterType == null) {
               return;
            }

            PlayerGirlEntity newPlayerGirl;
            try {
               Constructor<? extends PlayerGirlEntity> constructor = characterType.playerClass.getConstructor(World.class, UUID.class);
               newPlayerGirl = constructor.newInstance(world, param2.getServerHandler().player.getPersistentID());
            } catch (Exception exception) {
               exception.printStackTrace();
               return;
            }

            newPlayerGirl.setNoGravity(true);
            newPlayerGirl.noClip = true;
            newPlayerGirl.motionX = 0.0;
            newPlayerGirl.motionY = 0.0;
            newPlayerGirl.motionZ = 0.0;
            newPlayerGirl.setPosition(player.posX, player.posY + 69.0, player.posZ);
            world.spawnEntity(newPlayerGirl);
            newPlayerGirl.onSpawned();
         });
         return null;
      }

   }
}
