package com.trolmastercard.sexmod.render.util;

import java.util.HashMap;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.IAnimatableModel;
import software.bernie.geckolib3.core.processor.AnimationProcessor;
import software.bernie.geckolib3.core.processor.IBone;

public class MappedAnimationProcessor<T extends IAnimatable> extends AnimationProcessor<T> {
   HashMap<String, IBone> boneMap = new HashMap<>();

   public MappedAnimationProcessor(IAnimatableModel iAnimatableModel) {
      super(iAnimatableModel);
   }

   @Override
   public IBone getBone(String string) {
      return this.boneMap.get(string);
   }

   @Override
   public void registerModelRenderer(IBone iBone) {
      super.registerModelRenderer(iBone);
      this.boneMap.put(iBone.getName(), iBone);
   }

   @Override
   public void clearModelRendererList() {
      super.clearModelRendererList();
      this.boneMap.clear();
   }
}
