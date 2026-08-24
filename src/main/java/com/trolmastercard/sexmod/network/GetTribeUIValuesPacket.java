package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.EyeAndKoboldColor;
import com.trolmastercard.sexmod.client.gui.KoboldTribeTaskWheelScreen;
import com.trolmastercard.sexmod.entity.KoboldEntity;
import com.trolmastercard.sexmod.entity.RandomizedAppearanceGirlEntity;
import com.trolmastercard.sexmod.entity.tribe.TribeManager;
import com.trolmastercard.sexmod.init.ModNetwork;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.Map.Entry;
import javax.vecmath.Vector4d;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class GetTribeUIValuesPacket implements IMessage {
   boolean isValid = false;
   boolean hasTribe;
   List<Vector4d> memberPositions;

   public GetTribeUIValuesPacket() {
      this.hasTribe = false;
      this.memberPositions = new ArrayList<>();
   }

   public GetTribeUIValuesPacket(boolean flag, List<Vector4d> list) {
      this.hasTribe = flag;
      this.memberPositions = list;
   }

   static GetTribeUIValuesPacket createEmpty() {
      return new GetTribeUIValuesPacket(false, new ArrayList<>());
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.hasTribe = byteBuf.readBoolean();
      int i = byteBuf.readInt();
      int i2 = 0;

      while (i2 < i) {
         this.memberPositions.add(new Vector4d((double)byteBuf.readInt(), (double)byteBuf.readInt(), (double)byteBuf.readInt(), (double)byteBuf.readInt()));
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeBoolean(this.hasTribe);
      byteBuf.writeInt(this.memberPositions.size());

      for (Vector4d var3 : this.memberPositions) {
         byteBuf.writeInt((int)var3.getX());
         byteBuf.writeInt((int)var3.getY());
         byteBuf.writeInt((int)var3.getZ());
         byteBuf.writeInt((int)var3.getW());
      }
   }

   public static class Handler implements IMessageHandler<GetTribeUIValuesPacket, IMessage> {
      public IMessage onMessage(GetTribeUIValuesPacket getTribeUIValuesPacket, MessageContext ctx) {
         if (!getTribeUIValuesPacket.isValid) {
            System.out.println("received an invalid message @GetTribeUIValues :(");
            return null;
         }

         if (ctx.side.isClient()) {
            KoboldTribeTaskWheelScreen.isFollowMode = getTribeUIValuesPacket.hasTribe;
            KoboldEntity.tribeWaypoints = getTribeUIValuesPacket.memberPositions;
            return null;
         }

         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
            UUID uuid2 = TribeManager.getTribeIdForPlayer(ctx.getServerHandler().player.getPersistentID());

            if (uuid2 == null) {
               ModNetwork.network.sendTo(GetTribeUIValuesPacket.createEmpty(), ctx.getServerHandler().player);
               return;
            }

            boolean flag = TribeManager.isFollowing(uuid2);
            EntityPlayerMP playerMp = ctx.getServerHandler().player;
            HashMap<UUID, BlockPos> map = TribeManager.getMemberPositions(uuid2, playerMp.world);
            List<KoboldEntity> list = TribeManager.getMembers(uuid2);
            ArrayList list2 = new ArrayList();
            int i = TribeManager.getTribeColor(uuid2).getWoolMeta();
            HashSet set = new HashSet();

            for (KoboldEntity var10 : list) {
               if (var10.isDead) {
                  continue;
               }

               UUID uuid = var10.getGirlUuid();

               if (set.contains(uuid)) {
                  continue;
               }

               if (var10.editedColorManually) {
                  i = EyeAndKoboldColor.safeValueOf(var10.getDataManager().get(RandomizedAppearanceGirlEntity.BODY_COLOR)).getWoolMeta();
               }

               list2.add(new Vector4d(var10.posX, var10.posY, var10.posZ, (double)i));
               set.add(uuid);
            }

            for (Entry<UUID, BlockPos> var17 : map.entrySet()) {
               if (set.contains(var17.getKey())) {
                  continue;
               }

               BlockPos blockPos = var17.getValue();
               list2.add(new Vector4d((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ(), (double)i));
            }

            ModNetwork.network.sendTo(new GetTribeUIValuesPacket(flag, list2), playerMp);
         });
         return null;
      }

   }
}
