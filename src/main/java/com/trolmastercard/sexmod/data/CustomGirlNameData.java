package com.trolmastercard.sexmod.data;

import com.trolmastercard.sexmod.entity.CharacterType;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent.Load;
import net.minecraftforge.event.world.WorldEvent.Save;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CustomGirlNameData extends WorldSavedData {
   static final String DATA_NAME = "sexmod:customstaticgirlnames";
   // BUG (suspected): readFromNBT never clears this static map before merging the
   // freshly loaded world's names, and nothing resets it on world unload either, so
   // custom names from a previous world leak into the next one.
   static final HashMap<UUID, HashMap<CharacterType, String>> customNames = new HashMap<>();

   public CustomGirlNameData() {
      super("sexmod:customstaticgirlnames");
   }

   public CustomGirlNameData(String string) {
      super("sexmod:customstaticgirlnames");
   }

   @SubscribeEvent
   public void onWorldSave(Save save) {
      World world = save.getWorld();
      world.getMapStorage().setData("sexmod:customstaticgirlnames", this);
      this.markDirty();
   }

   @SubscribeEvent
   public void onWorldLoad(Load load) {
      World world = load.getWorld();
      world.getMapStorage().getOrLoadData(CustomGirlNameData.class, "sexmod:customstaticgirlnames");
   }

   public static void setName(UUID uuid, CharacterType characterType, String string) {
      HashMap<CharacterType, String> map = customNames.get(uuid);
      if (map == null) {
         map = new HashMap<>();
      }

      map.put(characterType, string);
      customNames.put(uuid, map);
   }

   @Nullable
   public static String getName(UUID uuid, CharacterType characterType) {
      HashMap<CharacterType, String> map = customNames.get(uuid);

      if (map == null) {
         return null;
      }

      return map.get(characterType);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      for (String var3 : nbt.getKeySet()) {
         UUID uuid;
         try {
            uuid = UUID.fromString(var3);
         } catch (IllegalArgumentException illegalArgumentException) {
            continue;
         }

         customNames.put(uuid, this.readNamesFromNbt(nbt.getCompoundTag(var3)));
      }
   }

   @Override
   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      for (Entry<UUID, HashMap<CharacterType, String>> var3 : customNames.entrySet()) {
         UUID uuid = var3.getKey();
         nbt.setTag(uuid.toString(), this.writeNamesToNbt(var3.getValue()));
      }

      return nbt;
   }

   private NBTTagCompound writeNamesToNbt(HashMap<CharacterType, String> map) {
      NBTTagCompound nbt = new NBTTagCompound();

      for (Entry<CharacterType, String> var4 : map.entrySet()) {
         nbt.setString(var4.getKey().name(), var4.getValue());
      }

      return nbt;
   }

   private HashMap<CharacterType, String> readNamesFromNbt(NBTTagCompound nbt) {
      HashMap<CharacterType, String> map = new HashMap<>();

      for (CharacterType var6 : CharacterType.values()) {
         String string = nbt.getString(var6.name());

         if (!"".equals(string)) {
            map.put(var6, string);
         }

      }

      return map;
   }

}
