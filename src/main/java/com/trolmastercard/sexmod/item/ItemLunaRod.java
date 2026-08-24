package com.trolmastercard.sexmod.item;

import com.trolmastercard.sexmod.entity.LunaEntity;
import com.trolmastercard.sexmod.entity.LunaHookEntity;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemLunaRod extends ItemFishingRod {
   public static final ItemLunaRod INSTANCE = new ItemLunaRod();

   public ItemLunaRod() {
      this.setMaxDamage(64);
      this.setMaxStackSize(1);
      this.addPropertyOverride(new ResourceLocation("cast"), new IItemPropertyGetter() {
         @SideOnly(Side.CLIENT)
         @Override
         public float apply(ItemStack itemStack, @Nullable World world, @Nullable EntityLivingBase livingBase) {
            try {
               if (livingBase == null) {
                  return 0.0F;
               }
            } catch (RuntimeException runtimeException) {
               throw a(runtimeException);
            }

            try {
               if (!(livingBase instanceof LunaEntity)) {
                  return 0.0F;
               }
            } catch (RuntimeException runtimeException2) {
               throw a(runtimeException2);
            }

            try {
               if (livingBase.getDataManager().get(LunaEntity.FISHING)) {
                  return 1.0F;
               }
            } catch (RuntimeException runtimeException3) {
               throw a(runtimeException3);
            }

            return 0.0F;
         }

         private RuntimeException a(RuntimeException runtimeException4) {
            return runtimeException4;
         }
      });
   }

   public static void init() {
      INSTANCE.setRegistryName("sexmod", "luna_rod");
      INSTANCE.setTranslationKey("luna_rod");
      MinecraftForge.EVENT_BUS.register(ItemLunaRod.class);
   }

   @SubscribeEvent
   public static void registerItems(Register register2) {
      // The dev mappings type Item/Block only as *raw* IForgeRegistryEntry, so Register<Item> no longer
      // compiles; the raw parameter loses Forge's generic event filter, so re-check the registry type
      // to only react to the item-registry event (equivalent to the original Register<Item> handler).
      if (register2.getRegistry().getRegistrySuperType() != Item.class) {
         return;
      }
      register2.getRegistry().register(INSTANCE);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public static void registerModels(ModelRegistryEvent modelRegistryEvent) {
      ModelLoader.setCustomModelResourceLocation(INSTANCE, 0, new ModelResourceLocation("fishing_rod"));
   }

   public ActionResult<ItemStack> castOrRetrieveHook(World world, LunaEntity lunaEntity, EnumHand hand) {
      ItemStack itemStack = lunaEntity.getHeldItem(hand);
      if (lunaEntity.fishHook != null) {
         int i = lunaEntity.fishHook.getRodDamage();
         itemStack.damageItem(i, lunaEntity);
         lunaEntity.swingArm(hand);
         world.playSound(
            (EntityPlayer)null,
            lunaEntity.posX,
            lunaEntity.posY,
            lunaEntity.posZ,
            SoundEvents.ENTITY_BOBBER_RETRIEVE,
            SoundCategory.NEUTRAL,
            1.0F,
            0.4F / (itemRand.nextFloat() * 0.4F + 0.8F)
         );
      } else {
         world.playSound(
            (EntityPlayer)null,
            lunaEntity.posX,
            lunaEntity.posY,
            lunaEntity.posZ,
            SoundEvents.ENTITY_BOBBER_THROW,
            SoundCategory.NEUTRAL,
            0.5F,
            0.4F / (itemRand.nextFloat() * 0.4F + 0.8F)
         );
         if (!world.isRemote) {
            LunaHookEntity.currentLuna = lunaEntity;
            double d = lunaEntity.getPositionVector()
               .distanceTo(new Vec3d((double)lunaEntity.fishingSpotPos.getX(), (double)lunaEntity.fishingSpotPos.getY(), (double)lunaEntity.fishingSpotPos.getZ()));
            LunaHookEntity lunaHookEntity = new LunaHookEntity(world, lunaEntity, d * LunaEntity.HOOK_CAST_POWER);
            int i4 = EnchantmentHelper.getFishingSpeedBonus(itemStack);

            if (i4 > 0) {
               lunaHookEntity.setLureSpeed(i4);
            }

            int i5 = EnchantmentHelper.getFishingLuckBonus(itemStack);

            if (i5 > 0) {
               lunaHookEntity.setLuck(i5);
            }

            world.spawnEntity(lunaHookEntity);
         }

         lunaEntity.swingArm(hand);
      }

      return new ActionResult<>(EnumActionResult.SUCCESS, itemStack);
   }

}
