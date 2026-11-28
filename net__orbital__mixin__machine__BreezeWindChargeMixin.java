package net.orbital.mixin.machine;

import net.minecraft.class_243;
import net.minecraft.class_9238;
import net.orbital.machine.OrbitalFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_9238.class)
public class BreezeWindChargeMixin {
   @Inject(method = "method_55055", at = @At("HEAD"))
   private void orbital$startFlag(class_243 vec3, CallbackInfo ci) {
      OrbitalFlags.isBreezeExploding = true;
   }

   @Inject(method = "method_55055", at = @At("TAIL"))
   private void orbital$endFlag(class_243 vec3, CallbackInfo ci) {
      OrbitalFlags.isBreezeExploding = false;
   }
}
