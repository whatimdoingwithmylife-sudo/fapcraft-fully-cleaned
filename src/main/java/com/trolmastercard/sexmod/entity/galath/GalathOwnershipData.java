package com.trolmastercard.sexmod.entity.galath;

import com.trolmastercard.sexmod.Main;
import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.InformOfOwnershipPacket;
import com.trolmastercard.sexmod.util.BiMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.ServerTickEvent;
import org.apache.logging.log4j.Level;

public class GalathOwnershipData extends WorldSavedData {
   public static boolean galathSummoned = true;
   public static final float MAX_MASTER_DISTANCE = 60.0F;
   public static final String SAVE_DATA_NAME = "sexmod:galath_owner_ship";
   public static final String OWNERSHIP_NBT_KEY = "sexmod:ownershipdata";
   public static final String MANG_OWNERSHIP_NBT_KEY = "sexmod:mangownershipdata";
   static final long DOSAGE_COOLDOWN_TICKS = 0L;
   static BiMap<UUID, UUID> masterGalathMap = new BiMap<>();
   static HashMap<UUID, Long> lastCumDosageTimes = new HashMap<>();
   static HashSet<UUID> manglelieOwners = new HashSet<>();

   public GalathOwnershipData() {
      super("sexmod:galath_owner_ship");
   }

   public GalathOwnershipData(String string) {
      super("sexmod:galath_owner_ship");
   }

   public static void clearAll() {
      manglelieOwners.clear();
      masterGalathMap.clear();
   }

   public static void registerManglelieOwner(UUID uuid) {
      UUID uuid2 = getMasterUuid(uuid);

      if (uuid2 == null) {
         return;
      }

      manglelieOwners.add(uuid2);
   }

   public static boolean hasManglelie(UUID uuid) {
      return manglelieOwners.contains(uuid);
   }

   public static boolean isMasterNearby(GalathEntity galathEntity) {
      UUID uuid = masterGalathMap.getKey(galathEntity.getGirlUuid());

      if (uuid == null) {
         return false;
      }

      World world2 = galathEntity.world;
      EntityPlayer player = world2.getPlayerEntityByUUID(uuid);

      if (player == null) {
         return true;
      }

      if (player.dimension != galathEntity.dimension) {
         return false;
      }

      return !(player.getDistance(galathEntity) > 60.0F);

   }

   public static boolean isOwnedBy(EntityPlayer player, GalathEntity galathEntity) {
      return galathEntity.getGirlUuid().equals(masterGalathMap.getValue(player.getPersistentID()));
   }

   public static void despawnGalath(GalathEntity galathEntity) {
      ManglelieEntity manglelieEntity = galathEntity.getManglelie(true);

      if (manglelieEntity != null) {
         galathEntity.world.removeEntity(manglelieEntity);
      }

      UUID uuid = masterGalathMap.getKey(galathEntity.getGirlUuid());

      if (uuid == null) {
         galathEntity.world.removeEntity(galathEntity);
         return;
      }

      World world2 = galathEntity.world;
      EntityPlayer player = world2.getPlayerEntityByUUID(uuid);

      galathEntity.world.removeEntity(galathEntity);
      masterGalathMap.remove(uuid);
      if (player != null) {
         ModNetwork.network.sendTo(new InformOfOwnershipPacket(false), (EntityPlayerMP)player);
      }

   }

   public static boolean hasGalath(UUID uuid) {
      if (masterGalathMap.getValue(uuid) != null) {
         return true;
      }

      return false;
   }

   public static UUID getMasterUuid(UUID uuid) {
      return masterGalathMap.getKey(uuid);
   }

   public static UUID getMasterUuid(GalathEntity galathEntity) {
      if (galathEntity == null) {
         return null;
      }

      return getMasterUuid(galathEntity.getGirlUuid());
   }

   public static UUID getGalathUuid(UUID uuid) {
      return masterGalathMap.getValue(uuid);
   }

   public static UUID getGalathUuid(EntityPlayer player) {
      if (player == null) {
         return null;
      }

      return getGalathUuid(player.getPersistentID());
   }

   public static void registerOwnership(UUID uuid, UUID uuid2) {
      masterGalathMap.put(uuid, uuid2);
   }

   public static void registerOwnership(EntityPlayer player, GalathEntity galathEntity) {
      if (player == null) {
         return;
      }

      if (galathEntity == null) {
         return;
      }

      registerOwnership(player.getPersistentID(), galathEntity.getGirlUuid());
   }

   public static void removeOwnership(UUID uuid) {
      masterGalathMap.remove(uuid);
   }

   public static void removeOwnership(EntityPlayer player) {
      if (player == null) {
         return;
      }

      removeOwnership(player.getPersistentID());
   }

