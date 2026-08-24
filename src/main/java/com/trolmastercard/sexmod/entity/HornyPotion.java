package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.entity.ai.VillagerBreedAI;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.OpenGirlSelectionGuiPacket;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.potion.PotionType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.PlayerTickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class HornyPotion extends Potion {
   public static final Potion HORNY_POTION = new HornyPotion("horny potion", false, 16736968, 0, 0);
   public static final PotionType HORNY_POTION_TYPE = (PotionType)new PotionType(
         "horny_potion", new PotionEffect(HORNY_POTION, 3600), new PotionEffect(MobEffects.NAUSEA, 200, 1)
      )
      .setRegistryName("horny_potion");

   public HornyPotion() {
      super(false, 0);
   }

   public HornyPotion(String string, boolean flag, int i, int i4, int i5) {
      super(flag, i);
      this.setPotionName(string);
      this.setIconIndex(i4, i5);
      this.setRegistryName(new ResourceLocation("sexmod:" + string));
   }

   public static void registerPotion() {
      ForgeRegistries.POTIONS.register(HORNY_POTION);
      ForgeRegistries.POTION_TYPES.register(HORNY_POTION_TYPE);
      PotionHelper.addMix(PotionTypes.MUNDANE, Item.getItemFromBlock(Blocks.RED_FLOWER), HORNY_POTION_TYPE);
   }

   @SubscribeEvent
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      EntityPlayer player2 = playerTickEvent.player;
      PotionEffect potionEffect = player2.getActivePotionEffect(HORNY_POTION);

      if (player2.world.isRemote) {
         return;
      }

      if (potionEffect == null) {
         return;
      }

      if (potionEffect.getDuration() > 3500) {
         return;
      }

      player2.removePotionEffect(HORNY_POTION);
      ModNetwork.network.sendTo(new OpenGirlSelectionGuiPacket(player2), (EntityPlayerMP)player2);
   }

   @SubscribeEvent
   public void onLivingUpdate(LivingUpdateEvent livingUpdateEvent) {
      if (livingUpdateEvent.getEntity() instanceof EntityVillager) {
         EntityVillager entityVillager = (EntityVillager)livingUpdateEvent.getEntity();
         if (entityVillager.isPotionActive(HORNY_POTION)) {
            entityVillager.tasks.addTask(2, new VillagerBreedAI(entityVillager));
            entityVillager.removePotionEffect(HORNY_POTION);
         }
      }
      if (!(livingUpdateEvent.getEntity() instanceof EntityAnimal)) {
         return;
      }
      EntityAnimal entityAnimal = (EntityAnimal)livingUpdateEvent.getEntity();
      if (!entityAnimal.isPotionActive(HORNY_POTION)) {
         return;
      }
      if (entityAnimal.getGrowingAge() >= 0) {
         entityAnimal.setGrowingAge(0);
         entityAnimal.resetInLove();
         entityAnimal.setInLove(entityAnimal.world.getClosestPlayerToEntity(entityAnimal, 30.0));
      }
      entityAnimal.removePotionEffect(HORNY_POTION);
   }

}
