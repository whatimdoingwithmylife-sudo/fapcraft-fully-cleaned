package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerBiaEntity;
import com.trolmastercard.sexmod.entity.PlayerEllieEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.item.ItemAlliesLamp;
import com.trolmastercard.sexmod.network.InformOfOwnershipPacket;
import com.trolmastercard.sexmod.network.ResetGirlPacket;
import com.trolmastercard.sexmod.network.SendBlocksPacket;
import com.trolmastercard.sexmod.network.SetPlayerMovementPacket;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
public class PlayerLoginHandler {
   static final UUID SPECIAL_BIA_PLAYER_UUID = UUID.fromString("b91e6484-8911-4def-ab04-9fa3452fca5f");
   static final UUID SPECIAL_ELLIE_PLAYER_UUID = UUID.fromString("adf20149-2adc-4a9d-9af5-8e9aeda019d6");

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      EntityPlayerMP player = event.player.world.getMinecraftServer().getPlayerList().getPlayerByUUID(event.player.getPersistentID());
      player.setInvisible(false);
      player.setNoGravity(false);
      player.noClip = false;
      if (!player.capabilities.isCreativeMode && player.capabilities.isFlying) {
         player.capabilities.isFlying = false;
      }
      ModNetwork.network.sendTo(new SetPlayerMovementPacket(true), player);
      ModNetwork.network.sendTo(new InformOfOwnershipPacket(GalathOwnershipData.hasGalath(player.getPersistentID())), player);
      for (ItemStack itemStack : player.inventory.mainInventory) {
         if (itemStack.getItem() == ItemAlliesLamp.INSTANCE && itemStack.hasTagCompound()) {
            itemStack.getTagCompound().setUniqueId("user", UUID.randomUUID());
         }
      }
      UUID tribeId = TribeManager.getTribeIdForPlayer(player.getPersistentID());
      if (tribeId != null) {
         HashSet<BlockPos> reservedBlocks = TribeManager.getReservedBlocks(tribeId);
         ModNetwork.network.sendTo(new SendBlocksPacket(reservedBlocks, true), player);
      }
      PlayerGirlEntity.registerOwnedGirls();
      PlayerGirlEntity girl = PlayerGirlEntity.getGirlByOwnerUuid(event.player.getPersistentID());
      World world = FMLCommonHandler.instance().getMinecraftServerInstance().getEntityWorld();
      this.removeStalePlayerGirls(world, player, girl);
      if (girl != null) {
         girl.setShouldBeAtTargetPos(false);
         girl.setCurrentAction(SexAction.NULL);
         ResetGirlPacket.Handler.resetGirl(girl);
      }
      UUID playerUuid = event.player.getPersistentID();
      if (playerUuid.equals(SPECIAL_BIA_PLAYER_UUID)) {
         this.spawnBiaCompanion(world, player, playerUuid);
      }
      if (playerUuid.equals(SPECIAL_ELLIE_PLAYER_UUID)) {
         this.spawnEllieCompanion(world, player, playerUuid);
      }
      GalathEntity.resumeControlledFlight(player);
   }

   void spawnBiaCompanion(World world, EntityPlayer player, UUID uuid) {
      PlayerBiaEntity playerBiaEntity = new PlayerBiaEntity(world, uuid);
      playerBiaEntity.setNoGravity(true);
      playerBiaEntity.noClip = true;
      playerBiaEntity.motionX = 0.0;
      playerBiaEntity.motionY = 0.0;
      playerBiaEntity.motionZ = 0.0;
      playerBiaEntity.setPosition(player.posX, player.posY + 69.0, player.posZ);
      world.spawnEntity(playerBiaEntity);
      playerBiaEntity.onSpawned();
   }

   void spawnEllieCompanion(World world, EntityPlayer player, UUID uuid) {
      PlayerEllieEntity playerEllieEntity = new PlayerEllieEntity(world, uuid);
      playerEllieEntity.setNoGravity(true);
      playerEllieEntity.noClip = true;
      playerEllieEntity.motionX = 0.0;
      playerEllieEntity.motionY = 0.0;
      playerEllieEntity.motionZ = 0.0;
      playerEllieEntity.setPosition(player.posX, player.posY + 69.0, player.posZ);
      world.spawnEntity(playerEllieEntity);
      playerEllieEntity.onSpawned();
   }

   void removeStalePlayerGirls(World world, EntityPlayer entityPlayer, PlayerGirlEntity playerGirlEntity2) {
       Predicate<PlayerGirlEntity> predicate = playerGirlEntity -> true;
       List<PlayerGirlEntity> list = world.getEntities(PlayerGirlEntity.class, predicate::test);
       for (PlayerGirlEntity playerGirlEntity3 : list) {
            if (!playerGirlEntity3.getOwnerUuid().equals(entityPlayer.getPersistentID())) {
                continue;
            }

             if (playerGirlEntity2 != null && playerGirlEntity3.getEntityId() == playerGirlEntity2.getEntityId()) {
                 continue;
             }

           world.removeEntity(playerGirlEntity3);
       }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      EntityPlayer player = event.player;
      for (GirlEntity girlEntity : GirlEntity.getAllGirls()) {
         if (girlEntity instanceof PlayerGirlEntity) {
            ((PlayerGirlEntity)girlEntity).onPlayerLoggedOut(player);
         }
         if (girlEntity.getPartnerUuid() == null) {
            continue;
         }
         if (girlEntity.getPartnerUuid().equals(player.getPersistentID()) || girlEntity.getPartnerUuid().equals(player.getUniqueID())) {
            ResetGirlPacket.Handler.resetGirl(girlEntity);
            girlEntity.setShouldBeAtTargetPos(false);
            girlEntity.setCurrentAction(SexAction.NULL);
         }
         if (!(girlEntity instanceof PlayerGirlEntity)) {
            continue;
         }
         if (!((PlayerGirlEntity)girlEntity).getOwnerUuid().equals(player.getPersistentID())) {
            continue;
         }
         if (girlEntity.getPartnerUuid() == null) {
            continue;
         }
         // BUG (suspected): partner may be offline — getPlayerEntityByUUID returns null and sendTo/resetPlayer would NPE.
         EntityPlayerMP partner = (EntityPlayerMP)event.player.world.getPlayerEntityByUUID(girlEntity.getPartnerUuid());
         ModNetwork.network.sendTo(new SetPlayerMovementPacket(true), partner);
         ResetGirlPacket.Handler.resetPlayer(partner);
         player.setInvisible(false);
         girlEntity.setPartnerUuid(null);
      }
   }

}
