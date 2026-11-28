package net.orbital.mixin.main;

import java.util.UUID;
import net.minecraft.class_1657;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3719;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.orbital.main.OrbitalConfig;
import net.orbital.main.OrbitalStrike;
import net.orbital.main.PlayerSettingsManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1703.class)
public abstract class StasisUIInterceptionMixin {
   @Inject(method = "method_7593", at = @At("HEAD"), cancellable = true)
   private void orbital$simulateUpdateSuppression(int slotId, int button, class_1713 clickType, class_1657 player, CallbackInfo ci) {
      if (!player.method_73183().method_8608() && slotId >= 0) {
         if (OrbitalConfig.get().totemStasis) {
            class_1703 menu = (class_1703)(Object)this;
            if (slotId < menu.field_7761.size()) {
               class_1735 slot = (class_1735)menu.field_7761.get(slotId);
               class_1799 cursorStack = menu.method_34255();
               if (cursorStack.method_31574(class_1802.field_8288)
                  && !slot.method_7681()
                  && clickType == class_1713.field_7790
                  && slot.field_7871 instanceof class_3719 barrel) {
                  class_2338 pos = barrel.method_11016();
                  class_3218 level = (class_3218)barrel.method_10997();
                  if (!level.method_49803(pos)) {
                     return;
                  }

                  class_1799 ghostTotem = cursorStack.method_7972();
                  ghostTotem.method_7939(1);
                  class_9279 data = (class_9279)ghostTotem.method_58695(class_9334.field_49628, class_9279.field_49302);
                  class_2487 tag = data.method_57461();
                  tag.method_10556("OrbitalGhost", true);
                  tag.method_10582("OrbitalGhostOwner", player.method_5667().toString());
                  ghostTotem.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
                  slot.method_7673(ghostTotem);
                  UUID totemId = OrbitalStrike.getOrAssignTotemID(cursorStack);
                  String loc = level.method_27983().method_29177().toString() + "," + pos.method_10263() + "," + pos.method_10264() + "," + pos.method_10260();
                  PlayerSettingsManager.barrelLinks.put(totemId, loc);
                  PlayerSettingsManager.save();
                  ci.cancel();
               }
            }
         }
      }
   }
}
