package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.ClaimTribePacket;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

public class KoboldTribeNamingScreen extends GuiScreen {
   static final int MAX_NAME_LENGTH = 15;
   static final int TEXT_FIELD_WIDTH = 100;
   static final int TEXT_FIELD_HEIGHT = 20;
   UUID tribeUuid;
   GuiTextField nameField;

   public KoboldTribeNamingScreen(UUID uuid) {
      this.tribeUuid = uuid;
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void initGui() {
      super.initGui();
      this.nameField = new GuiTextField(0, this.mc.fontRenderer, this.width / 2 - 50, this.height / 2 - 10, 100, 20);
      this.nameField.setFocused(true);
      this.buttonList.add(new GuiButton(0, this.width / 2 - 25, this.height / 2 + 20, 50, 20, "set"));
   }

   @Override
   public void updateScreen() {
      this.nameField.updateCursorCounter();
      super.updateScreen();
   }

   @Override
   public void drawScreen(int i, int i3, float f) {
      this.drawHoveringText("Name Tribe", this.width / 2 - 39, this.height / 2 - 10);
      this.nameField.drawTextBox();
      super.drawScreen(i, i3, f);
   }

   @Override
   protected void keyTyped(char value, int i) throws IOException {
      this.nameField.textboxKeyTyped(value, i);
      String string = this.nameField.getText();

      if (string.length() > 15) {
         this.nameField.setText(string.substring(0, 15));
      }

      super.keyTyped(value, i);
   }

   @Override
   protected void actionPerformed(GuiButton guiButton) throws IOException {
      super.actionPerformed(guiButton);
      String string = this.nameField.getText().trim();

      if (string.length() == 0) {
         return;
      }

      ModNetwork.network.sendToServer(new ClaimTribePacket(this.tribeUuid, Minecraft.getMinecraft().player.getPersistentID(), string));
      Minecraft.getMinecraft().player.closeScreen();
   }

}
