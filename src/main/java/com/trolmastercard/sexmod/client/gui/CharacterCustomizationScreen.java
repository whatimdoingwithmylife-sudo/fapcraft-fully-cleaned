package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.ClientProxy;
import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.entity.CharacterType;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import com.trolmastercard.sexmod.entity.GirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import com.trolmastercard.sexmod.init.ModNetwork;
import com.trolmastercard.sexmod.network.UploadModelStringPacket;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.util.Point2I;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.util.text.TextFormatting;

public class CharacterCustomizationScreen extends GuiScreen {
   public static final ResourceLocation CLOTHING_ICONS_TEXTURE = new ResourceLocation("sexmod", "textures/gui/clothing_icons.png");
   static final int ICON_SIZE = 20;
   static final float PREVIEW_TILT_ANGLE = 0.25F;
   int previewX = 0;
   int previewY = 0;
   float previewScale = 0.0F;
   public static float previewRotation = 0.0F;
   protected static List<Integer> dragDeltas = new ArrayList<>();
   protected static int dragVelocity = 0;
   protected static int prevDragVelocity = 0;
   GirlEntity previewGirl;
   boolean isDragging = false;
   CustomModelListGui boneListGui;
   public static List<Entry<CustomModelBone, Entry<List<String>, Integer>>> boneSelections = new ArrayList<>();
   final UUID girlUuid;
   int girlSpecificCount;
   int lastMouseX;
   public boolean isMousePressed = false;
   int spinVelocity = 0;
   int spinDirection = 1;

