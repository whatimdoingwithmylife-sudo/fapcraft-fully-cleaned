package com.trolmastercard.sexmod.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.EnumPacketDirection;

public class PreloadNetHandlerClient extends NetHandlerPlayClient {
   public PreloadNetHandlerClient(Minecraft minecraft) {
      super(minecraft, minecraft.currentScreen, new DummyNetworkManager(EnumPacketDirection.CLIENTBOUND), minecraft.getSession().getProfile());
   }
}
