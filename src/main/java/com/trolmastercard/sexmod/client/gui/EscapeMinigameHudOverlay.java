package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.GalathBackOffRapePacket;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.trolmastercard.sexmod.util.MathUtil;
import net.minecraft.client.renderer.GlStateManager;

@SideOnly(Side.CLIENT)
public class EscapeMinigameHudOverlay extends Gui {
   static final ResourceLocation ESCAPE_UI_TEXTURE = new ResourceLocation("sexmod", "textures/gui/escape_minigame_ui.png");
   static final int KEY_ICON_SIZE = 52;
   static final float SLIDE_ANIMATION_TICKS = 20.0F;
   static final int KEY_CHANGE_INTERVAL_TICKS = 35;
   static final float PROGRESS_PER_PRESS = 0.08F;
   static final float PROGRESS_DECAY_PER_TICK = 0.006F;
   static final int BLINK_INTERVAL_TICKS = 2;
   static final float RENDER_SCALE = 0.33F;
   static boolean isActive = false;
   static MovementKey requiredKey = null;
   static float escapeProgress = 0.0F;
   static float tickCounter = 0.0F;
   static boolean isKeyIconVisible = true;
   static float closingTicks = 0.0F;
   static boolean isClosing = false;
   static Minecraft mc = Minecraft.getMinecraft();
   static boolean isEscapeSent = false;

   public static void tick() {
      if (!isActive) {
         return;
      }

      if (EscapeMinigameHudOverlay.mc.world == null) {
         isActive = false;
         isEscapeSent = false;
         tickCounter = 0.0f;
         escapeProgress = 0.0f;
         closingTicks = 0.0f;
         isClosing = false;
      }

      if (isClosing) {
         isKeyIconVisible = false;
         closingTicks += 1.0f;
         if (closingTicks >= SLIDE_ANIMATION_TICKS) {
            isActive = false;
         }
         return;
      }

      tickCounter += 1.0f;
      if (tickCounter % (float)BLINK_INTERVAL_TICKS == 0.0f) {
         isKeyIconVisible = !isKeyIconVisible;
      }

      escapeProgress = Math.max(0.0f, escapeProgress - PROGRESS_DECAY_PER_TICK);
      if (tickCounter < SLIDE_ANIMATION_TICKS) {
         return;
      }

      if (tickCounter % (float)KEY_CHANGE_INTERVAL_TICKS == 0.0f || requiredKey == null) {
         pickNewKey();
      }
   }

   static void pickNewKey() {
      MovementKey movementKey = requiredKey;
      Random random = new Random();

      do {
         requiredKey = MovementKey.values()[random.nextInt(MovementKey.values().length)];
      } while (movementKey == requiredKey);

   }

   static void escape() {
      if (!isActive) {
         return;
      }

      if (isEscapeSent) {
         return;
      }

      isEscapeSent = true;
      ModNetwork.network.sendToServer(new GalathBackOffRapePacket());
      beginClosing();
   }

   public static void start() {
      isActive = true;
      isEscapeSent = false;
      tickCounter = 0.0F;
      escapeProgress = 0.0F;
      closingTicks = 0.0F;
      isClosing = false;
   }

   public static void beginClosing() {
      isClosing = true;
      closingTicks = 0.0F;
   }

   @SubscribeEvent
   public void onRenderGameOverlay(RenderGameOverlayEvent renderGameOverlayEvent) {
      if (!isActive) {
         return;
      }

      if (renderGameOverlayEvent.getType() != RenderGameOverlayEvent.ElementType.TEXT) {
         return;
      }

      int i24 = renderGameOverlayEvent.getResolution().getScaledWidth();
      int i37 = renderGameOverlayEvent.getResolution().getScaledHeight();
      float f = renderGameOverlayEvent.getPartialTicks();
      mc.getTextureManager().bindTexture(ESCAPE_UI_TEXTURE);
      double d = isClosing ? 1.0 - MathUtil.easeInBack((closingTicks + f) / 20.0f) : Math.min(1.0, MathUtil.easeOutBack((tickCounter + f) / 20.0f));
      int i23 = i37 + 385;
      GlStateManager.pushMatrix();
      GlStateManager.scale(0.33f, 0.33f, 0.33f);
      GlStateManager.translate(485.0f, 0.0f, 0.0f);
      int i22 = 4 * i37;
      this.drawTexturedModalRect(i24 / 2 - 87, (int)MathUtil.lerp((double)i22, (double)i23, d), 0, 104, 174, 48);
      this.drawTexturedModalRect((int)((float)i24 / 2.0f - 78.0f), (int)MathUtil.lerp((double)i22, (double)(i23 - 52), d), isKeyIconVisible && requiredKey == MovementKey.A ? 52 : 0, 52, 52, 52);
      this.drawTexturedModalRect((int)((float)i24 / 2.0f - 26.0f), (int)MathUtil.lerp((double)i22, (double)(i23 - 52), d), isKeyIconVisible && requiredKey == MovementKey.S ? 52 : 0, 104, 52, 52);
      this.drawTexturedModalRect((int)((float)i24 / 2.0f + 26.0f), (int)MathUtil.lerp((double)i22, (double)(i23 - 52), d), isKeyIconVisible && requiredKey == MovementKey.D ? 52 : 0, 156, 52, 52);
      this.drawTexturedModalRect((int)((float)i24 / 2.0f - 26.0f), (int)MathUtil.lerp((double)i22, (double)(i23 - 104), d), isKeyIconVisible && requiredKey == MovementKey.W ? 52 : 0, 0, 52, 52);
      this.drawTexturedModalRect(i24 / 2 - 87 + 8, (int)MathUtil.lerp((double)(i22 - 8), (double)(i23 + 8), d), 8, 152, (int)(158.0f * escapeProgress), 32);
      GlStateManager.popMatrix();
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent clientTickEvent) {
      if (clientTickEvent.phase == Phase.END) {
         return;
      }

      tick();
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent keyInputEvent) {
      GameSettings gameSettings = Minecraft.getMinecraft().gameSettings;
      if (GameSettings.isKeyDown(gameSettings.keyBindLeft)) {
         if (requiredKey == MovementKey.A) {
            escapeProgress += PROGRESS_PER_PRESS;
         } else {
            escapeProgress -= 0.04F;
         }
      } else if (GameSettings.isKeyDown(gameSettings.keyBindRight)) {
         if (requiredKey == MovementKey.D) {
            escapeProgress += PROGRESS_PER_PRESS;
         } else {
            escapeProgress -= 0.04F;
         }
      } else if (GameSettings.isKeyDown(gameSettings.keyBindForward)) {
         if (requiredKey == MovementKey.W) {
            escapeProgress += PROGRESS_PER_PRESS;
         } else {
            escapeProgress -= 0.04F;
         }
      } else if (GameSettings.isKeyDown(gameSettings.keyBindBack)) {
         if (requiredKey == MovementKey.S) {
            escapeProgress += PROGRESS_PER_PRESS;
         } else {
            escapeProgress -= 0.04F;
         }
      } else if (escapeProgress >= 1.0F) {
         escape();
      }
   }

}
