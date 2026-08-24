package com.trolmastercard.sexmod.entity;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

public class SuccubusDrainDamageSource extends DamageSource {
   GalathEntity galath;
   Vec3d damageLocation;

   public SuccubusDrainDamageSource(GalathEntity galathEntity) {
      super("galath");
      this.galath = galathEntity;
      this.damageLocation = galathEntity.getPositionVector();
   }

   @Override
   public ITextComponent getDeathMessage(EntityLivingBase livingBase) {
      return new TextComponentString(livingBase.getName() + " got his cum drained by a Succubus");
   }

   @Override
   public boolean isUnblockable() {
      return true;
   }

   @Override
   public boolean canHarmInCreative() {
      return true;
   }

   @Nullable
   @Override
   public Entity getImmediateSource() {
      return this.galath;
   }

   @Nullable
   @Override
   public Entity getTrueSource() {
      return this.galath;
   }

   @Nullable
   @Override
   public Vec3d getDamageLocation() {
      return this.damageLocation;
   }
}
