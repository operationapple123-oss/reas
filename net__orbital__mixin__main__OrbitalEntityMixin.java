package net.orbital.mixin.main;

import net.minecraft.class_1297;
import net.minecraft.class_1687;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public abstract class OrbitalEntityMixin {
   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$constantSkullSpeed(CallbackInfo ci) {
      if (((Object)this) instanceof class_1687 skull && skull.method_5797() != null && "orbital_skull".equals(skull.method_5797().getString())) {
         class_243 vel = skull.method_18798();
         if (vel.method_1027() > 0.0) {
            skull.method_18799(vel.method_1029().method_1021(1.25));
         }
      }
   }

   @Inject(method = "method_5659", at = @At("HEAD"), cancellable = true)
   private void orbital$protectSkullsFromExplosions(CallbackInfoReturnable<Boolean> cir) {
      if (((Object)this) instanceof class_1687 skull && skull.method_5797() != null && "orbital_skull".equals(skull.method_5797().getString())) {
         cir.setReturnValue(true);
      }
   }
}
