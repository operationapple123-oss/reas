package net.orbital.mixin.main;

import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2401;
import net.minecraft.class_2680;
import net.orbital.machine.OrbitalFlags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2401.class)
public class LeverBlockMixin {
   @Inject(method = "method_21846", at = @At("HEAD"), cancellable = true)
   private void orbital$stopBreezePull(class_2680 state, class_1937 level, class_2338 pos, class_1657 player, CallbackInfo ci) {
      if (OrbitalFlags.isBreezeExploding) {
         ci.cancel();
      }
   }
}
