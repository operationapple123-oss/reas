package net.orbital.mixin.machine.TimeWarpMixins;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_5562;
import net.orbital.machine.BreezeMachineManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1937.class)
public abstract class TimeWarpBlockEntityMixin {
   @Shadow
   @Final
   protected List<class_5562> field_27082;
   @Unique
   private final ThreadLocal<Boolean> orbital$isHyperTicking = ThreadLocal.withInitial(() -> false);

   @Inject(method = "method_18471", at = @At("TAIL"))
   private void orbital$hyperTickMachines(CallbackInfo ci) {
      class_1937 level = (class_1937)(Object)this;
      if (!level.method_8608() && !(Boolean)this.orbital$isHyperTicking.get()) {
         this.orbital$isHyperTicking.set(true);

         for (class_5562 ticker : new ArrayList<class_5562>(this.field_27082)) {
            if (!ticker.method_31704()) {
               class_2338 pos = ticker.method_31705();
               if (pos != null) {
                  int extraTicks = BreezeMachineManager.calculateExtraTicks(level, pos.method_10263(), pos.method_10260());

                  for (int i = 0; i < extraTicks; i++) {
                     if (!ticker.method_31704()) {
                        ticker.method_31703();
                     }
                  }
               }
            }
         }

         this.orbital$isHyperTicking.set(false);
      }
   }
}