   public CharacterCustomizationScreen(@Nonnull GirlEntity girl) {
      this.mc = Minecraft.getMinecraft();
      this.girlUuid = girl.getGirlUuid();
      CharacterType characterType = CharacterType.ofEntity(girl);
      if (characterType == null) {
         characterType = CharacterType.JENNY;
      }

      try {
         Constructor constructor = characterType.npcClass.getConstructor(World.class);
         this.previewGirl = (GirlEntity)constructor.newInstance(this.mc.world);
         this.previewGirl.setRegistered(true);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      this.initBoneSelections();
      String string = girl.getCustomModel();
      this.previewGirl.getDataManager().set(GirlEntity.CUSTOM_MODEL, string);
      int i = 0;

      for (String var6 : this.previewGirl.getCustomModelNames()) {
         CustomModelBone customModelBone = CustomModelManager.getWearType(var6);

         if (CustomModelBone.CUSTOM_BONE.equals(customModelBone)) {
            i++;
         }

         Entry entry = null;

         if (CustomModelBone.CUSTOM_BONE.equals(customModelBone) && i > 1) {
            entry = createCustomBoneEntry(this.previewGirl);
         } else {
            for (Entry entry2 : boneSelections) {
               if (((CustomModelBone)entry2.getKey()).equals(customModelBone)) {
                  entry = entry2;
               }
            }
         }

         if (entry == null) {
            continue;
         }

         boneSelections.remove(entry);
         int i3 = ((List)((Entry)entry.getValue()).getKey()).indexOf(var6);
         if (i3 == -1) {
            i3 = 0;
         }

         ((Entry)entry.getValue()).setValue(i3);
         boneSelections.add(entry);
      }
   }

   @Override
   public void handleMouseInput() throws IOException {
      super.handleMouseInput();
      this.boneListGui.handleMouseInput();
   }

   public static HashSet<String> getSelectedModelNames() {
      HashSet set = new HashSet();

      for (Entry var2 : boneSelections) {
         if (((List)((Entry)var2.getValue()).getKey()).size() == 1) {
            continue;
         }

         Entry entry = (Entry)var2.getValue();
         List list = (List)entry.getKey();
         Integer integer = (Integer)entry.getValue();
         set.add(list.get(integer));
      }

      return set;
   }

   public static Entry<CustomModelBone, Entry<List<String>, Integer>> createCustomBoneEntry(GirlEntity girl) {
      ArrayList list2 = new ArrayList();
      list2.add("cross");
      list2.addAll(CustomModelManager.getModelsForGirl(girl).get(CustomModelBone.CUSTOM_BONE));
      return new SimpleEntry<>(CustomModelBone.CUSTOM_BONE, new SimpleEntry<>(list2, 0));
   }

   void initBoneSelections() {
      boneSelections.clear();
      List list = this.previewGirl.getCustomModelEntries(this.girlUuid);
      this.girlSpecificCount = list.size();
      boneSelections.addAll(list);

      for (CustomModelBone var5 : CustomModelBone.values()) {
         if (var5 == CustomModelBone.GIRL_SPECIFIC) {
            continue;
         }

         ArrayList list2 = new ArrayList();
         list2.add("cross");
         boneSelections.add(new SimpleEntry<>(var5, new SimpleEntry<>(list2, 0)));
      }

      for (Entry var10 : CustomModelManager.getModelsForGirl(this.previewGirl).entrySet()) {
         Entry entry = null;

         for (Entry var14 : boneSelections) {
            if (((CustomModelBone)var10.getKey()).equals(var14.getKey())) {
               entry = var14;
            }
         }

         if (entry == null) {
            continue;
         }

         int i = boneSelections.indexOf(entry);
         boneSelections.remove(entry);
         ((List)((Entry)entry.getValue()).getKey()).addAll((Collection)var10.getValue());
         boneSelections.add(i, entry);
      }
   }

   @Override
   public void initGui() {
      this.boneListGui = new CustomModelListGui(this.mc, this);
   }

   @Override
   public void setWorldAndResolution(Minecraft minecraft, int i, int i3) {
      super.setWorldAndResolution(minecraft, i, i3);
      this.previewX = this.xFromPercent(76.0F);
      this.previewY = this.yFromPercent(89.0F);
      this.previewScale = 90.0F;
   }

   boolean isPointInRect(int i, int i7, int i8, int i9, int i10, int i11) {
      if (i < i8) {
         return false;
      }

      if (i > i10) {
         return false;
      }

      if (i7 < i9) {
         return false;
      }

      return i7 <= i11;

   }

   @Override
   public void drawScreen(int i, int i7, float f) {
      super.drawScreen(i, i7, f);
      if (this.isDragging) {
         previewRotation = previewRotation + MathUtil.lerp((float)prevDragVelocity, (float)dragVelocity, f);
      }

      this.updatePreviewRotation();
      this.mc.renderEngine.bindTexture(CLOTHING_ICONS_TEXTURE);
      int i8 = this.previewX - this.xFromPercent(15.0F);
      int i9 = this.previewY - 20;
      this.drawTexturedModalRect(i8, i9, 100, this.isPointInRect(i, i7, i8, i9, i8 + 20, i9 + 20) ? 40 : 20, 20, 20);
      if (CustomModelManager.getCurrentServerIp() == null) {
         this.drawCustomModelButtons(i8, i, i7);
      }

      this.drawEntityInGui(this.previewX, this.previewY, this.previewScale, this.previewGirl, 1.2345679F);
      this.previewGirl.onUpdate();
      this.boneListGui.drawScreen(i, i7, f);
   }

   void drawCustomModelButtons(int i, int i7, int i8) {
      int i9 = this.previewY - 40;
      this.drawTexturedModalRect(i, i9, 120, this.isPointInRect(i7, i8, i, i9, i + 20, i9 + 20) ? 40 : 20, 20, 20);
      i9 -= 20;
      this.drawTexturedModalRect(i, i9, 20, this.isPointInRect(i7, i8, i, i9, i + 20, i9 + 20) ? 170 : 150, 20, 20);
      i9 -= 20;
      this.drawTexturedModalRect(i, i9, 0, this.isPointInRect(i7, i8, i, i9, i + 20, i9 + 20) ? 170 : 150, 20, 20);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   void applySelection() {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      HashSet set = new HashSet();
      ArrayList list2 = new ArrayList();

      for (Entry var4 : boneSelections) {
         if (var4.getKey() == CustomModelBone.GIRL_SPECIFIC) {
            list2.add(((Entry)var4.getValue()).getValue());
            continue;
         }

         Entry entry = (Entry)var4.getValue();
         Integer integer = (Integer)entry.getValue();

         if (integer == 0) {
            continue;
         }

         String string = (String)((List)entry.getKey()).get(integer);
         set.add(string);
      }

      ModNetwork.network.sendToServer(new UploadModelStringPacket(GirlEntity.encodeModelSet(set), this.girlUuid, list2));
      this.mc.player.closeScreen();
   }

   public void cycleBoneModel(CustomModelBone customModelBone, boolean flag, int i) {
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      ArrayList list2 = new ArrayList();
      ArrayList list22 = new ArrayList();
      int i7 = 0;

      for (Entry var8 : boneSelections) {
         if (((CustomModelBone)var8.getKey()).equals(customModelBone)) {
            list2.add(var8);
            list22.add(i7);
         }

         i7++;
      }

      if (list2.size() == 0) {
         return;
      }

      Entry entry;
      int i8;
      if (list2.size() == 1) {
         entry = (Entry)list2.get(0);
         i8 = (Integer)list22.get(0);
      } else {
         int i9;
         if (this.girlSpecificCount != 0 && i <= this.girlSpecificCount - 1 + CustomModelBone.getWearableTypeCount()) {
            i9 = i;
         } else {
            i9 = i - (this.girlSpecificCount + CustomModelBone.getWearableTypeCount());
         }

         entry = (Entry)list2.get(i9);
         i8 = (Integer)list22.get(i9);
      }

      if (entry == null) {
         return;
      }

      Entry entry2 = (Entry)entry.getValue();
      int i10 = (Integer)entry2.getValue();
      int i11 = ((List)entry2.getKey()).size();

      if (flag) {
         if (++i10 >= i11) {
            i10 = 0;
         }
      } else if (--i10 < 0) {
         i10 = i11 - 1;
      }

      boneSelections.set(i8, new SimpleEntry<>((CustomModelBone)entry.getKey(), new SimpleEntry<>((List<String>)((Entry)entry.getValue()).getKey(), i10)));
      ArrayList list23 = new ArrayList();

      for (Entry var14 : boneSelections) {
         if (var14.getKey() == CustomModelBone.GIRL_SPECIFIC) {
            list23.add(var14);
         }

      }

      this.previewGirl.setCustomModelEntries(list23);
   }

   public void drawEntityInGui(int i, int i3, float f, CustomModelEntity customModelEntity) {
      this.drawEntityInGui(i, i3, f, customModelEntity, 1.876945F);
   }

   public void drawEntityInGui(CustomModelEntity customModelEntity) {
      this.drawEntityInGui(this.previewX, this.previewY, this.previewScale, customModelEntity, 2.876945F, customModelEntity.hasDirectBone ? 1 : 0);
   }

   public void drawHoverText(String string, int i, int i3) {
      this.drawHoveringText(string, i, i3);
   }

   @Override
   protected void mouseClickMove(int i, int i5, int i6, long l) {
      super.mouseClickMove(i, i5, i6, l);
      if (i6 != 0) {
         return;
      }

      if (i < this.width / 2) {
         return;
      }

      int i7 = i - this.lastMouseX;
      dragDeltas.add(i7);
      this.lastMouseX = i;
   }

   @Override
   protected void mouseClicked(int i, int i7, int i8) throws IOException {
      super.mouseClicked(i, i7, i8);
      this.boneListGui.mouseClicked(i, i7, i8);
      if (i8 != 0) {
         return;
      }

      this.isMousePressed = true;
      this.isDragging = true;
      this.lastMouseX = i;
      int i9 = this.previewX - this.xFromPercent(15.0F);
      int i10 = this.previewY - 20;

      if (this.isPointInRect(i, i7, i9, i10, i9 + 20, i10 + 20)) {
         this.applySelection();
      }

      if (CustomModelManager.getCurrentServerIp() != null) {
         return;
      }

      i10 = this.previewY - 40;
      if (this.isPointInRect(i, i7, i9, i10, i9 + 20, i10 + 20)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         this.mc.player.closeScreen();
         int i11 = CustomModelManager.reloadModels(true);

         if (i11 != 0) {
            CustomModelManager.modelLoadFailed = true;
            return;
         }

         GirlEntity girl = GirlEntity.getGirlByUuidClient(this.girlUuid);

         if (girl != null) {
            openForGirl(girl);
         }

      } else {
         i10 -= 20;
         if (this.isPointInRect(i, i7, i9, i10, i9 + 20, i10 + 20)) {
            Desktop.getDesktop().open(new File(CustomModelManager.getClientModelsFolder()));
            return;
         }

         i10 -= 20;
         if (this.isPointInRect(i, i7, i9, i10, i9 + 20, i10 + 20)) {
            try {
               Desktop.getDesktop().browse(new URI("http://fapcraft.org/assets/video/tutorial/girl_wand.mp4"));
            } catch (URISyntaxException uRISyntaxException7) {
               throw new RuntimeException(uRISyntaxException7);
            }
         }

      }
   }

   @Override
   protected void mouseReleased(int i, int i4, int i5) {
      super.mouseReleased(i, i4, i5);
      if (i5 == 0) {
         this.isDragging = false;
         this.isMousePressed = false;
      }

      this.spinVelocity = prevDragVelocity;
   }

   int xFromPercent(float f) {
      return Math.round((float)this.width * (f / 100.0F));
   }

   int yFromPercent(float f) {
      return Math.round((float)this.height * (f / 100.0F));
   }

   @Override
   public void onGuiClosed() {
      super.onGuiClosed();
      this.previewGirl.world.removeEntityDangerously(this.previewGirl);
      dragDeltas.clear();
      boneSelections.clear();
   }

   public GirlEntity getPreviewGirl() {
      return this.previewGirl;
   }

   public void drawIcon(int i, int i5, int i6, int i7) {
      this.mc.renderEngine.bindTexture(CLOTHING_ICONS_TEXTURE);
      this.drawTexturedModalRect(i, i5, i6, i7, 20, 20);
   }

   public void drawIcon(int i, int i4, int i5) {
      this.drawIcon(i, i4, i5, 0);
   }

   public void drawIcon(int i, int i3, Point2I point2I) {
      this.drawIcon(i, i3, point2I.x, point2I.y);
   }

   void drawEntityInGui(int i, int i3, float f, EntityLivingBase livingBase, float f3) {
      this.drawEntityInGui(i, i3, f, livingBase, f3, 0);
   }

   void drawEntityInGui(int i, int i4, float f, EntityLivingBase livingBase, float f8, int i5) {
      float f9 = livingBase.renderYawOffset;
      float f10 = livingBase.rotationYaw;
      float f11 = livingBase.rotationPitch;
      float f12 = livingBase.prevRotationYawHead;
      float f13 = livingBase.rotationYawHead;
      livingBase.renderYawOffset = 0.0F;
      livingBase.rotationYaw = 0.0F;
      livingBase.rotationPitch = 0.0F;
      livingBase.prevRotationYawHead = 0.0F;
      livingBase.rotationYawHead = 0.0F;
      GlStateManager.enableColorMaterial();
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)i, (float)i4, 50.0F);
      GlStateManager.scale(-f, f, f);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, (float)i5);
      GlStateManager.rotate(previewRotation, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(0.25F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, 0.0F);
      RenderManager renderManager = Minecraft.getMinecraft().getRenderManager();
      renderManager.setPlayerViewY(180.0F);
      renderManager.setRenderShadow(false);
      renderManager.renderEntity(livingBase, 0.0, 0.0, 0.0, 0.0F, f8, false);
      renderManager.setRenderShadow(true);
      GlStateManager.popMatrix();
      RenderHelper.disableStandardItemLighting();
      GlStateManager.disableRescaleNormal();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      livingBase.renderYawOffset = f9;
      livingBase.rotationYaw = f10;
      livingBase.rotationPitch = f11;
      livingBase.prevRotationYawHead = f12;
      livingBase.rotationYawHead = f13;
   }

