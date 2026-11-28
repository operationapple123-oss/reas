package net.orbital.mixin.main;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1541;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_1937.class_7867;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1541.class)
public abstract class OrbitalTntMixin {
   @Inject(method = "method_6971", at = @At("HEAD"), cancellable = true)
   private void orbital$customOscExplosion(CallbackInfo ci) {
      class_1541 tnt = (class_1541)(Object)this;
      if (tnt.method_5752().contains("orbital_tnt")) {
         float customPower = 4.0F;
         float customDamage = 1.0F;
         double ex = tnt.method_23317();
         double ey = tnt.method_23323(0.0625);
         double ez = tnt.method_23321();

         for (String tag : tnt.method_5752()) {
            if (tag.startsWith("orbital_power_")) {
               try {
                  customPower = Float.parseFloat(tag.substring(14));
               } catch (Exception var27) {
               }
            }

            if (tag.startsWith("orbital_damage_")) {
               try {
                  customDamage = Float.parseFloat(tag.substring(15));
               } catch (Exception var26) {
               }
            }

            if (tag.startsWith("opx_")) {
               try {
                  ex = Double.parseDouble(tag.substring(4));
               } catch (Exception var25) {
               }
            }

            if (tag.startsWith("opy_")) {
               try {
                  ey = Double.parseDouble(tag.substring(4));
               } catch (Exception var24) {
               }
            }

            if (tag.startsWith("opz_")) {
               try {
                  ez = Double.parseDouble(tag.substring(4));
               } catch (Exception var23) {
               }
            }
         }

         if (customPower != 4.0F || customDamage > 1.0F || tnt.method_5752().contains("orbital_proxy")) {
            ci.cancel();
            class_243 center = new class_243(ex, ey, ez);
            float blockPower = customPower != 4.0F ? customPower : 4.0F;
            float radius2 = blockPower * 2.0F;
            tnt.method_73183().method_8437(null, ex, ey, ez, blockPower, class_7867.field_40891);
            if (customDamage > 1.0F) {
               class_238 box = new class_238(ex - radius2, ey - radius2, ez - radius2, ex + radius2, ey + radius2, ez + radius2);

               for (class_1297 e : tnt.method_73183().method_8335(tnt, box)) {
                  if (e instanceof class_1309 && e.method_5805() && !e.method_5655()) {
                     double dist = Math.sqrt(e.method_5707(center)) / radius2;
                     if (dist <= 1.0) {
                        double impact = 1.0 - dist;
                        float baseDamage = (int)((impact * impact + impact) / 2.0 * 7.0 * radius2 + 1.0);
                        float bonusDamage = baseDamage * (customDamage - 1.0F);
                        if (bonusDamage > 0.0F) {
                           e.method_64419(tnt.method_48923().method_48819((class_1297)null, (class_1297)null), bonusDamage);
                        }
                     }
                  }
               }
            }

            tnt.method_31472();
         }
      }
   }
}
