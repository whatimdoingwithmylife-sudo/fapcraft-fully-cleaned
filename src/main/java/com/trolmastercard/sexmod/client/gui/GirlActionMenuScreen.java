package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.GirlEntity;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.Arrays;
import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.RemoveItemsPacket;
import com.trolmastercard.sexmod.init.ModSounds;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class GirlActionMenuScreen extends GuiScreen {
   final GirlEntity girl;
   final EntityPlayer player;
   final String[] extraActionKeys;
   @Nullable
   final ItemStack[] requiredItems;
   static final ResourceLocation GUI_TEXTURE = new ResourceLocation("sexmod", "textures/gui/girlinventory.png");
   EntityDataManager girlDataManager;
   final boolean isMainActionsShown;
   float actionSlideProgress = 0.0F;
   float costSlideProgress = 0.0F;
   String[] mainActionKeys = new String[]{
      "action.names.followme", "action.names.stopfollowme", "action.names.gohome", "action.names.setnewhome", "action.names.equipment"
   };
   int[] actionButtonWidths = new int[]{0, 0, 0, 0, 0};
   int[] actionIconUCoords = new int[]{64, 80, 47, 32, 96};
   int[] actionLabelSpaces = new int[]{4, 4, 5, 5, 4};
   int[] actionButtonMaxWidths = new int[]{50, 90, 50, 80, 60};

   public GirlActionMenuScreen(GirlEntity girl2, EntityPlayer player2) {
      this.girl = girl2;
      this.player = player2;
      this.extraActionKeys = new String[0];
      this.requiredItems = new ItemStack[0];
      this.isMainActionsShown = true;
      this.girlDataManager = girl2.getDataManager();
   }

   public GirlActionMenuScreen(GirlEntity girl2, EntityPlayer player2, String[] stringArray, @Nullable ItemStack[] itemStackArray, boolean flag) {
      this.girl = girl2;
      this.player = player2;
      this.extraActionKeys = stringArray;
      this.requiredItems = itemStackArray;
      this.isMainActionsShown = flag;
      this.girlDataManager = girl2.getDataManager();
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void onGuiClosed() {
      super.onGuiClosed();
      this.girl.onActionMenuOpened();
   }

   @Override
   protected void actionPerformed(GuiButton guiButton) {
      if (guiButton.id < 5 || this.requiredItems == null || this.requiredItems[guiButton.id - 5] == null || this.player.capabilities.isCreativeMode) {
         this.performAction(guiButton);
         return;
      }

      for (ItemStack itemStack : this.player.inventory.mainInventory) {
         if (!itemStack.getItem().equals(this.requiredItems[guiButton.id - 5].getItem()) || itemStack.getCount() < this.requiredItems[guiButton.id - 5].getCount()) continue;

         if (itemStack.getMetadata() != this.requiredItems[guiButton.id - 5].getMetadata()) continue;

         ModNetwork.network.sendToServer((IMessage)new RemoveItemsPacket(this.player.getPersistentID(), this.requiredItems[guiButton.id - 5]));
         this.performAction(guiButton);
         return;
      }

      this.player.sendMessage(new TextComponentString("<" + this.girl.getName() + "> you cannot afford that..."));
      this.girl.playSoundAt(ModSounds.GIRLS_JENNY_SADOH[1]);
   }

   void performAction(GuiButton guiButton) {
      String string;
      if (guiButton.id < 5) {
         string = this.mainActionKeys[guiButton.id];
      } else {
         string = this.extraActionKeys[guiButton.id - 5];
      }

      this.girl.onActionMenuClick(string, this.player.getPersistentID());
      Minecraft.getMinecraft().player.closeScreen();
   }

   @Override
   public void drawScreen(int n, int i, float f) {
       super.drawScreen(n, i, f);
       this.buttonList.clear();
       ScaledResolution scaledResolution = new ScaledResolution(this.mc);
       int i11 = scaledResolution.getScaledWidth();
       int i12 = scaledResolution.getScaledHeight();
        this.actionSlideProgress = Math.min(1.0f, this.actionSlideProgress + this.mc.getTickLength() / 5.0f);
        if (this.actionSlideProgress == 1.0f) {
            this.costSlideProgress = Math.min(1.0f, this.costSlideProgress + this.mc.getTickLength() / 5.0f);
        }

       int i13 = (int)MathUtil.lerp(115.0f, 161.0f, this.costSlideProgress);
       int i14 = (int)MathUtil.lerp(91.0f, 137.0f, this.costSlideProgress);
       int i15 = (int)MathUtil.lerp(-30.0f, 120.0f, this.actionSlideProgress);
       int i16 = 70;
       int i17 = 52;
       int i18 = 68;
       for (int i19 = 5; i19 < this.extraActionKeys.length + 5; i19++) {
           if (this.costSlideProgress > 0.0f && this.requiredItems != null
               && this.requiredItems[i19 - 5] != null && this.requiredItems[i19 - 5].getCount() != 0) {
               this.zLevel = -300.0f;
               this.itemRender.zLevel = -300.0f;
               this.drawHoverText(Arrays.asList(this.requiredItems[i19 - 5].getCount() + "x    "), i11 - i13, i12 - i17, this.fontRenderer);
               this.itemRender.renderItemIntoGUI(this.requiredItems[i19 - 5], i11 - i14, i12 - i18);
               this.zLevel = 0.0f;
               this.itemRender.zLevel = 0.0f;
           }

           this.buttonList.add(new GuiButton(i19, i11 - i15, i12 - i16, 100, 20, I18n.format(this.extraActionKeys[i19 - 5], new Object[0])));
           i16 += 30;
           i17 += 30;
           i18 += 30;
       }
        if (this.isMainActionsShown) {
            this.drawMainActionPanel(n, i);
        }

   }

   void drawMainActionPanel(int n, int i12) {
      int i13 = (int)MathUtil.lerp(-30.0f, 120.0f, this.actionSlideProgress);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.MAIN_HAND_ITEM), i13 - 105, 68);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.OFF_HAND_ITEM), i13 - 105, 87);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.HELMET_ITEM), i13 - 105, 109);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.CHEST_ITEM), i13 - 105, 127);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.LEGS_ITEM), i13 - 105, 146);
        this.itemRender.renderItemIntoGUI(this.girlDataManager.get(NpcGirlEntity.BOOTS_ITEM), i13 - 105, 166);
        if (this.costSlideProgress == 0.0f) {
            return;
        }

       boolean flag = !this.girlDataManager.get(GirlEntity.MASTER).equals("");
       int i14 = 35;
       int i15 = 70;
       for (int i16 = 0; i16 < 5; i16++) {
           if (i16 == 0 && flag) {
               i16 = 1;
           } else if (i16 == 1 && !flag) {
               i16 = 2;
           }

           if (n >= i14 && n <= i14 + 23 + this.actionButtonWidths[i16] && i12 >= i15 && i12 <= i15 + 20) {
               this.actionButtonWidths[i16] = Math.min(this.actionButtonMaxWidths[i16], this.actionButtonWidths[i16] + 7);
           } else {
               this.actionButtonWidths[i16] = Math.max(0, this.actionButtonWidths[i16] - 7);
           }

           StringBuilder stringBuilder = new StringBuilder(I18n.format(this.mainActionKeys[i16], new Object[0]));
            for (int i = 0; i < this.actionLabelSpaces[i16]; ++i) {
                stringBuilder.append(" ");
            }

            this.mc.renderEngine.bindTexture(GUI_TEXTURE);
            this.drawTexturedModalRect(this.actionButtonWidths[i16] + i14 - 18 + (int)MathUtil.lerp(0.0f, 23.0f, this.costSlideProgress), i15 + 2, this.actionIconUCoords[i16], 0, 16, 16);
            String string = this.actionButtonWidths[i16] <= 14 ? "" : stringBuilder.toString();
            this.buttonList.add(new GuiButton(i16, i14 + 1, i15, (int)(MathUtil.lerp(0.0f, 23.0f, this.costSlideProgress) + (float)this.actionButtonWidths[i16]), 20, string));
           i15 += 30;
       }
       this.mc.renderEngine.bindTexture(GUI_TEXTURE);
       this.drawTexturedModalRect(i13 - 113, 60, 0, 0, 32, 130);
   }

   void drawHoverText(List<String> list, int i, int i9, FontRenderer fontRenderer2) {
      GlStateManager.disableRescaleNormal();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableLighting();
      int i10 = 0;

      for (String var7 : list) {
         int i11 = this.fontRenderer.getStringWidth(var7);
         if (i11 > i10) {
            i10 = i11;
         }
      }

      int i12 = i + 12;
      int i13 = i9 - 12;
      int i14 = 8;
      if (list.size() > 1) {
         i14 += 2 + (list.size() - 1) * 10;
      }

      if (i12 + i10 > this.width) {
         i12 -= 28 + i10;
      }

      if (i13 + i14 + 6 > this.height) {
         i13 = this.height - i14 - 6;
      }

      this.drawGradientRect(i12 - 3, i13 - 4, i12 + i10 + 3, i13 - 3, -267386864, -267386864);
      this.drawGradientRect(i12 - 3, i13 + i14 + 3, i12 + i10 + 3, i13 + i14 + 4, -267386864, -267386864);
      this.drawGradientRect(i12 - 3, i13 - 3, i12 + i10 + 3, i13 + i14 + 3, -267386864, -267386864);
      this.drawGradientRect(i12 - 4, i13 - 3, i12 - 3, i13 + i14 + 3, -267386864, -267386864);
      this.drawGradientRect(i12 + i10 + 3, i13 - 3, i12 + i10 + 4, i13 + i14 + 3, -267386864, -267386864);
      this.drawGradientRect(i12 - 3, i13 - 3 + 1, i12 - 3 + 1, i13 + i14 + 3 - 1, 1347420415, 1344798847);
      this.drawGradientRect(i12 + i10 + 2, i13 - 3 + 1, i12 + i10 + 3, i13 + i14 + 3 - 1, 1347420415, 1344798847);
      this.drawGradientRect(i12 - 3, i13 - 3, i12 + i10 + 3, i13 - 3 + 1, 1347420415, 1347420415);
      this.drawGradientRect(i12 - 3, i13 + i14 + 2, i12 + i10 + 3, i13 + i14 + 3, 1344798847, 1344798847);

      for (int i15 = 0; i15 < list.size(); i15++) {
         String string = (String)list.get(i15);

         this.fontRenderer.drawStringWithShadow(string, (float)i12, (float)i13, -1);
         if (i15 == 0) {
            i13 += 2;
         }

         i13 += 10;
      }

      GlStateManager.enableLighting();
      RenderHelper.enableStandardItemLighting();
      GlStateManager.enableRescaleNormal();
   }

}
