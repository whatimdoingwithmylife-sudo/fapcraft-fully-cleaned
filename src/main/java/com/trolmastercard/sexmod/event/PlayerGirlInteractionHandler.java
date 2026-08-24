package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerAllieEntity;
import com.trolmastercard.sexmod.entity.PlayerBeeEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerSlimeEntity;
import com.trolmastercard.sexmod.entity.SexAction;
import com.trolmastercard.sexmod.util.WorldUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayer.SleepResult;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent;
import net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.world.GetCollisionBoxesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PlayerGirlInteractionHandler {
   static final int STRIP_BUTTON_ID = 284453;

   @SubscribeEvent
   public void onPlayerSleepInBed(PlayerSleepInBedEvent playerSleepInBedEvent) {
      EntityPlayer player = playerSleepInBedEvent.getEntityPlayer();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(player);

      if (playerGirlEntity == null) {
         return;
      }

      if (!player.isSneaking()) {
         return;
      }

      playerSleepInBedEvent.setResult(SleepResult.OTHER_PROBLEM);
   }

   @SubscribeEvent
   public void onGetCollisionBoxes(GetCollisionBoxesEvent getCollisionBoxesEvent) {
   }

   @SubscribeEvent
   public void onRightClickBlockBed(RightClickBlock rightClickBlock) {
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(rightClickBlock.getEntityPlayer().getPersistentID());
      BlockPos blockPos = rightClickBlock.getPos();
      World world2 = rightClickBlock.getEntityPlayer().world;
      EntityPlayer player = rightClickBlock.getEntityPlayer();

      if (playerGirlEntity == null) {
         return;
      }

      if (!playerGirlEntity.canStartBedSex()) {
         return;
      }

      if (!WorldUtil.isBed(world2, blockPos, rightClickBlock.getHitVec(), rightClickBlock.getFace(), player)) {
         return;
      }

      if (playerGirlEntity.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS)) {
         rightClickBlock.setCanceled(true);
         return;
      }

      if (!player.isSneaking()) {
         return;
      }

      ArrayList<BlockPos> list2 = new ArrayList<BlockPos>();

      if (world2.getBlockState(blockPos.north()).getBlock() == Blocks.AIR) {
         list2.add(blockPos.north());
      }

      if (world2.getBlockState(blockPos.east()).getBlock() == Blocks.AIR) {
         list2.add(blockPos.east());
      }

      if (world2.getBlockState(blockPos.south()).getBlock() == Blocks.AIR) {
         list2.add(blockPos.south());
      }

      if (world2.getBlockState(blockPos.west()).getBlock() == Blocks.AIR) {
         list2.add(blockPos.west());
      }

      BlockPos blockPos2 = null;

      for (BlockPos var9 : list2) {
         if (blockPos2 == null) {
            blockPos2 = var9;
         } else {
            Vec3d vec3d = player.getPositionVector();
            double d = this.distance((double)var9.getX(), (double)var9.getY(), (double)var9.getZ(), vec3d.x, vec3d.y, vec3d.z);
            double d3 = this.distance((double)blockPos2.getX(), (double)blockPos2.getY(), (double)blockPos2.getZ(), vec3d.x, vec3d.y, vec3d.z);
            if (d < d3) {
               blockPos2 = var9;
            }
         }
      }

      if (blockPos2 == null) {
         player.sendMessage(new TextComponentString("Bed is obscured"));
         return;
      }

      player.setPosition((double)blockPos2.getX() + 0.5, (double)blockPos2.getY(), (double)blockPos2.getZ() + 0.5);
      if (blockPos.north().equals(blockPos2)) {
         player.rotationYaw = 0.0F;
      }

      if (blockPos.east().equals(blockPos2)) {
         player.rotationYaw = 90.0F;
      }

      if (blockPos.south().equals(blockPos2)) {
         player.rotationYaw = 180.0F;
      }

      if (blockPos.west().equals(blockPos2)) {
         player.rotationYaw = -90.0F;
      }

      if (rightClickBlock.getWorld().isRemote) {
         AnimationInputLock.setInputEnabled(false);
         playerGirlEntity.onBedRightClickClient();
         return;
      }

      playerGirlEntity.setTargetPosition(new Vec3d((double)blockPos2.getX() + 0.5, (double)((float)blockPos2.getY() + 0.0F), (double)blockPos2.getZ() + 0.5));
      playerGirlEntity.setSyncedYaw(player.rotationYaw);
      playerGirlEntity.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, true);
      playerGirlEntity.onBedSexStart();
   }

   double distance(double d, double d10, double d11, double d12, double d13, double d14) {
      double d15 = d - d12;
      double d16 = d10 - d13;
      double d17 = d11 - d14;
      return Math.sqrt(d15 * d15 + d16 * d16 + d17 * d17);
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerRespawnEvent playerRespawnEvent) {
      EntityPlayer player2 = playerRespawnEvent.player;

      if (player2 == null) {
         return;
      }

      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuidServer(player2.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      Vec3d vec3d = player2.getPositionVector();
      playerGirlEntity.dimension = player2.dimension;
      playerGirlEntity.setPositionAndUpdate(vec3d.x, vec3d.y, vec3d.z);
      playerGirlEntity.updateAITasks();
      System.out.println(player2.world.isAreaLoaded(playerGirlEntity.getPosition(), 2));
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onEntityInteractWithGirl(EntityInteract entityInteract) {
      if (!(entityInteract.getTarget() instanceof EntityPlayer)) {
         return;
      }

      if (entityInteract.getEntityPlayer().isSneaking()) {
         return;
      }

      if (!entityInteract.getEntityPlayer().getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID())) {
         return;
      }

      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(playerSp.getPersistentID());
      EntityPlayer player2 = (EntityPlayer)entityInteract.getTarget();
      PlayerGirlEntity playerGirlEntity2 = PlayerGirlEntity.getGirlByOwner(player2);

      if (playerGirlEntity2 == null) {
         return;
      }

      if (playerGirlEntity != null) {
         playerSp.sendStatusMessage(new TextComponentString("no lesbo yet owo"), true);
         return;
      }

      if (!playerGirlEntity2.canBeInteractedWith()) {
         return;
      }

      if (playerGirlEntity2.canInteractWithPlayers()) {
         playerGirlEntity2.onPlayerInteract(Minecraft.getMinecraft().player);
      }

   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onEntityInteractAsGirl(EntityInteract entityInteract) {
      if (!(entityInteract.getTarget() instanceof EntityPlayer)) {
         return;
      }

      if (!entityInteract.getEntityPlayer().getPersistentID().equals(Minecraft.getMinecraft().player.getPersistentID())) {
         return;
      }

      EntityPlayerSP playerSp = Minecraft.getMinecraft().player;
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(playerSp.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      EntityPlayer player2 = (EntityPlayer)entityInteract.getTarget();
      PlayerGirlEntity playerGirlEntity2 = PlayerGirlEntity.getGirlByOwnerUuid(player2.getPersistentID());

      if (playerGirlEntity2 != null) {
         player2.sendStatusMessage(new TextComponentString("no lesbo yet owo"), true);
         return;
      }

      if (playerGirlEntity.canInteractWithPlayers()) {
         playerGirlEntity.sendPromptToOwner = false;
         playerGirlEntity.onPlayerInteract(player2);
      }

   }

   @SubscribeEvent
   public void onRightClickBlockSlime(RightClickBlock rightClickBlock) {
      EntityPlayer player = rightClickBlock.getEntityPlayer();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(player);
      if (playerGirlEntity == null) {
         return;
      }
      if (!(playerGirlEntity instanceof PlayerSlimeEntity)) {
         return;
      }
      if (!player.isSneaking()) {
         return;
      }
      if (!player.getHeldItemMainhand().equals(ItemStack.EMPTY)) {
         return;
      }
      if (playerGirlEntity.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS)) {
         return;
      }
      if (player.rotationPitch < 20.0F) {
         return;
      }
      Vec3d hitVec = rightClickBlock.getHitVec();
      if (hitVec == null) {
         return;
      }
      Vec3d targetPos = new Vec3d(hitVec.x, Math.floor(hitVec.y) + 0.0, hitVec.z);
      if (hitVec.distanceTo(player.getPositionVector()) > 3.0) {
         return;
      }
      player.setPosition(targetPos.x, Math.floor(hitVec.y), targetPos.z);
      playerGirlEntity.setTargetPosition(targetPos);
      playerGirlEntity.setSyncedYaw(player.rotationYaw);
      playerGirlEntity.getDataManager().set(GirlEntity.SHOULD_BE_AT_TARGET_POS, true);
      playerGirlEntity.getDataManager().set(GirlEntity.CURRENT_MODEL, 0);
      playerGirlEntity.setCurrentAction(SexAction.STARTDOGGY);
      if (rightClickBlock.getWorld().isRemote && Minecraft.getMinecraft().player.getPersistentID().equals(player.getPersistentID())) {
         AnimationInputLock.setInputEnabled(false);
      }
   }

   @SubscribeEvent
   public void onLivingHurt(LivingHurtEvent livingHurtEvent) {
      if (!(livingHurtEvent.getEntityLiving() instanceof EntityPlayer)) {
         return;
      }

      if (livingHurtEvent.getSource() != DamageSource.FALL) {
         return;
      }

      EntityPlayer entityPlayer = (EntityPlayer)livingHurtEvent.getEntityLiving();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(entityPlayer);
      if (playerGirlEntity == null) {
         return;
      }

      if (playerGirlEntity instanceof PlayerAllieEntity || playerGirlEntity instanceof PlayerBeeEntity) {
         livingHurtEvent.setCanceled(true);
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onGuiInit(InitGuiEvent initGuiEvent) {
      GuiScreen guiScreen = initGuiEvent.getGui();
      if (!(guiScreen instanceof GuiInventory) && !(guiScreen instanceof GuiContainerCreative)) {
         return;
      }
      EntityPlayerSP player = Minecraft.getMinecraft().player;
      if (player == null) {
         return;
      }
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwner(player);
      if (playerGirlEntity == null) {
         return;
      }
      if (playerGirlEntity.isStripDisabled()) {
         return;
      }
      List<GuiButton> buttonList = initGuiEvent.getButtonList();
      String buttonText = I18n.format(playerGirlEntity.getCurrentModel() == 0 ? "action.names.dressup" : "action.names.strip", new Object[0]);
      buttonList.add(new GuiButton(STRIP_BUTTON_ID, (int)((double)guiScreen.width * 0.5 - 35.0), (int)((double)guiScreen.height * 0.87), 70, 20, buttonText));
      initGuiEvent.setButtonList(buttonList);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void onGuiActionPerformed(ActionPerformedEvent actionPerformedEvent) {
      GuiScreen guiScreen = actionPerformedEvent.getGui();
      if (!(guiScreen instanceof GuiInventory) && !(guiScreen instanceof GuiContainerCreative)) {
         return;
      }
      if (actionPerformedEvent.getButton().id != STRIP_BUTTON_ID) {
         return;
      }
      Minecraft minecraft = Minecraft.getMinecraft();
      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());
      if (playerGirlEntity == null) {
         return;
      }
      if (playerGirlEntity.isStripDisabled()) {
         return;
      }
      if (playerGirlEntity.getPartnerUuid() != null) {
         return;
      }
      if (playerGirlEntity.getCurrentAction() != SexAction.NULL) {
         return;
      }
      minecraft.gameSettings.thirdPersonView = 2;
      minecraft.entityRenderer.loadEntityShader(null);
      playerGirlEntity.setCurrentAction(SexAction.STRIP);
      AnimationInputLock.setInputEnabled(false);
      minecraft.player.closeScreen();
   }

   @SubscribeEvent
   public void onLivingDamage(LivingDamageEvent livingDamageEvent) {
      if (livingDamageEvent.getSource() != DamageSource.FALL) {
         return;
      }

      EntityLivingBase livingBase = livingDamageEvent.getEntityLiving();

      if (!(livingBase instanceof EntityPlayer)) {
         return;
      }

      PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(livingBase.getPersistentID());

      if (playerGirlEntity == null) {
         return;
      }

      if (playerGirlEntity instanceof PlayerSlimeEntity) {
         livingDamageEvent.setResult(Result.DENY);
         livingDamageEvent.setAmount(0.0F);
         livingDamageEvent.setCanceled(true);
      }

   }

}