   public static boolean canDoMorningBlowjob(UUID uuid, World world) {
      Long timeMillis = lastCumDosageTimes.get(uuid);

      if (!hasManglelie(uuid)) {
         return false;
      }

      if (timeMillis == null) {
         return true;
      }

      if (world.getTotalWorldTime() - timeMillis > 0L) {
         return true;
      }

      return false;
   }

   public static void setLastCumDosageTime(UUID uuid, Long timeMillis) {
      if (uuid == null) {
         Main.LOGGER.log(Level.WARN, "tried to save last cum dosage time on NULL player");
         return;
      }

      lastCumDosageTimes.put(uuid, timeMillis);
   }

   @SubscribeEvent
   public void onServerTick(ServerTickEvent serverTickEvent) {
      if (serverTickEvent.phase != Phase.END) {
         return;
      }

      World world = FMLCommonHandler.instance().getMinecraftServerInstance().getEntityWorld();
      ArrayList<EntityPlayer> list2 = new ArrayList<EntityPlayer>();

      for (Entry<UUID, UUID> var5 : masterGalathMap.entrySet()) {
         UUID uuid = var5.getKey();
         UUID uuid2 = var5.getValue();
         EntityPlayer player = world.getPlayerEntityByUUID(uuid);

         if (player == null) {
            continue;
         }

         if (GirlEntity.getGirlByUuidServer(uuid2) == null) {
            list2.add(player);
         }

      }

      for (EntityPlayer var13 : list2) {
         masterGalathMap.remove(var13.getPersistentID());
         ModNetwork.network.sendTo(new InformOfOwnershipPacket(false), (EntityPlayerMP)var13);
      }
   }

   @SubscribeEvent
   public void onWorldSave(Save save) {
      World world = save.getWorld();
      world.getMapStorage().setData("sexmod:galath_owner_ship", this);
      this.markDirty();
   }

   @SubscribeEvent
   public void onWorldLoad(Load load) {
      World world = load.getWorld();
      world.getMapStorage().getOrLoadData(GalathOwnershipData.class, "sexmod:galath_owner_ship");
   }

   @Override
   public void readFromNBT(NBTTagCompound nBTTagCompound) {
       NBTTagCompound nBTTagCompound2 = nBTTagCompound.getCompoundTag(OWNERSHIP_NBT_KEY);
       int n = nBTTagCompound2.getInteger("amount");
       for (int i = 0; i < n; ++i) {
           UUID uUID2 = nBTTagCompound2.getUniqueId("master" + i);
           UUID uUID = nBTTagCompound2.getUniqueId("galath" + i);
           long l = nBTTagCompound2.getLong("lastcumdosage" + i);
           if (uUID2 == null || uUID == null) {
               Main.LOGGER.fatal("OMFG WHOOP WHOOP SAVING DIDNT WORK CORRECTLY AAAAAAAAAAA");
               continue;
           }
           masterGalathMap.put(uUID2, uUID);
           lastCumDosageTimes.put(uUID2, l);
       }
       NBTTagCompound nBTTagCompound3 = nBTTagCompound.getCompoundTag(MANG_OWNERSHIP_NBT_KEY);
       for (int i3 = 0; nBTTagCompound3.hasUniqueId("mang" + i3); ++i3) {
           manglelieOwners.add(nBTTagCompound3.getUniqueId("mang" + i3));
       }
       nBTTagCompound.setTag(MANG_OWNERSHIP_NBT_KEY, new NBTTagCompound());
       nBTTagCompound.setTag(OWNERSHIP_NBT_KEY, new NBTTagCompound());
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt2 = new NBTTagCompound();
      nbt2.setInteger("amount", masterGalathMap.size());
      int i = 0;

      for (Entry<UUID, UUID> var5 : masterGalathMap.entrySet()) {
         UUID uuid = var5.getKey();
         UUID uuid2 = var5.getValue();
         Long timeMillis = lastCumDosageTimes.get(uuid);
         if (timeMillis == null) {
            timeMillis = 0L;
         }

         nbt2.setUniqueId("galath" + i, uuid2);
         nbt2.setUniqueId("master" + i, uuid);
         nbt2.setLong("lastcumdosage" + i, timeMillis);
         i++;
      }

      NBTTagCompound nbt3 = new NBTTagCompound();
      i = 0;

      for (UUID var12 : manglelieOwners) {
         nbt3.setUniqueId("mang" + i++, var12);
      }

      nbt.setTag("sexmod:ownershipdata", nbt2);
      nbt.setTag("sexmod:mangownershipdata", nbt3);
      return nbt;
   }

}
