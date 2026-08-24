package com.trolmastercard.sexmod.data;

import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.HashMap;
import java.util.UUID;

public class GirlUuidRegistry {
   static HashMap<UUID, GirlEntity> registry = new HashMap<>();

   public static void register(GirlEntity girl) {
      registry.put(girl.getGirlUuid(), girl);
   }

   public static void unregister(GirlEntity girl) {
      registry.remove(girl.getGirlUuid());
   }

   public static void clear() {
      registry.clear();
   }

   public static GirlEntity get(UUID uuid) {
      return registry.get(uuid);
   }
}
