package com.trolmastercard.sexmod.item.renderer;

import com.trolmastercard.sexmod.command.DevDebugCommands;
import com.trolmastercard.sexmod.item.ItemWinchester;
import com.trolmastercard.sexmod.model.geo.WinchesterGeoModel;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib3.geo.render.built.GeoCube;
import software.bernie.geckolib3.renderers.geo.GeoItemRenderer;
import com.trolmastercard.sexmod.render.util.JigglePhysicsHelper;
import javax.vecmath.Tuple3f;
import javax.vecmath.Tuple4f;
import javax.vecmath.Vector3f;
import javax.vecmath.Vector4f;
import software.bernie.geckolib3.geo.render.built.GeoQuad;
import software.bernie.geckolib3.geo.render.built.GeoVertex;

public class WinchesterItemRenderer extends GeoItemRenderer<ItemWinchester> {
   static final Vec3d UP_VECTOR = new Vec3d(0.0, 1.0, 0.0);

   public WinchesterItemRenderer() {
      super(new WinchesterGeoModel());
   }

   public void render(ItemWinchester itemWinchester, ItemStack itemStack) {
      if (DevDebugCommands.devFloats[0] == 0.0F) {
         GL11.glDisable(2896);
      }

      super.render(itemWinchester, itemStack);
      GL11.glEnable(2896);
   }

   @Override
   public void renderCube(BufferBuilder bufferBuilder, GeoCube geoCube, float f, float f2, float f3, float f4) {
       MATRIX_STACK.moveToPivot(geoCube);
       MATRIX_STACK.rotate(geoCube);
       MATRIX_STACK.moveBackFromPivot(geoCube);
       for (GeoQuad geoQuad : geoCube.quads) {
           if (geoQuad == null) {
               continue;
           }

           Vector3f vector3f = new Vector3f((float)geoQuad.normal.getX(), (float)geoQuad.normal.getY(), (float)geoQuad.normal.getZ());
           MATRIX_STACK.getNormalMatrix().transform((Tuple3f)vector3f);
           if (geoCube.size.y == 0.0f || geoCube.size.z == 0.0f) {
              if (vector3f.getX() < 0.0f) {
                 vector3f.x *= -1.0f;
              }
           }

           if (geoCube.size.x == 0.0f || geoCube.size.z == 0.0f) {
              if (vector3f.getY() < 0.0f) {
                 vector3f.y *= -1.0f;
              }
           }

           if (geoCube.size.x == 0.0f || geoCube.size.y == 0.0f) {
              if (vector3f.getZ() < 0.0f) {
                 vector3f.z *= -1.0f;
              }
           }

           Vec3d vec3d = DevDebugCommands.devFloats[0] == 0.0f ? JigglePhysicsHelper.computeTint(new Vec3d(f, f2, f3), vector3f, UP_VECTOR) : new Vec3d(f, f2, f3);

           for (GeoVertex geoVertex : geoQuad.vertices) {
               Vector4f vector4f = new Vector4f(geoVertex.position.getX(), geoVertex.position.getY(), geoVertex.position.getZ(), 1.0f);
               MATRIX_STACK.getModelMatrix().transform((Tuple4f)vector4f);
               bufferBuilder.pos(vector4f.getX(), vector4f.getY(), vector4f.getZ()).tex(geoVertex.textureU, geoVertex.textureV).color((float)vec3d.x, (float)vec3d.y, (float)vec3d.z, f4).normal(vector3f.getX(), vector3f.getY(), vector3f.getZ()).endVertex();
           }
       }
   }

}
