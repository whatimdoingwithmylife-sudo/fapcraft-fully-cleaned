package com.trolmastercard.sexmod.network;

import com.trolmastercard.sexmod.client.gui.GenderswapCharacterSelectScreen;
import com.trolmastercard.sexmod.entity.CharacterType;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
public class OpenGirlSelectionGuiPacket implements IMessage {
   boolean isValid = false;
   EntityPlayer player;
   HashMap<CharacterType, String> girlSpecificData = new HashMap<>();

   public OpenGirlSelectionGuiPacket() {
   }

   public OpenGirlSelectionGuiPacket(EntityPlayer player2) {
      this.player = player2;
   }

   public void fromBytes(ByteBuf byteBuf) {
      int i = byteBuf.readInt();
      int i2 = 0;

      while (i2 < i) {
         this.girlSpecificData.put(CharacterType.valueOf(ByteBufUtils.readUTF8String(byteBuf)), ByteBufUtils.readUTF8String(byteBuf));
         i2++;
      }

      this.isValid = true;
   }

   public void toBytes(ByteBuf byteBuf) {
      for (CharacterType var5 : CharacterType.values()) {
         if (!var5.hasSpecifics) {
            continue;
         }

         String string = this.player.getEntityData().getString("sexmod:GirlSpecific" + var5);

         if (!"".equals(string)) {
            this.girlSpecificData.put(var5, string);
         }
      }

      byteBuf.writeInt(this.girlSpecificData.size());

      for (Entry<CharacterType, String> var10 : this.girlSpecificData.entrySet()) {
         ByteBufUtils.writeUTF8String(byteBuf, var10.getKey().toString());
         ByteBufUtils.writeUTF8String(byteBuf, var10.getValue());
      }
   }

   public static class Handler implements IMessageHandler<OpenGirlSelectionGuiPacket, IMessage> {
      public IMessage onMessage(OpenGirlSelectionGuiPacket openGirlSelectionGuiPacket, MessageContext messageContext) {
         if (openGirlSelectionGuiPacket.isValid && messageContext.side == Side.CLIENT) {
            this.openSelectionGui(openGirlSelectionGuiPacket.girlSpecificData);
         }
         return null;
      }

      @SideOnly(Side.CLIENT)
      public void openSelectionGui(HashMap<CharacterType, String> girlSpecificData) {
         Minecraft minecraft = Minecraft.getMinecraft();
         minecraft.addScheduledTask(() -> minecraft.displayGuiScreen(new GenderswapCharacterSelectScreen(girlSpecificData)));
      }

   }
}
