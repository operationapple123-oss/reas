package net.orbital.mixin.main;

import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_3324;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3222.class)
public class ServerPlayerMixin {
   @Redirect(method = "method_6078", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_3324;method_43514(Lnet/minecraft/class_2561;Z)V"))
   private void orbital$cancelGlobalDeathMessage(class_3324 instance, class_2561 message, boolean bypassHidden) {
      if (!OrbitalConfig.get().proximityMessages) {
         instance.method_43514(message, bypassHidden);
      }
   }

   @Inject(method = "method_14231", at = @At("HEAD"))
   private void orbital$detachHookOnDisconnect(CallbackInfo ci) {
      class_3222 player = (class_3222)(Object)this;
      if (player.field_7513 != null) {
         player.field_7513 = null;
      }
   }
}