   void updatePreviewRotation() {
      if (this.isDragging) {
         return;
      }

      float f = (float)Minecraft.getDebugFPS();
      if (f == 0.0F) {
         f = 0.1F;
      }

      if (this.spinVelocity == 0) {
         previewRotation = previewRotation + (float)(this.spinDirection * 10) / f;
         return;
      }

      previewRotation = previewRotation + (float)this.spinVelocity / f;
      this.spinVelocity = (int)((float)this.spinVelocity * (1.0F - 0.25F / f));
      if (Math.abs(this.spinVelocity) > 10) {
         return;
      }

      this.spinDirection = this.spinVelocity > 0 ? 1 : -1;
      this.spinVelocity = 0;
   }

   @SideOnly(Side.CLIENT)
   public static void openForGirl(@Nonnull GirlEntity girlEntity) {
      Minecraft minecraft = Minecraft.getMinecraft();
      if (minecraft.currentScreen instanceof CharacterCustomizationScreen) {
         return;
      }

      if (CustomModelManager.getCurrentServerIp() != null && !CustomModelManager.isCurrentServerWhitelisted()) {
         minecraft.player.sendStatusMessage(new TextComponentString("You have to whitelist the server to use its custom models. " + TextFormatting.YELLOW + "/whitelistserver"), true);
         return;
      }

      minecraft.addScheduledTask(() -> minecraft.displayGuiScreen(new CharacterCustomizationScreen(girlEntity)));
   }

