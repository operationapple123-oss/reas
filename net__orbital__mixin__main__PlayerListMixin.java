package net.orbital.mixin.main;

import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_3324;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3324.class)
public class PlayerListMixin {
   @Inject(method = "method_43514", at = @At("HEAD"), cancellable = true)
   private void filterGlobalMessages(class_2561 message, boolean overlay, CallbackInfo ci) {
      if (OrbitalConfig.get().proximityMessages && message.method_10851() instanceof class_2588 translatable) {
         String key = translatable.method_11022();
         if (key.startsWith("multiplayer.player.joined") || key.startsWith("multiplayer.player.left")) {
            ci.cancel();
         }
      }
   }
}
