package com.trolmastercard.sexmod.data;

public class ClientFlagSettings {
   public static ClientFlagSettings INSTANCE;
   public boolean flag1;
   public boolean flag2;
   public boolean flag3;

   public ClientFlagSettings(boolean flag, boolean flag4, boolean flag5) {
      this.flag1 = flag;
      this.flag2 = flag4;
      this.flag3 = flag5;
   }
}
