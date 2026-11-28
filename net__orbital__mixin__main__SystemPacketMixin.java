package net.orbital.mixin.main;

import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_2596;
import net.minecraft.class_7439;
import net.minecraft.class_8609;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_8609.class)
public class SystemPacketMixin {
   @Inject(method = "method_14364", at = @At("HEAD"), cancellable = true)
   private void interceptSystemMessages(class_2596<?> packet, CallbackInfo ci) {
      if (OrbitalConfig.get().proximityMessages) {
         if (packet instanceof class_7439 chatPacket) {
            class_2561 message = chatPacket.comp_763();
            if (message.method_10851() instanceof class_2588 translatable) {
               String key = translatable.method_11022();
               if (key.startsWith("multiplayer.player.joined") || key.startsWith("multiplayer.player.left")) {
                  ci.cancel();
               }
            }
         }
      }
   }
}
