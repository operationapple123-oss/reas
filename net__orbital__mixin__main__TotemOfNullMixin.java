package net.orbital.mixin.main;

import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import net.orbital.main.OrbitalStrike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1309.class)
public abstract class TotemOfNullMixin {
   @Inject(method = "method_6095", at = @At("HEAD"))
   private void orbital$onTotemPop(class_1282 damageSource, CallbackInfoReturnable<Boolean> cir) {
      if (((Object)this) instanceof class_3222 player) {
         class_1799 mainHand = player.method_5998(class_1268.field_5808);
         class_1799 offHand = player.method_5998(class_1268.field_5810);
         class_1799 activeNull = null;
         class_1799 activeStasis = null;
         if (mainHand.method_31574(class_1802.field_8288)) {
            if (OrbitalStrike.isNullTotem(mainHand)) {
               activeNull = mainHand;
            }

            if (OrbitalStrike.isStasisTotem(mainHand)) {
               activeStasis = mainHand;
            }
         }

         if (offHand.method_31574(class_1802.field_8288)) {
            if (OrbitalStrike.isNullTotem(offHand)) {
               activeNull = offHand;
            }

            if (OrbitalStrike.isStasisTotem(offHand)) {
               activeStasis = offHand;
            }
         }

         if (activeNull != null) {
            OrbitalStrike.activateNullTotem(player, activeNull);
         }

         if (activeStasis != null) {
            OrbitalStrike.activateStasisTotem(player, activeStasis);
         }

         MinecraftServer server = null;
         if (player.method_51469() instanceof class_3218 sl) {
            server = sl.method_8503();
         }

         if (server != null) {
            if (mainHand.method_31574(class_1802.field_8288)) {
               OrbitalStrike.checkAndUnlinkTotem(server, mainHand);
            }

            if (offHand.method_31574(class_1802.field_8288)) {
               OrbitalStrike.checkAndUnlinkTotem(server, offHand);
            }
         }
      }
   }
}
