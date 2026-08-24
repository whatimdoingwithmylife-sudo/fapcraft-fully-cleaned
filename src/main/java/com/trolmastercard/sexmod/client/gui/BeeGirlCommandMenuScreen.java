package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.InventoryGirlEntity;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.BeeOpenChestPacket;
import com.trolmastercard.sexmod.network.ChangeDataParameterPacket;
import com.trolmastercard.sexmod.network.SendCompanionHomePacket;
import com.trolmastercard.sexmod.network.SetNewHomePacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class BeeGirlCommandMenuScreen extends GuiScreen {
   InventoryGirlEntity beeGirl;
   EntityPlayer player;
   boolean isFollowingMaster;
   static final ResourceLocation GUI_TEXTURE = new ResourceLocation("sexmod", "textures/gui/girlinventory.png");
   double slideInProgress = 0.0;

   public BeeGirlCommandMenuScreen(InventoryGirlEntity inventoryGirlEntity, EntityPlayer player2) {
      this.beeGirl = inventoryGirlEntity;
      this.player = player2;
      this.isFollowingMaster = !"".equals(inventoryGirlEntity.getDataManager().get(GirlEntity.MASTER));
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void drawScreen(int i, int i6, float f) {
      super.drawScreen(i, i6, f);
      this.buttonList.clear();
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      int i7 = scaledResolution.getScaledWidth();
      this.slideInProgress = Math.min(1.0, this.slideInProgress + (double)(this.mc.getTickLength() / 5.0F));
      String string = this.isFollowingMaster ? I18n.format("action.names.stopfollowme") : I18n.format("action.names.followme");
      this.buttonList.add(new GuiButton(0, i7 / 2 - 119 + (int)(100.0 - 100.0 * this.slideInProgress), 30, (int)(this.slideInProgress * 100.0), 20, string));
      this.buttonList.add(new GuiButton(1, i7 / 2 + 19, 30, (int)(this.slideInProgress * 100.0), 20, I18n.format("action.names.gohome")));
      this.mc.renderEngine.bindTexture(GUI_TEXTURE);
      this.drawTexturedModalRect(i7 / 2 - 7, 61 - (int)(15.0 - this.slideInProgress * 15.0), 32, 0, 15, 15);
      this.buttonList.add(new GuiButton(2, i7 / 2 - 10, 59 - (int)(15.0 - this.slideInProgress * 15.0), 20, 20, ""));
      this.drawTexturedModalRect(i7 / 2 - 20, 20, this.beeGirl.getDataManager().get(InventoryGirlEntity.HAS_CHEST) ? 0 : 40, 130, 40, 40);
   }

   @Override
   protected void mouseClicked(int n, int i, int i4) throws IOException {
      ScaledResolution scaledResolution = new ScaledResolution(this.mc);
      int i5 = scaledResolution.getScaledWidth();
      if (this.beeGirl.getDataManager().get(InventoryGirlEntity.HAS_CHEST).booleanValue()
          && n >= i5 / 2 - 20 && n <= i5 / 2 + 20 && i >= 20 && i <= 60) {
         ModNetwork.network.sendToServer((IMessage)new BeeOpenChestPacket(this.beeGirl.getGirlUuid(), this.player.getPersistentID()));
         this.onGuiClosed();
      }

      super.mouseClicked(n, i, i4);
   }

   @Override
   protected void actionPerformed(GuiButton guiButton) throws IOException {
      super.actionPerformed(guiButton);
      if (guiButton.id == 0) {
         if (this.isFollowingMaster) {
            ModNetwork.network.sendToServer((IMessage)new ChangeDataParameterPacket(this.beeGirl.getGirlUuid(), "master", ""));
            this.player.sendMessage(new TextComponentString(I18n.format("bee.dialogue.sad", new Object[0])));
         } else {
            ModNetwork.network.sendToServer((IMessage)new ChangeDataParameterPacket(this.beeGirl.getGirlUuid(), "master", this.player.getPersistentID().toString()));
            this.player.sendMessage(new TextComponentString(I18n.format("bee.dialogue.exited", new Object[0])));
         }

         this.isFollowingMaster = !this.isFollowingMaster;
         ((EntityPlayerSP)this.player).closeScreen();
      }

      if (guiButton.id == 1) {
         ModNetwork.network.sendToServer((IMessage)new SendCompanionHomePacket(this.beeGirl.getGirlUuid()));
         ((EntityPlayerSP)this.player).closeScreen();
      }

      if (guiButton.id == 2) {
         ModNetwork.network.sendToServer((IMessage)new SetNewHomePacket(this.beeGirl.getGirlUuid(), new Vec3d(this.beeGirl.posX, this.beeGirl.posY, this.beeGirl.posZ)));
         ((EntityPlayerSP)this.player).closeScreen();
         this.player.sendMessage(new TextComponentString(I18n.format("bee.dialogue.home", new Object[0])));
      }

   }

}