   @SideOnly(Side.CLIENT)
   public static class b {
      @SubscribeEvent
      @SideOnly(Side.CLIENT)
      public void onKeyInput(KeyInputEvent keyInputEvent) {
         if (!ClientProxy.keyBindings[1].isPressed()) {
            return;
         }
         if (CustomModelManager.modelLoadFailed) {
            CustomModelManager.modelLoadFailed = CustomModelManager.reloadModels(true) != 0;
            if (CustomModelManager.modelLoadFailed) {
               return;
            }
         }
         Minecraft minecraft = Minecraft.getMinecraft();
         PlayerGirlEntity playerGirlEntity = PlayerGirlEntity.getGirlByOwnerUuid(minecraft.player.getPersistentID());
         if (playerGirlEntity == null) {
            minecraft.player.sendStatusMessage(new TextComponentString("You have to turn into the girl you want to customize"), true);
            return;
         }
         CharacterCustomizationScreen.openForGirl(playerGirlEntity);
      }

      @SubscribeEvent
      @SideOnly(Side.CLIENT)
      public void onClientTick(ClientTickEvent clientTickEvent) {
         CharacterCustomizationScreen.prevDragVelocity = CharacterCustomizationScreen.dragVelocity;
         CharacterCustomizationScreen.dragVelocity = 0;

         for (Integer var3 : CharacterCustomizationScreen.dragDeltas) {
            CharacterCustomizationScreen.dragVelocity = CharacterCustomizationScreen.dragVelocity + var3;
         }

         CharacterCustomizationScreen.dragDeltas.clear();
      }

   }
}
