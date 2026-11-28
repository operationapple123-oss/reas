package net.orbital.mixin.machine.TimeWarpMixins;

import net.minecraft.class_10225;
import net.minecraft.class_1937;
import net.minecraft.class_1953;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_10225.class)
public interface TimeWarpRedstoneMixin {
   @Inject(method = "method_64311", at = @At("HEAD"), cancellable = true)
   default void orbital$fastForwardTickWithPriority(class_2338 pos, class_2248 block, int delay, class_1953 priority, CallbackInfo ci) {
      if (((Object)this) instanceof class_1937 level) {
         double speedMult = BreezeMachineManager.getCurrentSpeedFactor(level, pos.method_10263(), pos.method_10260());
         if (speedMult > 1.0) {
            int fastDelay = Math.max(1, (int)(delay / speedMult));
            if (fastDelay < delay) {
               ci.cancel();
               class_10225 self = (class_10225)(Object)this;
               self.method_8397().method_39363(self.method_39284(pos, block, fastDelay, priority));
            }
         }
      }
   }

   @Inject(method = "method_64310", at = @At("HEAD"), cancellable = true)
   default void orbital$fastForwardTickSimple(class_2338 pos, class_2248 block, int delay, CallbackInfo ci) {
      if (((Object)this) instanceof class_1937 level) {
         double speedMult = BreezeMachineManager.getCurrentSpeedFactor(level, pos.method_10263(), pos.method_10260());
         if (speedMult > 1.0) {
            int fastDelay = Math.max(1, (int)(delay / speedMult));
            if (fastDelay < delay) {
               ci.cancel();
               class_10225 self = (class_10225)(Object)this;
               self.method_8397().method_39363(self.method_39283(pos, block, fastDelay));
            }
         }
      }
   }
}
