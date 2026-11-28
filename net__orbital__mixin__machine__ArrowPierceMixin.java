package net.orbital.mixin.machine;

import net.minecraft.class_1665;
import net.minecraft.class_3966;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1665.class)
public abstract class ArrowPierceMixin {
   @Shadow
   public abstract void method_7451(byte var1);

   @Inject(method = "method_7454", at = @At("HEAD"))
   private void orbital$infinitePierce(class_3966 result, CallbackInfo ci) {
      class_1665 arrow = (class_1665)(Object)this;
      if (BreezeMachineManager.isEntityInStripe(arrow.method_73183(), arrow.method_23317(), arrow.method_23321())) {
         this.method_7451((byte)127);
      }
   }

   @Inject(method = "method_7446", at = @At("HEAD"), cancellable = true)
   private void orbital$noDespawn(CallbackInfo ci) {
      class_1665 arrow = (class_1665)(Object)this;
      if (BreezeMachineManager.isEntityInStripe(arrow.method_73183(), arrow.method_23317(), arrow.method_23321())) {
         ci.cancel();
      }
   }

   @Inject(method = "method_5773", at = @At("HEAD"))
   private void orbital$makeInvincible(CallbackInfo ci) {
      class_1665 arrow = (class_1665)(Object)this;
      if (BreezeMachineManager.isEntityInStripe(arrow.method_73183(), arrow.method_23317(), arrow.method_23321())) {
         arrow.method_5684(true);
      }
   }
}
