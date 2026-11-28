package net.orbital.mixin.main;

import net.minecraft.class_12279;
import net.minecraft.class_1684;
import net.minecraft.class_1928;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_1684.class)
public class ThrownEnderpearlMixin {
   @Redirect(
      method = "method_5773",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1928;method_76185(Lnet/minecraft/class_12279;)Ljava/lang/Object;")
   )
   private Object orbital$forcePearlVanishRuleFalse(class_1928 rules, class_12279<?> rule) {
      return rule == class_1928.field_46176 ? OrbitalConfig.get().pearlDisappear : rules.method_76185(rule);
   }
}
