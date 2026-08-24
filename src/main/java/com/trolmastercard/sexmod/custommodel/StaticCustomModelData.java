package com.trolmastercard.sexmod.custommodel;

import com.trolmastercard.sexmod.entity.GalathEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.ManglelieEntity;
import com.trolmastercard.sexmod.entity.galath.GalathOwnershipData;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class StaticCustomModelData extends WorldSavedData {
   static final String DATA_NAME = "sexmod:static_custom_model_manager";
   static final String LEGACY_DATA_NAME = "sexmod:static_custom_model_manager";
   public static HashMap<UUID, String> galathModels = new HashMap<>();
   public static HashMap<UUID, String> manglelieModels = new HashMap<>();

   public StaticCustomModelData() {
      super("sexmod:static_custom_model_manager");
   }

   public StaticCustomModelData(String string) {
      super("sexmod:static_custom_model_manager");
   }

   public static String getModelCode(GirlEntity girl) {
      String string = findModelCode(girl);

      return string == null ? "" : string;

   }

   private static String findModelCode(GirlEntity girl) {
      if (girl instanceof GalathEntity) {
         UUID uuid = girl.getGirlUuid();
         UUID uuid2 = GalathOwnershipData.getMasterUuid(uuid);
         if (uuid2 == null) {
            uuid2 = uuid;
         }

         return galathModels.get(uuid2);
      } else if (girl instanceof ManglelieEntity) {
         UUID uuid3 = GalathOwnershipData.getMasterUuid(((ManglelieEntity)girl).getMommyUuid());

         if (uuid3 == null) {
            return manglelieModels.get(girl.getGirlUuid());
         }

         return manglelieModels.get(uuid3);
      } else {
         return null;
      }
   }

   public static void saveModelCode(GirlEntity girl) {
      if (girl instanceof GalathEntity) {
         UUID uuid = girl.getGirlUuid();
         UUID uuid2 = GalathOwnershipData.getMasterUuid(uuid);
         if (uuid2 == null) {
            uuid2 = uuid;
         }

         galathModels.put(uuid2, girl.getCustomModel());
      } else {
         if (girl instanceof ManglelieEntity) {
            UUID uuid3 = GalathOwnershipData.getMasterUuid(((ManglelieEntity)girl).getMommyUuid());
            UUID uuid4 = uuid3 == null ? girl.getGirlUuid() : uuid3;

            manglelieModels.put(uuid4, girl.getCustomModel());
         }
      }
   }

   @SubscribeEvent
   public void onWorldSave(Save save) {
      World world = save.getWorld();
      world.getMapStorage().setData("sexmod:static_custom_model_manager", this);
      this.markDirty();
   }

   @SubscribeEvent
   public void onWorldLoad(Load load) {
      World world = load.getWorld();
      world.getMapStorage().getOrLoadData(StaticCustomModelData.class, "sexmod:static_custom_model_manager");
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt2 = nbt.getCompoundTag("sexmod:static_custom_model_manager");
      this.readMapFromNbt(nbt2.getCompoundTag("galath"), galathModels);
      this.readMapFromNbt(nbt2.getCompoundTag("mang"), manglelieModels);
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagCompound nbt2 = new NBTTagCompound();
      nbt2.setTag("galath", this.writeMapToNbt(galathModels));
      nbt2.setTag("mang", this.writeMapToNbt(manglelieModels));
      nbt.setTag("sexmod:static_custom_model_manager", nbt2);
      return nbt;
   }

   NBTTagCompound writeMapToNbt(HashMap<UUID, String> map) {
      NBTTagCompound nbt = new NBTTagCompound();
      int i = 0;

      for (Entry<UUID, String> var5 : map.entrySet()) {
         UUID uuid = var5.getKey();
         nbt.setString("UUID" + i, uuid.toString());
         nbt.setString("MODEL" + i, var5.getValue());
         i++;
      }

      return nbt;
   }

   void readMapFromNbt(NBTTagCompound nbt, HashMap<UUID, String> map) {
      int i = 0;

      while (true) {
         String string = nbt.getString("UUID" + i);

         if ("".equals(string)) {
            return;
         }

         map.put(UUID.fromString(string), nbt.getString("MODEL" + i));
         i++;
      }
   }

   public static void clear() {
      galathModels.clear();
      manglelieModels.clear();
   }

}
