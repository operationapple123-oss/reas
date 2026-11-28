package net.orbital.mixin.main;

import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1297.class_5529;
import net.orbital.main.GlobalHooks;
import net.orbital.main.OrbitalStrike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public abstract class ItemEntityDestructionMixin {
   @Inject(method = "method_5650", at = @At("HEAD"))
   private void orbital$onItemDestroyed(class_5529 reason, CallbackInfo ci) {
      if (((Object)this) instanceof class_1542 item) {
         if (item.method_73183().method_8608()) {
            return;
         }

         if (reason == class_5529.field_26998 || reason == class_5529.field_26999) {
            class_1799 stack = item.method_6983();
            if (!stack.method_7960() && stack.method_7909() instanceof class_1787) {
               UUID rodId = OrbitalStrike.getRodUUID(stack);
               if (rodId != null) {
                  GlobalHooks.destroyAllBobbers(rodId, item.method_73183().method_8503().method_3738());
               }
            }

            if (!stack.method_7960() && stack.method_31574(class_1802.field_8288)) {
               OrbitalStrike.checkAndUnlinkTotem(item.method_73183().method_8503(), stack);
            }
         }
      }
   }
}
