package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UploadInventoryToServerPacket;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class GirlStorageChestScreen extends GuiContainer {
   private static final ResourceLocation GUI_TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
   private final IInventory playerInventory;
   private final IInventory chestInventory;
   private final int chestRows;
   UUID sessionId;
   GirlEntity girl;
   UUID playerUuid;

   public GirlStorageChestScreen(EntityPlayer player, GirlEntity girl2, UUID uuid) {
      super(new GirlStorageChestContainer(player.inventory, (IInventory)girl2, player, uuid));
      this.sessionId = uuid;
      this.girl = girl2;
      this.playerUuid = player.getPersistentID();
      this.playerInventory = player.inventory;
      this.chestInventory = (IInventory)girl2;
      this.allowUserInput = false;
      this.chestRows = ((IInventory)girl2).getSizeInventory() / 9;
      this.ySize = 114 + this.chestRows * 18;
   }

   @Override
   public void drawScreen(int i, int i3, float f) {
      this.drawDefaultBackground();
      super.drawScreen(i, i3, f);
      this.renderHoveredToolTip(i, i3);
   }

   @Override
   protected void drawGuiContainerForegroundLayer(int i, int i3) {
      this.fontRenderer.drawString(this.girl.getCharacterName(), 8, 6, 4210752);
      this.fontRenderer.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 4210752);
   }

   @Override
   protected void drawGuiContainerBackgroundLayer(float f, int i, int i5) {
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(GUI_TEXTURE);
      int i6 = (this.width - this.xSize) / 2;
      int i7 = (this.height - this.ySize) / 2;
      this.drawTexturedModalRect(i6, i7, 0, 0, this.xSize, this.chestRows * 18 + 17);
      this.drawTexturedModalRect(i6, i7 + this.chestRows * 18 + 17, 0, 126, this.xSize, 96);
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();

      // BUGFIX (R-a): was iterating GirlEquipmentContainer.OPEN_CONTAINERS (copy-paste from GirlEquipmentScreen); on close, chest contents packet was never sent / sent with wrong slot layout.
      for (GirlStorageChestContainer var2 : GirlStorageChestContainer.OPEN_CONTAINERS) {
         if (var2.sessionId.equals(this.sessionId)) {
            ItemStack[] itemStackArray = new ItemStack[63];
            Minecraft.getMinecraft().player.inventory.mainInventory.toArray(itemStackArray);

            for (int i = 0; i < 27; i++) {
               itemStackArray[i + 36] = var2.getSlot(i).getStack();
            }

            ModNetwork.network.sendToServer(new UploadInventoryToServerPacket(this.girl.getGirlUuid(), this.playerUuid, itemStackArray));
         }
      }
   }

}
