package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.ModConstants;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GirlArmorHandler {
   public GirlArmorHandler() {
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.HEAD, ArmorMaterial.LEATHER, 1, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.HEAD, ArmorMaterial.GOLD, 2, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.HEAD, ArmorMaterial.CHAIN, 2, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.HEAD, ArmorMaterial.IRON, 2, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.HEAD, ArmorMaterial.DIAMOND, 3, 3);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.CHEST, ArmorMaterial.LEATHER, 3, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.CHEST, ArmorMaterial.GOLD, 5, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.CHEST, ArmorMaterial.CHAIN, 5, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.CHEST, ArmorMaterial.IRON, 6, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.CHEST, ArmorMaterial.DIAMOND, 8, 3);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.LEGS, ArmorMaterial.LEATHER, 2, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.LEGS, ArmorMaterial.GOLD, 3, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.LEGS, ArmorMaterial.CHAIN, 4, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.LEGS, ArmorMaterial.IRON, 5, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.LEGS, ArmorMaterial.DIAMOND, 6, 3);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.FEET, ArmorMaterial.LEATHER, 1, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.FEET, ArmorMaterial.GOLD, 1, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.FEET, ArmorMaterial.CHAIN, 1, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.FEET, ArmorMaterial.IRON, 2, 0);
      GirlArmorHandler.a.setArmorValues(EntityEquipmentSlot.FEET, ArmorMaterial.DIAMOND, 3, 3);
   }

   @SubscribeEvent
   public void onLivingDamage(LivingDamageEvent livingDamageEvent) {
      if (!(livingDamageEvent.getEntity() instanceof NpcGirlEntity)) {
         return;
      }

      NpcGirlEntity npcGirlEntity = (NpcGirlEntity)livingDamageEvent.getEntity();
      ItemStack[] itemStackArray = new ItemStack[]{
         npcGirlEntity.equipmentInventory.getStackInSlot(2),
         npcGirlEntity.equipmentInventory.getStackInSlot(3),
         npcGirlEntity.equipmentInventory.getStackInSlot(4),
         npcGirlEntity.equipmentInventory.getStackInSlot(5)
      };
      ArrayList<ItemArmor> list2 = new ArrayList<ItemArmor>();
      ArrayList<ItemStack> list22 = new ArrayList<ItemStack>();

      for (ItemStack var9 : itemStackArray) {
         if (var9.getItem() instanceof ItemArmor) {
            list2.add((ItemArmor)var9.getItem());
            list22.add(var9);
         }

      }

      if (list2.size() == 0) {
         return;
      }

      DamageSource damageSource = livingDamageEvent.getSource();
      int i = 0;
      int i9 = 0;
      if (!damageSource.isUnblockable()) {
         for (ItemArmor var10 : list2) {
            i += GirlArmorHandler.a.getArmorPoints(var10.armorType, var10.getArmorMaterial());
            i9 += GirlArmorHandler.a.getArmorToughness(var10.armorType, var10.getArmorMaterial());
         }
      }

      float f = livingDamageEvent.getAmount();
      f *= 1.0F - Math.min(20.0F, Math.max((float)i / 5.0F, (float)i - 4.0F * f / ((float)i9 + 8.0F))) / 25.0F;
      float f5 = 0.0F;

      for (ItemStack var13 : list22) {
         int i10 = EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, var13);
         f -= (float)i10 * 0.04F * f;
         int i11 = EnchantmentHelper.getEnchantmentLevel(Enchantments.THORNS, var13);

         // thorns: 15% chance per level of reflecting 1..5 damage back at the attacker
         float f7 = ModConstants.RANDOM.nextFloat() < 0.15F * (float)i11 ? ModConstants.RANDOM.nextFloat() * 4.0F + 1.0F : 0.0F;
         f5 = f5 + f7;
         f5 = Math.min(4.0F, f5);
         if (damageSource.isFireDamage()) {
            int i12 = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_PROTECTION, var13);
            f -= (float)i12 * 0.08F * f;
         }

         if (damageSource.isExplosion()) {
            int i13 = EnchantmentHelper.getEnchantmentLevel(Enchantments.BLAST_PROTECTION, var13);
            f -= (float)i13 * 0.08F * f;
         }

         if (damageSource.damageType.equals("fall")) {
            int i14 = EnchantmentHelper.getEnchantmentLevel(Enchantments.FEATHER_FALLING, var13);
            f -= (float)i14 * 0.12F * f;
         }

         if (damageSource.isProjectile()) {
            int i15 = EnchantmentHelper.getEnchantmentLevel(Enchantments.PROJECTILE_PROTECTION, var13);
            f -= (float)i15 * 0.08F * f;
         }
      }

      if (f5 > 0.0F && damageSource instanceof EntityDamageSource) {
         EntityDamageSource entityDamageSource = (EntityDamageSource)damageSource;

         if (entityDamageSource.getTrueSource() != null) {
            entityDamageSource.getTrueSource().attackEntityFrom(DamageSource.causeThornsDamage(npcGirlEntity), f5);
         }
      }

      livingDamageEvent.setAmount(f);
   }

   static class a {
      public static HashMap<String, Integer[]> armorValues = new HashMap<>();

      public static int getArmorPoints(EntityEquipmentSlot entityEquipmentSlot, ArmorMaterial armorMaterial) {
         try {
            return armorValues.get(entityEquipmentSlot.toString() + armorMaterial.toString())[0];
         } catch (NullPointerException nullPointerException) {
            return 3;
         }
      }

      public static int getArmorToughness(EntityEquipmentSlot entityEquipmentSlot, ArmorMaterial armorMaterial) {
         try {
            return armorValues.get(entityEquipmentSlot.toString() + armorMaterial.toString())[1];
         } catch (NullPointerException nullPointerException) {
            return 0;
         }
      }

      public static void setArmorValues(EntityEquipmentSlot entityEquipmentSlot, ArmorMaterial armorMaterial, int i, int i3) {
         armorValues.put(entityEquipmentSlot.toString() + armorMaterial.toString(), new Integer[]{i, i3});
      }
   }
}
