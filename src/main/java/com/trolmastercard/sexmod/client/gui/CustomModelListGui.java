package com.trolmastercard.sexmod.client.gui;

import com.trolmastercard.sexmod.custommodel.CustomModelBone;
import com.trolmastercard.sexmod.custommodel.CustomModelManager;
import com.trolmastercard.sexmod.util.MathUtil;
import com.trolmastercard.sexmod.entity.CustomModelEntity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiListExtended.IGuiListEntry;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;

public class CustomModelListGui extends GuiListExtended {
   static final int LABEL_COLOR = 3809871;
   static final List<CustomModelBone> BONE_ORDER = Arrays.asList(CustomModelBone.values());
   static final String TRUNCATION_SAMPLE = "MMMMMMMMMM";
   protected static int listX = 5;
   protected static int listWidth = 200;
   private List<CustomModelListGui.a> entries = new ArrayList<>();
   CharacterCustomizationScreen parentScreen;
   boolean isScrollToBottomPending = false;
   float scrollFraction = 0.0F;

   public CustomModelListGui(Minecraft minecraft, CharacterCustomizationScreen characterCustomizationScreen) {
      super(minecraft, characterCustomizationScreen.width / 2, characterCustomizationScreen.height, 0, characterCustomizationScreen.height, 30);
      listWidth = characterCustomizationScreen.width / 2;
      this.parentScreen = characterCustomizationScreen;
   }

   @Override
   public IGuiListEntry getListEntry(int i) {
      return this.entries.get(i);
   }

   @Override
   protected int getSize() {
      return this.entries.size();
   }

   @Override
   protected int getScrollBarX() {
      return 0;
   }

   protected void drawContainerBackground(Tessellator tessellator) {
   }

   @Override
   public void handleMouseInput() {
      if (!this.isMouseYWithinSlotBounds(this.mouseY)) {
         return;
      }

      int i = Mouse.getEventDWheel();

      if (i == 0) {
         return;
      }

      this.amountScrolled = this.amountScrolled + (float)((i > 0 ? -1 : 1) * this.slotHeight / 2);
   }

   @Override
   protected void overlayBackground(int i, int i5, int i6, int i7) {
   }

   void centerListVertically() {
      int i = this.entries.size() * this.slotHeight;

      if (i > this.height) {
         this.top = 0;
         return;
      }

      int i3 = this.height - i;
      this.top = i3 / 2;
   }

   @Override
   public void drawScreen(int i, int i4, float f) {
      this.entries.clear();
      int i5 = 0;

      for (Entry var6 : CharacterCustomizationScreen.boneSelections) {
         CustomModelBone customModelBone = (CustomModelBone)var6.getKey();
         Entry entry = (Entry)var6.getValue();

         this.entries.add(new CustomModelListGui.a(customModelBone, (List<String>)entry.getKey(), (Integer)entry.getValue()));
         if (CustomModelBone.CUSTOM_BONE.equals(var6.getKey())) {
            i5++;
         }

      }

      this.entries.sort(Comparator.comparingInt(var0 -> BONE_ORDER.indexOf(var0.bone)));
      List list = CustomModelManager.getModelsForGirl(this.parentScreen.previewGirl).get(CustomModelBone.CUSTOM_BONE);

      list.add(0, "cross");
      this.entries.add(new CustomModelListGui.a(i5 > 1));
      this.centerListVertically();
      this.drawListAndScrollbar(i, i4, f);
      if (this.isScrollToBottomPending) {
         this.scrollBy(999999);
         this.isScrollToBottomPending = false;
      }
   }

