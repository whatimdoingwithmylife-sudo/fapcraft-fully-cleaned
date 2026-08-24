package com.trolmastercard.sexmod.entity;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

public class GalathAttackDamageSource extends DamageSource {
   GalathEntity galath;
   Vec3d damageLocation;

   public GalathAttackDamageSource(GalathEntity galathEntity) {
      super("galath");
      this.galath = galathEntity;
      this.damageLocation = galathEntity.getPositionVector();
   }

   @Override
   public ITextComponent getDeathMessage(EntityLivingBase livingBase) {
      return new TextComponentString(livingBase.getName() + " was slain by Galath");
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
