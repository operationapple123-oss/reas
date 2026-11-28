package net.orbital.mixin.main;

import net.minecraft.class_1263;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2350;
import net.minecraft.class_2614;
import net.minecraft.class_2615;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.orbital.main.OrbitalStrike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class GhostItemSecurityMixin {
   @Mixin(class_2614.class)
   public static class HopperSecurityMixin {
      @Inject(method = "method_11261", at = @At("HEAD"), cancellable = true)
      private static void orbital$preventHopperExtraction(
         class_2615 hopper, class_1263 container, int slot, class_2350 direction, CallbackInfoReturnable<Boolean> cir
      ) {
         class_1799 stack = container.method_5438(slot);
         if (!stack.method_7960()
            && ((class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461().method_10545("OrbitalGhost")) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(class_1542.class)
   public static class ItemEntitySecurityMixin {
      @Inject(method = "method_5773", at = @At("HEAD"))
      private void orbital$vaporizeGhostDrops(CallbackInfo ci) {
         class_1542 entity = (class_1542)(Object)this;
         class_1799 stack = entity.method_6983();
         if (!stack.method_7960()
            && ((class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461().method_10545("OrbitalGhost")) {
            entity.method_31472();
         }
      }
   }

   @Mixin(class_1735.class)
   public static class SlotPlaceSecurityMixin {
      @Inject(method = "method_7680", at = @At("HEAD"), cancellable = true)
      private void orbital$preventGhostItemReplace(class_1799 newStack, CallbackInfoReturnable<Boolean> cir) {
         class_1735 slot = (class_1735)(Object)this;
         if (slot.method_7681()) {
            class_1799 current = slot.method_7677();
            if (OrbitalStrike.isGhostItem(current)) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @Mixin(class_1735.class)
   public static class SlotSecurityMixin {
      @Inject(method = "method_7674", at = @At("HEAD"), cancellable = true)
      private void orbital$preventGhostItemPickup(class_1657 player, CallbackInfoReturnable<Boolean> cir) {
         class_1735 slot = (class_1735)(Object)this;
         if (slot.method_7681()) {
            class_1799 stack = slot.method_7677();
            if (((class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461().method_10545("OrbitalGhost")) {
               cir.setReturnValue(false);
            }
         }
      }
   }
}
