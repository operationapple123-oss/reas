package net.orbital.mixin.machine.TimeWarpMixins;

import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2614;
import net.minecraft.class_2680;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2614.class)
public class TimeWarpHopperMixin {
   @Unique
   private static final ThreadLocal<Boolean> orbital$isExtraTicking = ThreadLocal.withInitial(() -> false);

   @Inject(method = "method_31692", at = @At("TAIL"))
   private static void orbital$hyperTickHopper(class_1937 level, class_2338 pos, class_2680 state, class_2614 blockEntity, CallbackInfo ci) {
      if (!level.method_8608() && !(Boolean)orbital$isExtraTicking.get()) {
         int extraTicks = BreezeMachineManager.calculateExtraTicks(level, pos.method_10263(), pos.method_10260());
         if (extraTicks > 0) {
            orbital$isExtraTicking.set(true);

            for (int i = 0; i < extraTicks; i++) {
               if (!blockEntity.method_11015()) {
                  class_2614.method_31692(level, pos, state, blockEntity);
               }
            }

            orbital$isExtraTicking.set(false);
         }
      }
   }
}
