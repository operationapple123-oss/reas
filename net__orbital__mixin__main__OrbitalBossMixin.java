package net.orbital.mixin.main;

import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import net.minecraft.class_3902;
import net.minecraft.class_4050;
import net.minecraft.class_4140;
import net.minecraft.class_7260;
import net.minecraft.class_8111;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class OrbitalBossMixin {
   @Mixin(class_1297.class)
   public static class EntityBossMixin {
      @Inject(method = "method_18380", at = @At("HEAD"), cancellable = true)
      private void orbital$preventDiggingPose(class_4050 pose, CallbackInfo ci) {
         class_1297 entity = (class_1297)(Object)this;
         if (pose == class_4050.field_38100 && entity.method_5752().contains("orbital_boss")) {
            ci.cancel();
         }
      }
   }

   @Mixin(class_1309.class)
   public static class LivingEntityBossMixin {
      @Inject(method = "method_64397", at = @At("HEAD"), cancellable = true)
      private void orbital$preventBossCramming(class_3218 level, class_1282 source, float amount, CallbackInfoReturnable<Boolean> cir) {
         class_1309 entity = (class_1309)(Object)this;
         if (entity.method_5752().contains("orbital_boss") && source.method_49708(class_8111.field_42341)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(class_7260.class)
   public static class WardenBossMixin {
      @Inject(method = "method_5773", at = @At("HEAD"))
      private void orbital$forceWardenCombat(CallbackInfo ci) {
         class_7260 warden = (class_7260)(Object)this;
         if (warden.method_5752().contains("orbital_boss")) {
            warden.method_18868().method_24525(class_4140.field_38103, class_3902.field_17274, 120000L);
            if (warden.field_6012 % 20 == 0 && warden.method_18868().method_18904(class_4140.field_22355).isEmpty()) {
               class_1657 target = warden.method_73183().method_18460(warden, 100.0);
               if (target != null && !target.method_68878() && !target.method_7325()) {
                  warden.method_18868().method_18878(class_4140.field_22355, target);
               }
            }
         }
      }
   }
}
