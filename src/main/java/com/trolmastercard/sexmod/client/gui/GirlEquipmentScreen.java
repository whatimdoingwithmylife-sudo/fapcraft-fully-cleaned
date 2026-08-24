package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UploadInventoryToServerPacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class GirlEquipmentScreen extends GuiContainer {
   static final ResourceLocation GUI_TEXTURE = new ResourceLocation("sexmod", "textures/gui/girlinventory.png");
   UUID sessionId;
   GirlEntity girl;
   UUID playerUuid;

   public GirlEquipmentScreen(GirlEntity girl2, InventoryPlayer inventoryPlayer, UUID uuid) {
      super(new GirlEquipmentContainer(girl2, inventoryPlayer, uuid));
      this.sessionId = uuid;
      this.girl = girl2;
      this.playerUuid = inventoryPlayer.player.getPersistentID();
   }

   @Override
   public void drawScreen(int i, int i3, float f) {
      this.drawDefaultBackground();
      super.drawScreen(i, i3, f);
      this.renderHoveredToolTip(i, i3);
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();

      for (GirlEquipmentContainer var2 : GirlEquipmentContainer.OPEN_CONTAINERS) {
         if (var2.sessionId.equals(this.sessionId)) {
            ItemStack[] itemStackArray = new ItemStack[42];
            Minecraft.getMinecraft().player.inventory.mainInventory.toArray(itemStackArray);
            itemStackArray[36] = var2.getSlot(0).getStack();
            itemStackArray[37] = var2.getSlot(1).getStack();
            itemStackArray[38] = var2.getSlot(2).getStack();
            itemStackArray[39] = var2.getSlot(3).getStack();
            itemStackArray[40] = var2.getSlot(4).getStack();
            itemStackArray[41] = var2.getSlot(5).getStack();
            ModNetwork.network.sendToServer(new UploadInventoryToServerPacket(this.girl.getGirlUuid(), this.playerUuid, itemStackArray));
         }
      }
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float f, int i, int i3) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.renderEngine.bindTexture(GUI_TEXTURE);
      this.drawTexturedModalRect(this.width / 2 - 88, this.height / 2 - 7 - 24, 33, 16, 176, 114);
   }
}
