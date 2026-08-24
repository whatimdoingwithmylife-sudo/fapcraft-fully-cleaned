package com.trolmastercard.sexmod.init;

import com.trolmastercard.sexmod.entity.HornyPotion;
import com.trolmastercard.sexmod.item.CampfireFireBlock;
import com.trolmastercard.sexmod.item.ItemAlliesLamp;
import com.trolmastercard.sexmod.item.ItemDragonStaff;
import com.trolmastercard.sexmod.item.ItemGalathCoin;
import com.trolmastercard.sexmod.item.ItemKoboldEgg;
import com.trolmastercard.sexmod.item.ItemLunaRod;
import com.trolmastercard.sexmod.item.ItemNpcEditorWand;
import com.trolmastercard.sexmod.item.ItemTribeEgg;

public class ModItems {
   public static void registerItems() {
      HornyPotion.registerPotion();
      ItemAlliesLamp.init();
      ItemDragonStaff.init();
      ItemTribeEgg.init();
      ItemGalathCoin.init();
      ItemNpcEditorWand.init();
      ItemKoboldEgg.init();
      CampfireFireBlock.init();
      ItemLunaRod.init();
   }
}
