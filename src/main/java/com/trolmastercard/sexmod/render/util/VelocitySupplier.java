package com.trolmastercard.sexmod.render.util;

import com.trolmastercard.sexmod.entity.GirlEntity;
import net.minecraft.util.math.Vec3d;

@FunctionalInterface
public interface VelocitySupplier {
   Vec3d getVelocity(GirlEntity var1);
}
