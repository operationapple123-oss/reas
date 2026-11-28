package net.orbital.mixin.main;

import net.minecraft.class_1299;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1299.class)
public class EntityTypeMixin {
   @Inject(method = "method_5893", at = @At("HEAD"), cancellable = true)
   private void orbital$forceSerializeBobbers(CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this == class_1299.field_6103) {
         cir.setReturnValue(true);
      }
   }
}
