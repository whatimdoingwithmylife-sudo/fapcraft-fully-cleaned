package com.trolmastercard.sexmod.event;

import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.PlayerSPPushOutOfBlocksEvent;
import net.minecraftforge.event.world.BlockEvent.BreakEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BedBreakProtectionHandler {
   static final int BED_PROTECTION_RADIUS = 3;

   @SubscribeEvent
   public void onBlockBreak(BreakEvent breakEvent) {
      Block block = breakEvent.getState().getBlock();

      if (block != Blocks.BED) {
         return;
      }

      BlockPos blockPos = breakEvent.getPos();
      AxisAlignedBB boundingBox = new AxisAlignedBB(
         (double)(blockPos.getX() - 3),
         (double)(blockPos.getY() - 3),
         (double)(blockPos.getZ() - 3),
         (double)(blockPos.getX() + 3),
         (double)(blockPos.getY() + 3),
         (double)(blockPos.getZ() + 3)
      );
      List<GirlEntity> list = breakEvent.getWorld().getEntitiesWithinAABB(GirlEntity.class, boundingBox);
      boolean flag = false;

      for (GirlEntity var8 : list) {
         if (var8.isDead || !var8.getDataManager().get(GirlEntity.SHOULD_BE_AT_TARGET_POS)) {
            continue;
         }

         flag = true;
         break;
      }

      if (!flag) {
         return;
      }

      breakEvent.getPlayer()
         .sendStatusMessage(new TextComponentString("this bed is currently used by a girl.. pls don't disturb okay? ... you are kinda mean rn"), true);
      breakEvent.setCanceled(true);
   }

   @SubscribeEvent
   @SideOnly(Side.CLIENT)
   public void onPushOutOfBlocks(PlayerSPPushOutOfBlocksEvent playerSPPushOutOfBlocksEvent) {
      if (GirlEntity.findGirlForPlayer(playerSPPushOutOfBlocksEvent.getEntityPlayer()) != null) {
         playerSPPushOutOfBlocksEvent.setCanceled(true);
      }

   }

}
