package net.orbital.mixin.machine.TimeWarpMixins;

import net.minecraft.class_1297;
import net.minecraft.class_1665;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2669;
import net.minecraft.class_2680;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2669.class)
public class TimeWarpPistonMixin {
   @Unique
   private static final ThreadLocal<Boolean> orbital$isExtraTicking = ThreadLocal.withInitial(() -> false);

   @Inject(method = "method_31707", at = @At("TAIL"))
   private static void orbital$hyperTickPiston(class_1937 level, class_2338 pos, class_2680 state, class_2669 blockEntity, CallbackInfo ci) {
      if (!level.method_8608() && !(Boolean)orbital$isExtraTicking.get()) {
         int extraTicks = BreezeMachineManager.calculateExtraTicks(level, pos.method_10263(), pos.method_10260());
         if (extraTicks > 0) {
            orbital$isExtraTicking.set(true);

            for (int i = 0; i < extraTicks; i++) {
               if (!blockEntity.method_11015()) {
                  class_2669.method_31707(level, pos, state, blockEntity);
               }
            }

            if (!blockEntity.method_11015()
               && blockEntity.method_11501()
               && blockEntity.method_11498() == class_2350.field_11036
               && blockEntity.method_11495().method_27852(class_2246.field_10030)) {
               class_238 box = new class_238(pos).method_989(0.0, 1.0, 0.0).method_1014(0.5);

               for (class_1297 entity : level.method_8335((class_1297)null, box)) {
                  if (entity instanceof class_1665 arrow) {
                     arrow.method_18800(arrow.method_18798().field_1352, 1.2, arrow.method_18798().field_1350);
                     arrow.field_6037 = true;
                     arrow.method_24830(false);
                  }
               }
            }

            orbital$isExtraTicking.set(false);
         }
      }
   }
}
