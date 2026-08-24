package com.trolmastercard.sexmod.entity.ai;

import com.google.common.base.Predicate;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class AttackKoboldTargetAI extends EntityAINearestAttackableTarget<KoboldEntity> {
   private final int targetSelectionChance;
   private final boolean onlyInDarkness;

   public AttackKoboldTargetAI(EntityCreature entityCreature, boolean flag, boolean flag2) {
      this(entityCreature, flag, false, flag2);
   }

   public AttackKoboldTargetAI(EntityCreature entityCreature, boolean flag, boolean flag2, boolean flag3) {
      this(entityCreature, 10, flag, flag2, null, flag3);
   }

   public AttackKoboldTargetAI(EntityCreature entityCreature, int i, boolean flag, boolean flag2, @Nullable Predicate predicate, boolean flag3) {
      super(entityCreature, KoboldEntity.class, i, flag, flag2, predicate);
      this.targetSelectionChance = i;
      this.onlyInDarkness = flag3;
   }

   @Override
   public boolean shouldExecute() {
      if (this.onlyInDarkness) {
         float f = this.taskOwner.getBrightness();
         if (f >= 0.5F) {
            return false;
         }
      }

      if (this.targetSelectionChance > 0 && this.taskOwner.getRNG().nextInt(this.targetSelectionChance) != 0) {
         return false;
      }

      List<KoboldEntity> list = this.taskOwner.world.getEntitiesWithinAABB(this.targetClass, this.getTargetableArea(this.getTargetDistance()), this.targetEntitySelector);
      if (list.isEmpty()) {
         return false;
      }

      ArrayList<Entity> arrayList = new ArrayList<>();
      for (KoboldEntity koboldEntity : list) {
         if (koboldEntity.hasMaster()) {
            arrayList.add(koboldEntity);
         }
      }

      if (arrayList.isEmpty()) {
         return false;
      }

      arrayList.sort(this.sorter);
      this.targetEntity = (KoboldEntity)arrayList.get(0);
      return true;
   }
}
