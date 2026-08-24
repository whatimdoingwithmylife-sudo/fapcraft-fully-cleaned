package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import net.minecraft.entity.Entity;

public enum CharacterType {
   JENNY(JennyEntity.class, 177013, PlayerJennyEntity.class, 12388645),
   ELLIE(EllieEntity.class, 228922, PlayerEllieEntity.class, 46348348),
   BIA(BiaEntity.class, 230053, PlayerBiaEntity.class, 65456415),
   SLIME(SlimeGirlEntity.class, 168597, PlayerSlimeEntity.class, 54816432),
   BEE(BeeEntity.class, 4663354, PlayerBeeEntity.class, 48648638),
   ALLIE(AllieEntity.class, 5614613, PlayerAllieEntity.class, 64867483),
   LUNA(LunaEntity.class, 6816463, PlayerLunaEntity.class, 81234824),
   KOBOLD(KoboldEntity.class, 5648456, PlayerKoboldEntity.class, 62484851, true),
   GOBLIN(GoblinEntity.class, 4567275, PlayerGoblinEntity.class, 6584344, true),
   GALATH(GalathEntity.class, 314351, PlayerGalathEntity.class, 652535516),
   MANGLELIE(ManglelieEntity.class, 618151);

   public final int npcID;
   public final int playerID;
   public final Class<? extends GirlEntity> npcClass;
   public final Class<? extends PlayerGirlEntity> playerClass;
   public final boolean isNpcOnly;
   public final int editorID;
   public final boolean hasSpecifics;

   private CharacterType(Class<? extends GirlEntity> entityClass, int i, Class<? extends PlayerGirlEntity> entityClass2, int i3, boolean flag) {
      this.npcID = i;
      this.playerID = i3;
      this.npcClass = entityClass;
      this.playerClass = entityClass2;
      this.isNpcOnly = false;
      this.hasSpecifics = flag;
      this.editorID = ModConstants.nextCharacterEditorId++;
   }

   private CharacterType(Class<? extends GirlEntity> entityClass, int i, Class<? extends PlayerGirlEntity> entityClass2, int i3) {
      this.npcID = i;
      this.playerID = i3;
      this.npcClass = entityClass;
      this.playerClass = entityClass2;
      this.isNpcOnly = false;
      this.hasSpecifics = false;
      this.editorID = ModConstants.nextCharacterEditorId++;
   }

   private CharacterType(Class<? extends GirlEntity> entityClass, int i) {
      this.npcID = i;
      this.npcClass = entityClass;
      this.isNpcOnly = true;
      this.hasSpecifics = false;
      this.editorID = ModConstants.nextCharacterEditorId++;
      this.playerClass = null;
      this.playerID = 0;
   }

   public static CharacterType findByString(String string) {
      for (CharacterType value : values()) {
         if (value.toString().equalsIgnoreCase(string)) {
            return value;
         }

      }

      return JENNY;
   }

   public static CharacterType ofEntity(Entity entity) {
      if (!(entity instanceof GirlEntity)) {
         return null;
      }

      GirlEntity girl = (GirlEntity)entity;
      Class entityClass = girl.getClass();

      for (CharacterType value : values()) {
         if (entityClass.equals(value.npcClass)) {
            return value;
         }

         if (entityClass.equals(value.playerClass)) {
            return value;
         }

      }

      return null;
   }

}
