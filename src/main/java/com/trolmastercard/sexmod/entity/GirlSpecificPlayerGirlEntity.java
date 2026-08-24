package com.trolmastercard.sexmod.entity;

import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.trolmastercard.sexmod.network.DummyWorldClient;

public abstract class GirlSpecificPlayerGirlEntity extends PlayerGirlEntity {
   public static final DataParameter<String> SYNCED_COLOR_NAME = EntityDataManager.createKey(GirlSpecificPlayerGirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(119);
   public static final DataParameter<BlockPos> SYNCED_COLOR_RGB = EntityDataManager.createKey(GirlSpecificPlayerGirlEntity.class, DataSerializers.BLOCK_POS)
      .getSerializer()
      .createKey(120);
   public static final DataParameter<String> SYNCED_APPEARANCE_DATA = EntityDataManager.createKey(GirlSpecificPlayerGirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(121);
   boolean needsAppearanceInit = true;
   String lastSyncedColorName = null;
   String lastSyncedAppearanceData = null;
   BlockPos lastSyncedColorRgb = null;

   protected GirlSpecificPlayerGirlEntity(World world) {
      super(world);
   }

   protected GirlSpecificPlayerGirlEntity(World world, UUID uuid) {
      super(world, uuid);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      if (this.world.isRemote && this.world instanceof DummyWorldClient) {
         return;
      }

      this.syncedData.register(SYNCED_APPEARANCE_DATA, this.createRandomAppearanceData(new StringBuilder()));
   }

   protected abstract String createRandomAppearanceData(StringBuilder var1);

   public static String[] getAppearanceDataParts(GirlEntity girl) {
      return girl.getDataManager().get(SYNCED_APPEARANCE_DATA).split("-");
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.checkAppearanceChanged();
      if (!this.needsAppearanceInit) {
         return;
      }

      if (this.world.isRemote) {
         this.reloadRenderers();
         this.needsAppearanceInit = true;
         return;
      }

      EntityPlayer player = this.getOwnerPlayer();

      if (player == null) {
         return;
      }

      String string = player.getEntityData().getString("sexmod:GirlSpecific" + CharacterType.ofEntity(this));

      this.needsAppearanceInit = false;
      if (!"".equals(string)) {
         this.applyAppearanceIndices(decodeAppearanceIndices(string));
      }

   }

   void checkAppearanceChanged() {
      if (!this.world.isRemote) {
         return;
      }

      String string2 = this.syncedData.get(SYNCED_COLOR_NAME);
      String string = this.syncedData.get(SYNCED_APPEARANCE_DATA);
      BlockPos blockPos = this.syncedData.get(SYNCED_COLOR_RGB);
      if (this.lastSyncedColorName == null) {
         this.lastSyncedColorName = string2;
         this.lastSyncedAppearanceData = string;
         this.lastSyncedColorRgb = blockPos;
         return;
      }

      if (!this.lastSyncedAppearanceData.equals(string) || !this.lastSyncedColorName.equals(string2) || !this.lastSyncedColorRgb.equals(blockPos)) {
         this.reloadRenderers();
      }

      this.lastSyncedColorName = string2;
      this.lastSyncedAppearanceData = string;
      this.lastSyncedColorRgb = blockPos;
   }

   protected abstract void reloadRenderers();

}
