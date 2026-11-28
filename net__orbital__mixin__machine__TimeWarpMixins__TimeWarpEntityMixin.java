package net.orbital.mixin.machine.TimeWarpMixins;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public abstract class TimeWarpEntityMixin {
   @Unique
   private boolean orbital$isTimeWarpTicking = false;

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$multiTick(CallbackInfo ci) {
      class_1297 entity = (class_1297)(Object)this;
      if (!entity.method_73183().method_8608() && !(entity instanceof class_1657) && !this.orbital$isTimeWarpTicking) {
         int extraTicks = BreezeMachineManager.calculateExtraTicks(entity.method_73183(), entity.method_23317(), entity.method_23321());
         if (extraTicks > 0) {
            this.orbital$isTimeWarpTicking = true;

            for (int i = 0; i < extraTicks; i++) {
               try {
                  if (entity.method_31481()) {
                     break;
                  }

                  entity.method_5773();
               } catch (Exception var6) {
               }
            }

            this.orbital$isTimeWarpTicking = false;
         }
      }
   }

   @Inject(method = "method_5659", at = @At("HEAD"), cancellable = true)
   private void orbital$ignoreWindChargeKnockback(CallbackInfoReturnable<Boolean> cir) {
      class_1297 entity = (class_1297)(Object)this;
      if (entity instanceof class_1665 && BreezeMachineManager.isEntityInStripe(entity.method_73183(), entity.method_23317(), entity.method_23321())) {
         cir.setReturnValue(true);
      }
   }
}
