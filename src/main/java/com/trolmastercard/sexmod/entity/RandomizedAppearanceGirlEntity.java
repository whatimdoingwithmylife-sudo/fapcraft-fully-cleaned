package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.ModConstants;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.trolmastercard.sexmod.network.DummyWorldClient;

public abstract class RandomizedAppearanceGirlEntity extends GirlEntity {
   public static final DataParameter<String> BODY_COLOR = EntityDataManager.createKey(RandomizedAppearanceGirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(119);
   public static final DataParameter<BlockPos> EYE_COLOR = EntityDataManager.createKey(RandomizedAppearanceGirlEntity.class, DataSerializers.BLOCK_POS)
      .getSerializer()
      .createKey(120);
   public static final DataParameter<String> MODEL_SEED = EntityDataManager.createKey(RandomizedAppearanceGirlEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(121);
   String lastBodyColor = null;
   String lastModelSeed = null;
   BlockPos lastEyeColor = null;

   protected RandomizedAppearanceGirlEntity(World world) {
      super(world);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      if (this.world.isRemote && this.world instanceof DummyWorldClient) {
         return;
      }

      this.syncedData.register(MODEL_SEED, this.generateModelSeed(new StringBuilder()));
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.checkAppearanceChanged();
   }

   void checkAppearanceChanged() {
      if (!this.world.isRemote) {
         return;
      }

      String string2 = this.syncedData.get(BODY_COLOR);
      String string = this.syncedData.get(MODEL_SEED);
      BlockPos blockPos = this.syncedData.get(EYE_COLOR);
      if (this.lastBodyColor == null) {
         this.lastBodyColor = string2;
         this.lastModelSeed = string;
         this.lastEyeColor = blockPos;
         return;
      }

      if (!this.lastModelSeed.equals(string) || !this.lastBodyColor.equals(string2) || !this.lastEyeColor.equals(blockPos)) {
         this.onAppearanceChanged();
      }

      this.lastBodyColor = string2;
      this.lastModelSeed = string;
      this.lastEyeColor = blockPos;
   }

   protected abstract void onAppearanceChanged();

   protected abstract String generateModelSeed(StringBuilder var1);

   public static void appendPaddedInt(StringBuilder stringBuilder, int i) {
      if (i < 10) {
         stringBuilder.append(0);
      }

      stringBuilder.append(i);
      stringBuilder.append("-");
   }

   public static void appendRandomIntInclusive(StringBuilder stringBuilder, int i) {
      int i3 = ModConstants.RANDOM.nextInt(i + 1);

      if (i3 < 10) {
         stringBuilder.append(0);
      }

      stringBuilder.append(i3);
      stringBuilder.append("-");
   }

   public static void appendGaussianValue(StringBuilder stringBuilder) {
      double d = ModConstants.RANDOM.nextDouble();
      double d3 = Math.pow(Math.E, -Math.pow(-2.5 + 5.0 * d, 2.0));
      String string = String.format("%.2f", d3);
      String[] stringArray = string.split("\\.");
      if (stringArray.length < 2) {
         stringArray = string.split(",");
      }

      string = stringArray[1];
      stringBuilder.append(string).append("-");
   }

   public static void appendRandomIntExclusive(StringBuilder stringBuilder, int i) {
      int i3 = ModConstants.RANDOM.nextInt(i);

      if (i3 < 10) {
         stringBuilder.append(0);
      }

      stringBuilder.append(i3);
      stringBuilder.append("-");
   }

   public static String[] getModelSeedParts(GirlEntity girl) {
      return girl.getDataManager().get(MODEL_SEED).split("-");
   }

}
