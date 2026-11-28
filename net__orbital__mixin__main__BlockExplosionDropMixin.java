package net.orbital.mixin.main;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1927;
import net.minecraft.class_2248;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_2248.class)
public class BlockExplosionDropMixin {
   @Inject(method = "method_9533", at = @At("HEAD"), cancellable = true)
   private void orbital$limitExplosionDrops(class_1927 explosion, CallbackInfoReturnable<Boolean> cir) {
      if (OrbitalConfig.get().performanceMode && ThreadLocalRandom.current().nextFloat() > 0.01F) {
         cir.setReturnValue(false);
      }
   }
}
