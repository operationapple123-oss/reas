package net.orbital.mixin.machine;

import net.minecraft.class_1297;
import net.minecraft.class_1531;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class ArmorStandMixin {
   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$breezeTick(CallbackInfo ci) {
      if (((Object)this) instanceof class_1531 stand && !stand.method_73183().method_8608() && stand.method_5752().contains("breeze_machine_indicator")) {
         BreezeMachineManager.tickStand(stand);
      }
   }
}
