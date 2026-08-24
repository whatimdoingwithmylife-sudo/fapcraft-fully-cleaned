package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.trolmastercard.sexmod.ModConstants;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;

public class MakeRichWishPacket implements IMessage {
   boolean isValid;
   Vec3d pos;

   public MakeRichWishPacket() {
   }

   public MakeRichWishPacket(Vec3d vec3d) {
      this.pos = vec3d;
   }

   public void fromBytes(ByteBuf byteBuf) {
      this.pos = new Vec3d(byteBuf.readDouble(), byteBuf.readDouble(), byteBuf.readDouble());
      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      byteBuf.writeDouble(this.pos.x);
      byteBuf.writeDouble(this.pos.y);
      byteBuf.writeDouble(this.pos.z);
   }

   public static class Handler implements IMessageHandler<MakeRichWishPacket, IMessage> {
      public IMessage onMessage(MakeRichWishPacket makeRichWishPacket, MessageContext messageContext) {
         if (!makeRichWishPacket.isValid || messageContext.side != Side.SERVER) {
            System.out.println("received an invalid message @MakeRichWish :(");
            return null;
         }
         // BUG (suspected): spawn position 'pos' comes from the packet with no ownership/distance validation; any player can spawn valuables at arbitrary coordinates.
         FMLCommonHandler.instance().getMinecraftServerInstance().addScheduledTask(() -> {
               World world = messageContext.getServerHandler().player.world;
               EntityItem entityItem = new EntityItem(world, makeRichWishPacket.pos.x, makeRichWishPacket.pos.y, makeRichWishPacket.pos.z, new ItemStack(Items.DIAMOND, ModConstants.RANDOM.nextInt(2) + 1));
               EntityItem entityItem2 = new EntityItem(world, makeRichWishPacket.pos.x, makeRichWishPacket.pos.y, makeRichWishPacket.pos.z, new ItemStack(Items.EMERALD, ModConstants.RANDOM.nextInt(2) + 1));
               EntityItem entityItem3 = new EntityItem(world, makeRichWishPacket.pos.x, makeRichWishPacket.pos.y, makeRichWishPacket.pos.z, new ItemStack(Items.GOLD_INGOT, ModConstants.RANDOM.nextInt(2) + 1));
               world.spawnEntity(entityItem);
               world.spawnEntity(entityItem2);
               world.spawnEntity(entityItem3);
           });
           return null;
       }

   }
}