   void drawListAndScrollbar(int i, int i10, float f) {
      if (!this.visible) {
         return;
      }

      this.mouseX = i;
      this.mouseY = i10;
      this.drawBackground();
      int i11 = this.getScrollBarX();
      int i12 = i11 + 6;
      this.bindAmountScrolled();
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      Tessellator tessellator = Tessellator.getInstance();
      BufferBuilder bufferBuilder = tessellator.getBuffer();
      this.drawContainerBackground(tessellator);
      int i13 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
      int i14 = this.top + 4 - (int)this.amountScrolled;

      if (this.hasListHeader) {
         this.drawListHeader(i13, i14, tessellator);
      }

      this.drawSelectionBox(i13, i14, i, i10, f);
      GlStateManager.disableDepth();
      this.overlayBackground(0, this.top, 255, 255);
      this.overlayBackground(this.bottom, this.height, 255, 255);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE);
      GlStateManager.disableAlpha();
      GlStateManager.shadeModel(7425);
      GlStateManager.disableTexture2D();
      int i15 = this.getMaxScroll();
      if (i15 > 0) {
         int i16 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
         i16 = MathHelper.clamp(i16, 32, this.bottom - this.top - 8);
         int i17 = (int)this.amountScrolled * (this.bottom - this.top - i16) / i15 + this.top;
         if (i17 < this.top) {
            i17 = this.top;
         }

         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         bufferBuilder.pos((double)i11, (double)this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
         bufferBuilder.pos((double)i12, (double)this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
         bufferBuilder.pos((double)i12, (double)this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
         bufferBuilder.pos((double)i11, (double)this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
         tessellator.draw();
         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         bufferBuilder.pos((double)i11, (double)(i17 + i16), 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
         bufferBuilder.pos((double)i12, (double)(i17 + i16), 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
         bufferBuilder.pos((double)i12, (double)i17, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
         bufferBuilder.pos((double)i11, (double)i17, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
         tessellator.draw();
         bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         bufferBuilder.pos((double)i11, (double)(i17 + i16 - 1), 0.0).tex(0.0, 1.0).color(192, 192, 192, 255).endVertex();
         bufferBuilder.pos((double)(i12 - 1), (double)(i17 + i16 - 1), 0.0).tex(1.0, 1.0).color(192, 192, 192, 255).endVertex();
         bufferBuilder.pos((double)(i12 - 1), (double)i17, 0.0).tex(1.0, 0.0).color(192, 192, 192, 255).endVertex();
         bufferBuilder.pos((double)i11, (double)i17, 0.0).tex(0.0, 0.0).color(192, 192, 192, 255).endVertex();
         tessellator.draw();
      }

      this.renderDecorations(i, i10);
      GlStateManager.enableTexture2D();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableAlpha();
      GlStateManager.disableBlend();
   }

   @Override
   public boolean mouseClicked(int i, int i4, int i5) {
      this.handleMouseClick(i, i4, i5);
      return super.mouseClicked(i, i4, i5);
   }

   void handleMouseClick(int i, int i7, int i8) {
      if (i > this.width) {
         return;
      }

      int i9 = this.getAmountScrolled();
      float f = (float)(i9 + i7 - 5 - this.top);
      int i10 = Math.round((float)Math.floor((double)(f / (float)this.slotHeight)));
      int i11 = (int)Math.round(((double)(f / (float)this.slotHeight) - Math.floor((double)(f / (float)this.slotHeight))) * (double)this.slotHeight);

      if (i10 < 0) {
         return;
      }

      if (i10 < this.entries.size()) {
         this.entries.get(i10).handleClick(i, i11, i8, i10);
      }

   }

   @SideOnly(Side.CLIENT)
   public class a implements IGuiListEntry {
      static final int PADDING = 4;
      public CustomModelBone bone;
      public List<String> modelOptions;
      public int selectedIndex;
      FontRenderer fontRenderer;
      boolean isHeader = false;
      boolean isRemovable = false;

      public a(CustomModelBone customModelBone, List<String> list, int i) {
         this.bone = customModelBone;
         this.modelOptions = list;
         this.selectedIndex = i;
         this.fontRenderer = CustomModelListGui.this.mc.fontRenderer;
      }

      public a(boolean flag) {
         this.isRemovable = flag;
         this.isHeader = true;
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

       void drawHeaderButtons(int n, int n2, int n3) {
           ((CustomModelListGui)CustomModelListGui.this).mc.renderEngine.bindTexture(CharacterCustomizationScreen.CLOTHING_ICONS_TEXTURE);
           CharacterCustomizationScreen parent = CustomModelListGui.this.parentScreen;
           n += 5;
           parent.drawTexturedModalRect(30, n, 40, this.isPointInRect(n2, n3, 30, n, 30 + 20, n + 20) ? 40 : 20, 20, 20);
           int x2 = 30 + 40;
           parent.drawTexturedModalRect(x2, n, this.isRemovable ? 60 : 80, this.isRemovable && this.isPointInRect(n2, n3, x2, n, x2 + 20, n + 20) ? 40 : 20, 20, 20);
       }

       void drawModelEntry(int n, int n2, int n3) {
           ((CustomModelListGui)CustomModelListGui.this).mc.renderEngine.bindTexture(CharacterCustomizationScreen.CLOTHING_ICONS_TEXTURE);
           CharacterCustomizationScreen parent = CustomModelListGui.this.parentScreen;
           parent.drawTexturedModalRect(listX, n, 0, 60, this.selectedIndex == 0 ? 119 : 256, 30);
           int n8 = listX + 10;
           parent.drawIcon(n8, n += 5, this.bone.iconXPos);
           n8 += 25;
           n8 = this.drawCycleButtons(n8, n, n2, n3);
           GirlEntity girlEntity = parent.getPreviewGirl();
           CustomModelEntity customModelEntity = this.selectedIndex == 0 ? CustomModelEntity.createWithDirectBone(((CustomModelListGui)CustomModelListGui.this).mc.world, girlEntity.getGirlUuid(), this.bone) : new CustomModelEntity(girlEntity.world, girlEntity.getGirlUuid(), this.modelOptions.get(this.selectedIndex));
           CustomModelManager.b b2 = CustomModelManager.getModelData(customModelEntity.getModelName());
           float f2 = !customModelEntity.hasDirectBone && b2 != null ? b2.getGuiSizeFactor() : 1.0f;
           int n14 = b2 == null ? 0 : (int)(-b2.getGuiVerticalPosition());

           parent.drawEntityInGui(n8, n + 10 + (customModelEntity.hasDirectBone ? 0 : 6) + n14, 30.0f * f2, customModelEntity);
           if (this.selectedIndex != 0) {
               CustomModelListGui.this.parentScreen.drawEntityInGui(customModelEntity);
           }

           ((CustomModelListGui)CustomModelListGui.this).mc.world.removeEntityDangerously(customModelEntity);
           n8 = (int)((float)n8 + 30.0f);
            if (this.selectedIndex == 0) {
                return;
            }

           int n15 = n8;
           String string3 = this.modelOptions.get(this.selectedIndex);
           String string2 = string3.length() > CustomModelListGui.TRUNCATION_SAMPLE.length() ? string3.substring(0, CustomModelListGui.TRUNCATION_SAMPLE.length() - 3) + "..." : string3;

           this.drawLabel(string2, n8, n + 10);
           int n16 = n8 += this.fontRenderer.getStringWidth(CustomModelListGui.TRUNCATION_SAMPLE);
           int n17 = n8;
           String string5 = CustomModelManager.getAuthor(string3);
           String string6 = string5.length() > CustomModelListGui.TRUNCATION_SAMPLE.length() ? string5.substring(0, CustomModelListGui.TRUNCATION_SAMPLE.length() - 3) + "..." : string5;

           this.drawLabel(string6, n8, n + 10);
           int n18 = n8 += this.fontRenderer.getStringWidth(CustomModelListGui.TRUNCATION_SAMPLE);
            if (this.isPointInRect(n2, n3, n15, n + 10, n16, n + 10 + this.fontRenderer.FONT_HEIGHT)) {
                parent.drawHoverText(string3, n2, n3);
            }

            if (this.isPointInRect(n2, n3, n17, n + 10, n18, n + 10 + this.fontRenderer.FONT_HEIGHT)) {
                parent.drawHoverText(string5, n2, n3);
            }

           GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
           GlStateManager.color(255.0f, 255.0f, 255.0f, 255.0f);
       }

      int drawCycleButtons(int i, int i7, int i8, int i9) {
         CharacterCustomizationScreen characterCustomizationScreen = CustomModelListGui.this.parentScreen;
         characterCustomizationScreen.drawIcon(i, i7, 0, 20 * (this.isPointInRect(i8, i9, i, i7, i + 20, i7 + 20) ? 2 : 1));
         i += 20;
         characterCustomizationScreen.drawIcon(i, i7, 20, 20 * (this.isPointInRect(i8, i9, i, i7, i + 20, i7 + 20) ? 2 : 1));
         return i + 40;
      }

      void drawSlider(int i, int i10, int i11, int i12, int i13) {
         CustomModelListGui.this.parentScreen.drawTexturedModalRect(i, i10, 140, 20, 79, 20);
         i += 4;
         int i14 = i + 71 - 4;
         float f = this.computeSliderValue(i10, i, i14, i11, i12, i13);
         int i15 = (int)MathUtil.lerp((float)i, (float)i14, f);

         CustomModelListGui.this.parentScreen.drawTexturedModalRect(i15, i10, this.isPointInRect(i11, i12, i15, i10, i15 + 4, i10 + 20) ? 223 : 219, 20, 4, 20);
         CustomModelListGui.this.parentScreen.previewGirl.setCustomModelEntryValue(i13, (int)(f * 100.0F));
      }

       float computeSliderValue(int n, int n2, int n3, int n4, int n5, int n6) {
           if (!CustomModelListGui.this.parentScreen.isMousePressed
               || (float)n4 > 0.33333334f * (float)CustomModelListGui.this.parentScreen.width
               || n5 < n || n5 > n + 20) {
               return this.getStoredSliderValue(n6);
           }

            if (n4 < n2) {
                return 0.0f;
            }

            if (n4 > n3) {
                return 1.0f;
            }

           return (float)(n4 - n2) / (float)(n3 - n2);
       }

      float getStoredSliderValue(int i) {
         Entry entry = CustomModelListGui.this.parentScreen.previewGirl.getCustomModelEntries(CustomModelListGui.this.parentScreen.girlUuid).get(i);
         return (float)((Integer)((Entry)entry.getValue()).getValue()).intValue() / 100.0F;
      }

      void drawGirlSpecificEntry(int i, int i6, int i7, int i8) {
         boolean flag = CustomModelListGui.this.parentScreen.previewGirl.isCustomModelSlot(i8);

         CustomModelListGui.this.mc.renderEngine.bindTexture(CharacterCustomizationScreen.CLOTHING_ICONS_TEXTURE);
         if (flag) {
            CustomModelListGui.this.parentScreen.drawTexturedModalRect(CustomModelListGui.listX, i, 0, 60, 119, 30);
         } else {
            CustomModelListGui.this.parentScreen.drawTexturedModalRect(CustomModelListGui.listX, i, 0, 90, 95, 30);
         }

         int i9 = CustomModelListGui.listX + 10;

         i += 5;
         CustomModelListGui.this.parentScreen.drawIcon(i9, i, CustomModelListGui.this.parentScreen.previewGirl.getCustomizationIconUV(i8));
         i9 += 25;
         if (flag) {
            this.drawSlider(i9, i, i6, i7, i8);
            return;
         }

         this.drawCycleButtons(i9, i, i6, i7);
      }

      @Override
      public void drawEntry(int i, int i8, int i9, int i10, int i11, int i12, int i13, boolean flag, float f) {
         if (this.isHeader) {
            this.drawHeaderButtons(i9, i12, i13);
            return;
         }

         if (this.bone == CustomModelBone.GIRL_SPECIFIC) {
            this.drawGirlSpecificEntry(i9, i12, i13, i);
            return;
         }

         this.drawModelEntry(i9, i12, i13);
      }

      void drawLabel(String string, int i, int i3) {
         this.fontRenderer.drawString(string, i, i3, 3809871);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }

       void handleHeaderClick(int n, int n2) {
           int n3 = 30;
           if (n > n3 && n < n3 + 20) {
               // "+" header button: append another custom-bone selection entry.
               // NOTE: the original also built a dead local ArrayList (cross + custom bone models)
               // that was never used; removed as it had no effect (getModelsForGirl is a pure lookup).
               CustomModelListGui.this.isScrollToBottomPending = true;
               CustomModelListGui.this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
               CharacterCustomizationScreen.boneSelections.add(CharacterCustomizationScreen.createCustomBoneEntry(CustomModelListGui.this.parentScreen.previewGirl));
           }

           if (!this.isRemovable) {
               return;
           }

           n3 += 40;
           if (n > n3 && n < n3 + 20) {
               // "-" header button: remove the last custom-bone selection entry.
               CustomModelListGui.this.mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
               CharacterCustomizationScreen.boneSelections.remove(CharacterCustomizationScreen.boneSelections.size() - 1);
           }
       }

       void handleCycleClick(int n, int n2) {
           if (n > 40 && n < 60) {
               CustomModelListGui.this.parentScreen.cycleBoneModel(this.bone, false, n2);
           }

           if (n > 60 && n < 80) {
               CustomModelListGui.this.parentScreen.cycleBoneModel(this.bone, true, n2);
           }
       }

      void handleGirlSpecificClick(int i, int i3) {
         if (!CustomModelListGui.this.parentScreen.previewGirl.isCustomModelSlot(i3)) {
            this.handleCycleClick(i, i3);
         }

      }

      public void handleClick(int i, int i5, int i6, int i7) {
         if (i6 != 0) {
            return;
         }

         if (i5 < 5) {
            return;
         }

         if (i5 > 25) {
            return;
         }

         if (this.isHeader) {
            this.handleHeaderClick(i, i5);
            return;
         }

         if (this.bone == CustomModelBone.GIRL_SPECIFIC) {
            this.handleGirlSpecificClick(i, i7);
            return;
         }

         this.handleCycleClick(i, i7);
      }

      @Override
      public void updatePosition(int i, int i4, int i5, float f) {
      }

      @Override
      public boolean mousePressed(int i, int i7, int i8, int i9, int i10, int i11) {
         return false;
      }

      @Override
      public void mouseReleased(int i, int i7, int i8, int i9, int i10, int i11) {
      }
   }
}
