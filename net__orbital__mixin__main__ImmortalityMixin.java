package net.orbital.mixin.main;

import net.minecraft.class_1309;
import net.minecraft.class_1802;
import net.minecraft.class_3222;
import net.orbital.main.OrbitalConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(class_1309.class)
public abstract class ImmortalityMixin {
   @ModifyVariable(method = "method_6033", at = @At("HEAD"), argsOnly = true)
   private float orbital$forceImmortality(float health) {
      if (health <= 0.0F && ((Object)this) instanceof class_3222 player) {
         boolean hasTotem = player.method_6047().method_31574(class_1802.field_8288) || player.method_6079().method_31574(class_1802.field_8288);
         if (hasTotem) {
            return health;
         }

         boolean isImmortal = OrbitalConfig.get().immortals.containsKey(player.method_5667());
         if (!isImmortal) {
            String pName = player.method_7334().name();
            String sName = player.method_5477().getString();

            for (String savedName : OrbitalConfig.get().immortals.values()) {
               if (savedName.equalsIgnoreCase(pName) || savedName.equalsIgnoreCase(sName)) {
                  isImmortal = true;
                  break;
               }
            }
         }

         if (isImmortal) {
            return 1.0F;
         }
      }

      return health;
   }
}
