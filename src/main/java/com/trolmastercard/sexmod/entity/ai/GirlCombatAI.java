package com.trolmastercard.sexmod.entity.ai;

import com.google.common.collect.Multimap;
import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.VectorUtil;
import java.util.List;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GirlCombatAI extends GirlCompanionAI {
   NpcGirlEntity npcGirl;
   EntityLivingBase attackTarget;
   Entity vehicle;
   double ownerDistance = Float.MAX_VALUE;
   Vec3d ownerPosition = Vec3d.ZERO;
   int idleTicks = 0;
   int attackCooldownTicks = 0;
   int meleeCooldownTicks = 0;
   int bowChargeTicks = 0;
   int followLingerTicks = 0;

   public GirlCombatAI(NpcGirlEntity npcGirlEntity) {
      super(npcGirlEntity);
      this.npcGirl = npcGirlEntity;
   }

   @Override
   public void updateTask() {
      super.updateTask();
      this.ownerDistance = (double)this.npcGirl.getDistance(this.owner);
      this.ownerPosition = this.owner.getPositionVector();
      if (this.npcGirl.getCurrentAction() == SexAction.BOW) {
         this.npcGirl.setCurrentAction(SexAction.NULL);
      }
   }

   boolean isValidAttackTarget(EntityLivingBase entityLivingBase) {
      Vec3d vec3d = this.npcGirl.getPositionVector();
      if (entityLivingBase instanceof GirlEntity || this.attackCooldownTicks > 0) {
         return false;
      }

      if (entityLivingBase == null) {
         return false;
      }

      if (entityLivingBase.world == null) {
         return false;
      }

      if (this.npcGirl.equals(entityLivingBase)) {
         return false;
      }

      if (!entityLivingBase.isEntityAlive()) {
         return false;
      }

      if (!(vec3d.distanceTo(this.owner.getPositionVector()) < 15.0)) {
         return false;
      }

      if (!(vec3d.distanceTo(entityLivingBase.getPositionVector()) < 20.0)) {
         return false;
      }

      return !entityLivingBase.equals(this.owner);
   }

   @Override
   protected void handleState(GirlCompanionAI.a state) {
      switch (state) {
         case ATTACK: {
            this.npcGirl.getLookHelper().setLookPositionWithEntity(this.attackTarget, 30.0F, 30.0F);
            double distance = this.npcGirl.getDistance(this.attackTarget);
            this.navigator.clearPath();
            if (distance < 1.9 && --this.meleeCooldownTicks <= 0) {
               this.meleeAttack();
               break;
            }
            if (this.npcGirl.equipmentInventory.getStackInSlot(1).getItem() instanceof ItemBow
               && this.npcGirl.getEntitySenses().canSee(this.attackTarget)
               && ++this.bowChargeTicks > 0
               && distance > 6.0) {
               this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 2);
               this.npcGirl.setCurrentAction(SexAction.BOW);
               if (++this.bowChargeTicks >= 32) {
                  this.bowChargeTicks = -20;
                  this.shootArrow();
                  this.npcGirl.setCurrentAction(SexAction.NULL);
               }
               this.ownerDistance = this.npcGirl.getDistance(this.owner);
               this.ownerPosition = this.owner.getPositionVector();
               break;
            }
            if (distance < 2.0) {
               this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 1);
               this.navigator.tryMoveToEntityLiving(this.attackTarget, 0.5);
               this.npcGirl.setMovementState(GirlEntity.a.WALK);
            } else {
               this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 1);
               this.navigator.tryMoveToEntityLiving(this.attackTarget, 0.7);
               this.npcGirl.setMovementState(GirlEntity.a.RUN);
            }
            break;
         }
         case FOLLOW: {
            this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 0);
            double distance = this.npcGirl.getDistance(this.owner);
            if ((double)this.navigator.getPathSearchRange() > distance) {
               this.navigator.clearPath();
               if (!this.npcGirl.downed) {
                  this.navigator.tryMoveToEntityLiving(this.owner, 0.5);
                  this.applyForwardMotionInAir();
               }
            } else {
               this.teleportToOwner();
            }
            this.idleTicks = 300;
            this.updateMovementSpeed();
            break;
         }
         case IDLE: {
            this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 0);
            if (this.npcGirl.downed) {
               if (this.npcGirl.getDistance(this.owner) > 10.0F) {
                  this.teleportToOwner();
               }
               break;
            }
            if (++this.idleTicks > 200 + ModConstants.RANDOM.nextInt(100)) {
               this.idleTicks = 0;
               Vec3d ownerPos = this.owner.getPositionVector();
               Vec3d wanderPos = new Vec3d(
                  ownerPos.x + 1.0 + (double)(ModConstants.RANDOM.nextFloat() * 3.0F),
                  ownerPos.y,
                  ownerPos.z + 1.0 + (double)(ModConstants.RANDOM.nextFloat() * 3.0F));
               this.navigator.clearPath();
               this.navigator.tryMoveToXYZ(wanderPos.x, wanderPos.y, wanderPos.z, 0.5);
            }
            this.updateMovementSpeed();
            break;
         }
         case RIDE: {
            if (this.npcGirl.isRiding()) {
               this.npcGirl.setCurrentAction(SexAction.SIT);
               break;
            }
            this.npcGirl.setNoGravity(true);
            this.npcGirl.noClip = true;
            Vec3d ridePos = this.owner.getPositionVector().subtract(this.vehicle.getLookVec().x * 0.5, 0.0, this.vehicle.getLookVec().z * 0.5);
            this.npcGirl.setPositionAndRotation(ridePos.x, ridePos.y, ridePos.z, 0.0F, 0.0F);
            this.npcGirl.motionX = 0.0;
            this.npcGirl.motionY = 0.0;
            this.npcGirl.motionZ = 0.0;
            this.npcGirl.setCurrentAction(SexAction.RIDE);
            break;
         }
         case DOWNED: {
            this.navigator.clearPath();
         }
      }
   }

   @Override
   protected GirlCompanionAI.a computeState() {
      --this.attackCooldownTicks;
      if (this.npcGirl.downed) {
         return GirlCompanionAI.a.DOWNED;
      }

      if (this.npcGirl.getPartnerUuid() != null) {
         return GirlCompanionAI.a.DOWNED;
      }

      if (this.owner.isRiding()) {
         Entity entity = this.owner.getRidingEntity();
         boolean riding = this.npcGirl.isRiding() || this.npcGirl.startRiding(entity);
         if (riding || entity instanceof EntityHorse && ((EntityHorse)entity).isHorseSaddled()) {
            this.vehicle = entity;
            return GirlCompanionAI.a.RIDE;
         }
      } else if (this.npcGirl.isRiding() || this.currentState == GirlCompanionAI.a.RIDE) {
         this.npcGirl.setCurrentAction(SexAction.NULL);
         this.npcGirl.dismountRidingEntity();
         this.npcGirl.noClip = false;
         this.npcGirl.setNoGravity(false);
      }

      if (this.isValidAttackTarget(this.attackTarget)) {
         return GirlCompanionAI.a.ATTACK;
      }

      DamageSource damageSource = this.npcGirl.getLastDamageSource();
      if (damageSource != null) {
         Entity entity = (EntityLivingBase)damageSource.getTrueSource();
         if (this.isValidAttackTarget((EntityLivingBase)entity)) {
            this.attackTarget = (EntityLivingBase)entity;
            return GirlCompanionAI.a.ATTACK;
         }
      }

      Entity entity = this.owner.getLastAttackedEntity();
      if (this.owner.ticksExisted - this.owner.getLastAttackedEntityTime() < 140 && this.isValidAttackTarget((EntityLivingBase)entity)) {
         this.attackTarget = (EntityLivingBase)entity;
         return GirlCompanionAI.a.ATTACK;
      }

      if (this.currentState != GirlCompanionAI.a.FOLLOW) {
         damageSource = this.owner.getLastDamageSource();
         if (damageSource != null) {
            entity = (EntityLivingBase)damageSource.getTrueSource();
            if (this.isValidAttackTarget((EntityLivingBase)entity)) {
               this.attackTarget = (EntityLivingBase)entity;
               return GirlCompanionAI.a.ATTACK;
            }
         }

         Vec3d vec3d = this.npcGirl.getPositionVector();
         AxisAlignedBB axisAlignedBB = new AxisAlignedBB(vec3d.x - 5.0, vec3d.y - 2.0, vec3d.z - 5.0, vec3d.x + 5.0, vec3d.y + 2.0, vec3d.z + 5.0);
         List<EntityMob> list = this.npcGirl.world.getEntitiesWithinAABB(EntityMob.class, axisAlignedBB);
         list.sort((entityMob, entityMob2) -> {
            double d = entityMob.getDistance(this.npcGirl);
            double d2 = entityMob2.getDistance(this.npcGirl);
            return d == d2 ? 0 : (d < d2 ? -1 : 1);
         });
         for (EntityMob entityMob3 : list) {
            if (this.isValidAttackTarget(entityMob3) && !(entityMob3 instanceof EntityCreeper)) {
               this.attackTarget = entityMob3;
               return GirlCompanionAI.a.ATTACK;
            }
         }
      }

      float f = this.npcGirl.getDistance(this.owner);
      boolean bl = f > 5.0F;
      if (!bl && this.currentState == GirlCompanionAI.a.FOLLOW) {
         // Near the owner while already following: linger in FOLLOW for up to 60 ticks.
         if (++this.followLingerTicks <= 60) {
            bl = true;
         } else {
            bl = false;
            this.followLingerTicks = 0;
         }
      }

      if (bl && this.currentState == GirlCompanionAI.a.ATTACK) {
         this.attackCooldownTicks = 60;
      }

      return bl ? GirlCompanionAI.a.FOLLOW : GirlCompanionAI.a.IDLE;
   }

   public void shootArrow() {
      EntityArrow entityArrow = this.createArrow();
      double d = this.attackTarget.posX - this.npcGirl.posX;
      double d5 = this.attackTarget.getEntityBoundingBox().minY + (double)(this.attackTarget.height / 3.0F) - entityArrow.posY;
      double d6 = this.attackTarget.posZ - this.npcGirl.posZ;
      double d7 = (double)MathHelper.sqrt(d * d + d6 * d6);
      entityArrow.shoot(d, d5 + d7 * 0.2F, d6, 1.6F, 2.0F);
      this.npcGirl.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 1.0F, 1.0F / (this.npcGirl.getRNG().nextFloat() * 0.4F + 0.8F));
      this.npcGirl.world.spawnEntity(entityArrow);
      entityArrow.setDamage(4.5);
   }

   protected EntityArrow createArrow() {
      EntityTippedArrow entityTippedArrow = new EntityTippedArrow(this.npcGirl.world, this.npcGirl);
      ItemStack itemStack = this.npcGirl.equipmentInventory.getStackInSlot(1);
      double d = (double)EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, itemStack);
      int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, itemStack);
      int i3 = EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, itemStack);

      if (d != 0.0) {
         entityTippedArrow.setDamage(entityTippedArrow.getDamage() + d * 0.5 + 0.5);
      }

      if (i != 0) {
         entityTippedArrow.setKnockbackStrength(i);
      }

      if (i3 != 0) {
         entityTippedArrow.setFire(100);
      }

      return entityTippedArrow;
   }

   void meleeAttack() {
      this.npcGirl.setCurrentAction(SexAction.ATTACK);
      this.dataManager.set(NpcGirlEntity.ATTACK_STATE, 1);
      ItemStack itemStack = this.npcGirl.equipmentInventory.getStackInSlot(0);
      Multimap<String, AttributeModifier> multimap = itemStack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);
      float f = 0.0F;
      float f2 = 0.0F;
      for (AttributeModifier attributeModifier : multimap.get(SharedMonsterAttributes.ATTACK_DAMAGE.getName())) {
         f = (float)attributeModifier.getAmount();
      }
      for (AttributeModifier attributeModifier : multimap.get(SharedMonsterAttributes.ATTACK_SPEED.getName())) {
         f2 = (float)attributeModifier.getAmount();
      }
      f2 = Math.max(f2, 0.5F);
      float f3 = EnchantmentHelper.getModifierForCreature(itemStack, this.attackTarget.getCreatureAttribute());
      int n = EnchantmentHelper.getEnchantmentLevel(Enchantments.KNOCKBACK, itemStack);
      int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, itemStack);
      int i3 = EnchantmentHelper.getEnchantmentLevel(Enchantments.SWEEPING, itemStack);
      this.attackTarget.knockBack(this.npcGirl, (float)n * 0.5F, MathHelper.sin(this.npcGirl.rotationYaw * ((float)Math.PI / 180F)), -MathHelper.cos(this.npcGirl.rotationYaw * ((float)Math.PI / 180F)));
      this.attackTarget.setFire(i * 4);
      if (i3 != 0) {
         float f4 = 0.5F;
         if (i3 == 2) {
            f4 = 0.67F;
         } else if (i3 == 3) {
            f4 = 0.75F;
         }
         for (EntityLivingBase entityLivingBase : this.npcGirl.world.getEntitiesWithinAABB(EntityLivingBase.class, this.attackTarget.getEntityBoundingBox().grow(1.0, 0.25, 1.0))) {
            if (entityLivingBase == this.npcGirl || entityLivingBase == this.owner) {
               continue;
            }

            if (entityLivingBase == this.attackTarget) {
               continue;
            }

            if (this.npcGirl.isOnSameTeam(entityLivingBase)) {
               continue;
            }

            if (!(this.npcGirl.getDistanceSq(entityLivingBase) < 9.0)) {
               continue;
            }

            entityLivingBase.knockBack(this.npcGirl, 0.4F, MathHelper.sin(this.npcGirl.rotationYaw * ((float)Math.PI / 180F)), -MathHelper.cos(this.npcGirl.rotationYaw * ((float)Math.PI / 180F)));
            entityLivingBase.attackEntityFrom(DamageSource.causeMobDamage(this.npcGirl), (f + f3) * f4);
         }
      }
      this.attackTarget.attackEntityFrom(DamageSource.causeMobDamage(this.npcGirl), f + f3);
      this.meleeCooldownTicks = Math.round(Math.abs(f2) / 3.373494F * 20.0F);
   }

   @Override
   protected double updateMovementSpeed() {
      double d = super.updateMovementSpeed();
      if (this.npcGirl.downed) {
         d = 0.0;
      }

      this.navigator.setSpeed(d);
      this.npcGirl.setMovementState(this.npcGirl.getMovementState());
      return d;
   }

   @Override
   public void resetTask() {
      super.resetTask();
      this.npcGirl.getDataManager().set(NpcGirlEntity.ATTACK_STATE, 0);
   }

   void applyForwardMotionInAir() {
      if (this.npcGirl.onGround || this.npcGirl.isInWater()) {
         return;
      }

      if (this.npcGirl.motionX + this.npcGirl.motionZ != 0.0) {
         return;
      }

      if (this.npcGirl.motionY <= 0.0) {
         return;
      }

      Vec3d vec3d = new Vec3d(0.0, 0.0, 0.1F);
      vec3d = VectorUtil.rotateYaw(vec3d, this.npcGirl.rotationYaw);
      this.npcGirl.motionX = vec3d.x;
      this.npcGirl.motionZ = vec3d.z;
   }

   public static class a {
      @SubscribeEvent
      public void onGirlHurt(LivingHurtEvent livingHurtEvent) {
         if (livingHurtEvent.getEntityLiving() instanceof NpcGirlEntity) {
            NpcGirlEntity npcGirlEntity = (NpcGirlEntity)livingHurtEvent.getEntityLiving();
            if (npcGirlEntity.downed) {
               livingHurtEvent.setCanceled(true);
               return;
            }

            if (npcGirlEntity.getHealth() - livingHurtEvent.getAmount() < 0.0F
               && !((String)npcGirlEntity.getDataManager().get(NpcGirlEntity.MASTER)).equals("")) {
               npcGirlEntity.downed = true;
               npcGirlEntity.setCurrentAction(SexAction.DOWNED);
               livingHurtEvent.setAmount(npcGirlEntity.getHealth() - 1.0F);
               npcGirlEntity.getNavigator().clearPath();
            }
         }
      }

      @SubscribeEvent
      public void onGirlHeal(LivingHealEvent livingHealEvent) {
         if (livingHealEvent.getEntityLiving() instanceof NpcGirlEntity) {
            NpcGirlEntity npcGirlEntity = (NpcGirlEntity)livingHealEvent.getEntityLiving();
            if (npcGirlEntity.downed && npcGirlEntity.getHealth() + livingHealEvent.getAmount() >= npcGirlEntity.getMaxHealth()) {
               npcGirlEntity.downed = false;
               npcGirlEntity.setCurrentAction(SexAction.NULL);
            }
         }
      }

      @SubscribeEvent
      public void onGirlDeath(LivingDeathEvent livingDeathEvent) {
         if (livingDeathEvent.getEntityLiving() instanceof NpcGirlEntity) {
            NpcGirlEntity npcGirlEntity = (NpcGirlEntity)livingDeathEvent.getEntityLiving();
            if (npcGirlEntity.world.isRemote) {
               return;
            }

            for (int i = 0; i < 6; i++) {
               Item item = npcGirlEntity.equipmentInventory.getStackInSlot(i).getItem();
               if (item != Items.AIR) {
                  npcGirlEntity.dropItem(item, 1);
               }
            }
         }
      }
   }
}
