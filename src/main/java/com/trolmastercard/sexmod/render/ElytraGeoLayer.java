package com.trolmastercard.sexmod.render;

import com.trolmastercard.sexmod.entity.NpcGirlEntity;
import com.trolmastercard.sexmod.entity.PlayerGirlEntity;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelElytra;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;
import software.bernie.geckolib3.renderers.geo.IGeoRenderer;

public class ElytraGeoLayer extends GeoLayerRenderer {
   private static final ResourceLocation ELYTRA_TEXTURE = new ResourceLocation("textures/entity/elytra.png");
   private final ModelElytra elytraModel = new ModelElytra();

   public ElytraGeoLayer(IGeoRenderer iGeoRenderer) {
      super(iGeoRenderer);
   }

   @Override
   public void render(EntityLivingBase livingBase, float f, float f14, float f15, float f16, float f17, float f18, Color color2) {
      if (!(livingBase instanceof NpcGirlEntity)) {
         return;
      }

      NpcGirlEntity npcGirlEntity = (NpcGirlEntity)livingBase;
      ItemStack itemStack = npcGirlEntity.getDataManager().get(NpcGirlEntity.CHEST_ITEM);
      EntityPlayer player = null;
      if (npcGirlEntity instanceof PlayerGirlEntity) {
         UUID uuid = ((PlayerGirlEntity)npcGirlEntity).getOwnerUuid();
         if (uuid != null) {
            player = livingBase.world.getPlayerEntityByUUID(uuid);
         }
      }

      if (itemStack.getItem() != Items.ELYTRA) {
         return;
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(SourceFactor.ONE, DestFactor.ZERO);
      Minecraft.getMinecraft().getRenderManager().renderEngine.bindTexture(ELYTRA_TEXTURE);
      GlStateManager.pushMatrix();
      GlStateManager.translate(0.0F, 0.0F, 0.125F);
      float f19 = this.applyElytraScale();
      Entity entity = player == null ? livingBase : player;
      this.elytraModel.setRotationAngles(f, f14, f16, f17, f18, f19, entity);
      this.elytraModel.render(entity, f, f14, f16, f17, f18, f19);
      GlStateManager.disableBlend();
      GlStateManager.popMatrix();
   }

   public float applyElytraScale() {
      GlStateManager.enableRescaleNormal();
      GlStateManager.scale(-1.0F, -1.0F, 1.0F);
      GlStateManager.translate(0.0F, -1.501F, 0.0F);
      return 0.0625F;
   }

   @Override
   public void doRenderLayer(EntityLivingBase livingBase, float f, float f8, float f9, float f10, float f11, float f12, float f13) {
   }

   @Override
   public boolean shouldCombineTextures() {
      return false;
   }

}
