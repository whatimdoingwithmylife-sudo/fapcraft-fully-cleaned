package com.trolmastercard.sexmod.entity;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import java.util.List;
import com.trolmastercard.sexmod.ModConstants;
import net.minecraft.util.EnumParticleTypes;

public class KoboldEggEntity extends EntityLivingBase implements IAnimatable {
   static final int HATCH_TIME_TICKS = 12000;
   private final AnimationFactory animationFactory = new AnimationFactory(this);
   public UUID tribeId = null;
   static AnimationController<KoboldEggEntity> animationController;
   public static final DataParameter<String> EGG_COLOR = EntityDataManager.createKey(KoboldEggEntity.class, DataSerializers.STRING)
      .getSerializer()
      .createKey(115);
   public static final DataParameter<Integer> EGG_AGE = EntityDataManager.createKey(KoboldEggEntity.class, DataSerializers.VARINT)
      .getSerializer()
      .createKey(116);

   public KoboldEggEntity(World world) {
      super(world);
      this.setSize(0.5F, 0.5F);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataManager.register(EGG_COLOR, KoboldEntity.DEFAULT_COLOR.toString());
      this.dataManager.register(EGG_AGE, 0);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      int i = this.dataManager.get(EGG_AGE);

      if (i >= 12000) {
         this.hatch();
      }

      if (!this.world.isRemote) {
         this.dataManager.set(EGG_AGE, i + 1);
      }

   }

   public boolean canTrample(World world, Block block, BlockPos blockPos, float f) {
      return false;
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      boolean flag = super.attackEntityFrom(damageSource, f);

      if (!flag) {
         return false;
      }

      this.setDead();
      return true;
   }

   void hatch() {
      for (int n = 0; n < 30; ++n) {
         int i5 = ModConstants.RANDOM.nextBoolean() ? 1 : -1;
         float f = (float)i5 * ModConstants.RANDOM.nextFloat();
         int i4 = ModConstants.RANDOM.nextBoolean() ? 1 : -1;
         float f2 = (float)i4 * ModConstants.RANDOM.nextFloat();
         int i = ModConstants.RANDOM.nextBoolean() ? 1 : -1;
         float f3 = (float)i * ModConstants.RANDOM.nextFloat();
         this.world.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, 0.5 + this.posX, 0.5 + this.posY, 0.5 + this.posZ, (double)f, (double)f2, (double)f3, new int[0]);
      }

      if (this.world.isRemote) {
         return;
      }

        if (this.tribeId == null) {
            this.tribeId = UUID.randomUUID();
        }

       KoboldEntity koboldEntity = KoboldEntity.create(this.world, this.tribeId);
       TribeManager.addMember(this.tribeId, koboldEntity);
       UUID uUID = TribeManager.getOwningPlayerId(this.tribeId);
        if (uUID != null) {
            koboldEntity.getDataManager().set(GirlEntity.MASTER, uUID.toString());
        }

       List<KoboldEntity> list = TribeManager.getMembers(this.tribeId);
       String string = null;
       for (KoboldEntity koboldEntity2 : list) {
           String string2 = koboldEntity2.getDataManager().get(KoboldEntity.TRIBE_NAME);
           if (!"".equals(string2)) {
               string = string2;
               break;
           }
       }
        if (string != null) {
            koboldEntity.getDataManager().set(KoboldEntity.TRIBE_NAME, string);
        }

       koboldEntity.setPosition(0.5 + this.posX, this.posY, 0.5 + this.posZ);
       this.world.spawnEntity(koboldEntity);
       this.notifyOwnerOfHatch(koboldEntity);
       this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 0.5f, 1.0f);
       this.world.removeEntity(this);
   }

   void notifyOwnerOfHatch(KoboldEntity koboldEntity) {
      EntityPlayer player = koboldEntity.getMasterPlayer();

      if (player == null) {
         return;
      }

      EntityPlayerMP playerMp = (EntityPlayerMP)player;
      EyeAndKoboldColor eyeAndKoboldColor = TribeManager.getTribeColor(this.tribeId);
      player.sendMessage(
         new TextComponentString(
            String.format(
               "%s%s %shas become a %snew tribe member%s!",
               eyeAndKoboldColor.getTextColor(),
               koboldEntity.getCharacterName(),
               TextFormatting.WHITE,
               TextFormatting.RED,
               TextFormatting.WHITE
            )
         )
      );
      playerMp.connection
         .sendPacket(new SPacketSoundEffect(SoundEvents.ENTITY_ARROW_HIT_PLAYER, SoundCategory.NEUTRAL, player.posX, player.posY, player.posZ, 1.0F, 1.0F));
      playerMp.connection
         .sendPacket(new SPacketSoundEffect(SoundEvents.ENTITY_FIREWORK_TWINKLE_FAR, SoundCategory.NEUTRAL, player.posX, player.posY, player.posZ, 1.0F, 1.0F));
   }

   @Override
   public void registerControllers(AnimationData animationData) {
      animationController = new AnimationController<>(this, "controller", 5.0F, this::animationPredicate);
      animationData.addAnimationController(animationController);
   }

   @Override
   public AnimationFactory getFactory() {
      return this.animationFactory;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      if (this.tribeId != null) {
         nbt.setString("tribeID", this.tribeId.toString());
      }

      nbt.setString("egg_color", this.dataManager.get(EGG_COLOR));
      nbt.setInteger("eggAge", this.dataManager.get(EGG_AGE));
      super.writeEntityToNBT(nbt);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      String string = nbt.getString("tribeID");

      if (!"".equals(string)) {
         this.tribeId = UUID.fromString(string);
      }

      this.dataManager.set(EGG_COLOR, nbt.getString("egg_color"));
      this.dataManager.set(EGG_AGE, nbt.getInteger("eggAge"));
   }

   protected <E extends IAnimatable> PlayState animationPredicate(AnimationEvent<E> animationEvent) {
      int i = this.dataManager.get(EGG_AGE);

      if (12000 - i < 20) {
         animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.model.hatch", true));
         return PlayState.CONTINUE;
      }

      float f = (float)i / 12000.0F;

      if ((double)f > 0.98) {
         animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.model.veryfast", true));
         return PlayState.CONTINUE;
      }

      if ((double)f > 0.85) {
         animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.model.fast", true));
         return PlayState.CONTINUE;
      }

      if ((double)f > 0.75) {
         animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.model.medium", true));
         return PlayState.CONTINUE;
      }

      if ((double)f > 0.5) {
         animationEvent.getController().setAnimation(new AnimationBuilder().addAnimation("animation.model.slow", true));
         return PlayState.CONTINUE;
      }

      return PlayState.CONTINUE;
   }

   @Override
   public Iterable<ItemStack> getArmorInventoryList() {
      return new ArrayList<>();
   }

   @Override
   public ItemStack getItemStackFromSlot(EntityEquipmentSlot entityEquipmentSlot) {
      return ItemStack.EMPTY;
   }

   @Override
   public void setItemStackToSlot(EntityEquipmentSlot entityEquipmentSlot, ItemStack itemStack) {
   }

   @Override
   public EnumHandSide getPrimaryHand() {
      return EnumHandSide.LEFT;
   }

}
