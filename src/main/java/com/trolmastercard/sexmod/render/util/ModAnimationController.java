package com.trolmastercard.sexmod.render.util;

import java.util.function.Function;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.controller.AnimationController.IAnimationPredicate;
import software.bernie.geckolib3.core.easing.EasingType;

public class ModAnimationController<T extends IAnimatable> extends AnimationController<T> {
   public ModAnimationController(T t, String string, float f, IAnimationPredicate<T> iAnimationPredicate) {
      super((T)t, string, f, iAnimationPredicate);
   }

   public ModAnimationController(T t, String string, float f, EasingType easingType, IAnimationPredicate<T> iAnimationPredicate) {
      super((T)t, string, f, easingType, iAnimationPredicate);
   }

   public ModAnimationController(T t, String string, float f, Function<Double, Double> function, IAnimationPredicate<T> iAnimationPredicate) {
      super((T)t, string, f, function, iAnimationPredicate);
   }
}
