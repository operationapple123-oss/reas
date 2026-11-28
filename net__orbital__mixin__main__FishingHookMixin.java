package net.orbital.mixin.main;

import java.util.UUID;
import net.minecraft.class_11368;
import net.minecraft.class_11372;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1536;
import net.minecraft.class_1657;
import net.minecraft.class_1676;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.minecraft.class_1297.class_5529;
import net.orbital.accessor.OrbitalHookAccessor;
import net.orbital.machine.OrbitalMachineValidator;
import net.orbital.main.GlobalHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1536.class)
public abstract class FishingHookMixin extends class_1297 implements OrbitalHookAccessor {
   @Unique
   private UUID orbitalRodUUID;
   @Unique
   private boolean orbital$authorizedRemoval = false;
   @Unique
   private class_1923 orbital$forcedChunk;
   @Shadow
   private class_1297 field_7165;
   @Unique
   private UUID orbital$restoredHookedEntity;
   @Unique
   private boolean orbital$escapedSimDist = false;
   @Unique
   private boolean orbital$wasHolding = true;
   @Unique
   private boolean orbital$machineScanned = false;

   @Shadow
   public abstract class_1657 method_6947();

   public FishingHookMixin(class_1299<?> entityType, class_1937 level) {
      super(entityType, level);
   }

   @Unique
   public boolean save(class_2487 tag) {
      if (this.orbitalRodUUID != null) {
         if (this.method_31481()) {
            return false;
         }

         String id = this.method_5653();
         if (id == null) {
            return false;
         }

         tag.method_10582("id", id);
         return this.save(tag);
      } else {
         return false;
      }
   }

   @Unique
   private void orbital$manageChunkLoad(boolean enable) {
      if (!this.method_73183().method_8608() && this.method_73183() instanceof class_3218 serverLevel) {
         if (this.orbital$forcedChunk != null) {
            serverLevel.method_17988(this.orbital$forcedChunk.field_9181, this.orbital$forcedChunk.field_9180, false);
            this.orbital$forcedChunk = null;
         }

         if (enable) {
            class_1923 currentPos = this.method_31476();
            serverLevel.method_17988(currentPos.field_9181, currentPos.field_9180, true);
            this.orbital$forcedChunk = currentPos;
         }
      }
   }

   @Inject(method = "method_5773", at = @At("HEAD"), cancellable = true)
   private void orbital$safeTick(CallbackInfo ci) {
      if (!this.method_73183().method_8608() && this.orbitalRodUUID != null) {
         class_1657 owner = this.method_6947();
         if (owner == null || this.orbital$escapedSimDist) {
            this.orbital$escapedSimDist = true;
            this.orbital$wasHolding = false;
            ((class_1676)(Object)this).method_7432(null);
            if (owner != null && owner.field_7513 == (Object)this) {
               owner.field_7513 = null;
            }

            if (!this.method_5767()) {
               this.method_5648(true);
               this.field_64356 = true;
            }

            super.method_5773();
            if (this.orbital$forcedChunk == null || !this.orbital$forcedChunk.equals(this.method_31476())) {
               this.orbital$manageChunkLoad(true);
            }

            ci.cancel();
            return;
         }

         if (owner.field_7513 != (Object)this) {
            owner.field_7513 = (class_1536)(Object)this;
         }
      }
   }

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$dynamicVisibility(CallbackInfo ci) {
      if (!this.method_73183().method_8608() && this.orbitalRodUUID != null) {
         class_1657 owner = this.method_6947();
         if (owner != null && owner.method_5805()) {
            boolean isHolding = this.orbital$matchesRod(owner.method_6047(), this.orbitalRodUUID)
               || this.orbital$matchesRod(owner.method_6079(), this.orbitalRodUUID);
            boolean shouldBeInvisible = !isHolding || this.orbital$escapedSimDist;
            if (this.method_5767() != shouldBeInvisible) {
               this.method_5648(shouldBeInvisible);
               this.field_64356 = true;
            }
         }
      }
   }

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$unequipDeathCheck(CallbackInfo ci) {
      if (!this.method_73183().method_8608() && this.orbitalRodUUID != null) {
         class_1657 owner = this.method_6947();
         if (owner != null && owner.method_5805()) {
            boolean isHolding = this.orbital$matchesRod(owner.method_6047(), this.orbitalRodUUID)
               || this.orbital$matchesRod(owner.method_6079(), this.orbitalRodUUID);
            boolean inSameDim = owner.method_73183() == this.method_73183();
            int simDist = this.method_73183().method_8503().method_3760().method_38651();
            if (simDist <= 0) {
               simDist = 10;
            }

            double maxDistSqr = simDist * 16.0 * (simDist * 16.0);
            boolean inSimDist = inSameDim && this.method_5858(owner) <= maxDistSqr;
            if (!inSimDist) {
               this.orbital$escapedSimDist = true;
               ((class_1676)(Object)this).method_7432(null);
               if (owner.field_7513 == (Object)this) {
                  owner.field_7513 = null;
               }
            }

            if (!isHolding) {
               if (this.field_7165 != null) {
                  this.orbital$markForRemoval();
                  this.method_31472();
                  return;
               }

               if (this.orbital$wasHolding && inSimDist && !this.orbital$escapedSimDist) {
                  this.orbital$markForRemoval();
                  this.method_31472();
                  return;
               }
            }

            this.orbital$wasHolding = isHolding;
         }
      }
   }

   @Unique
   private boolean orbital$matchesRod(class_1799 stack, UUID targetId) {
      if (!stack.method_7960() && stack.method_7909() instanceof class_1787) {
         class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
         class_2487 tag = data.method_57461();
         if (tag.method_10545("OrbitalIDMost") && tag.method_10545("OrbitalIDLeast")) {
            long most = (Long)tag.method_10537("OrbitalIDMost").orElse(0L);
            long least = (Long)tag.method_10537("OrbitalIDLeast").orElse(0L);
            return new UUID(most, least).equals(targetId);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Inject(method = "method_5652", at = @At("TAIL"))
   private void orbital$saveData(class_11372 valueOutput, CallbackInfo ci) {
      if (this.orbitalRodUUID != null) {
         valueOutput.method_71466("OrbitalUUIDMost", this.orbitalRodUUID.getMostSignificantBits());
         valueOutput.method_71466("OrbitalUUIDLeast", this.orbitalRodUUID.getLeastSignificantBits());
         valueOutput.method_71472("OrbitalEscapedSim", this.orbital$escapedSimDist);
         if (this.field_7165 != null) {
            valueOutput.method_71466("OrbitalHookMost", this.field_7165.method_5667().getMostSignificantBits());
            valueOutput.method_71466("OrbitalHookLeast", this.field_7165.method_5667().getLeastSignificantBits());
         }
      }
   }

   @Inject(method = "method_5749", at = @At("TAIL"))
   private void orbital$readData(class_11368 valueInput, CallbackInfo ci) {
      long most = valueInput.method_71425("OrbitalUUIDMost", 0L);
      long least = valueInput.method_71425("OrbitalUUIDLeast", 0L);
      if (most != 0L || least != 0L) {
         this.orbitalRodUUID = new UUID(most, least);
         this.orbital$escapedSimDist = valueInput.method_71433("OrbitalEscapedSim", false);
         this.orbital$wasHolding = false;
         long hookMost = valueInput.method_71425("OrbitalHookMost", 0L);
         long hookLeast = valueInput.method_71425("OrbitalHookLeast", 0L);
         if (hookMost != 0L || hookLeast != 0L) {
            this.orbital$restoredHookedEntity = new UUID(hookMost, hookLeast);
         }

         GlobalHooks.register(this.orbitalRodUUID, this.method_5667());
         this.orbital$manageChunkLoad(true);
      }
   }

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$restoreHookedEntity(CallbackInfo ci) {
      if (!this.method_73183().method_8608()
         && this.orbital$restoredHookedEntity != null
         && this.field_7165 == null
         && this.method_73183() instanceof class_3218 sl) {
         class_1297 target = sl.method_66347(this.orbital$restoredHookedEntity);
         if (target != null) {
            this.field_7165 = target;
            this.orbital$restoredHookedEntity = null;
         }
      }
   }

   @Inject(method = "method_6959", at = @At("HEAD"), cancellable = true)
   private void orbital$preventDespawn(class_1657 player, CallbackInfoReturnable<Boolean> cir) {
      if (this.orbitalRodUUID != null) {
         cir.setReturnValue(false);
      }
   }

   @Redirect(method = "method_5773", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_1536;method_31472()V"))
   private void orbital$preventDiscardOnTick(class_1536 instance) {
      if (this.orbitalRodUUID == null) {
         instance.method_31472();
      }
   }

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$tickChunkCheck(CallbackInfo ci) {
      if (!this.method_73183().method_8608() && this.orbitalRodUUID != null) {
         class_1923 current = this.method_31476();
         if (this.orbital$forcedChunk == null || !this.orbital$forcedChunk.equals(current)) {
            this.orbital$manageChunkLoad(true);
         }
      }
   }

   @Inject(method = "method_5650", at = @At("HEAD"), cancellable = true)
   private void orbital$guardRemoval(class_5529 reason, CallbackInfo ci) {
      if (this.orbitalRodUUID != null) {
         if (reason == class_5529.field_27000 || reason == class_5529.field_27001) {
            this.orbital$escapedSimDist = true;
            return;
         }

         if (reason == class_5529.field_26999 && !this.orbital$authorizedRemoval) {
            ci.cancel();
         }
      }
   }

   @Inject(method = "method_5650", at = @At("HEAD"))
   private void orbital$onRemove(class_5529 reason, CallbackInfo ci) {
      if (!this.method_73183().method_8608() && this.orbitalRodUUID != null && reason.method_31486()) {
         GlobalHooks.unregister(this.orbitalRodUUID, this.method_5667());
         this.orbital$manageChunkLoad(false);
      }
   }

   @Inject(method = "method_5773", at = @At("TAIL"))
   private void orbital$machineDetection(CallbackInfo ci) {
      if (!this.method_73183().method_8608() && !this.orbital$machineScanned && (this.method_24828() || this.method_18798().method_1027() < 0.01)) {
         this.orbital$machineScanned = true;
         class_2338 pos = this.method_24515();
         if (this.method_73183().method_8320(pos).method_27852(class_2246.field_10484)) {
            class_1657 owner = this.method_6947();
            if (owner != null) {
               OrbitalMachineValidator.attemptLink((class_3218)this.method_73183(), pos, owner);
            }
         }
      }
   }

   @Override
   public void orbital$setRodUUID(UUID uuid) {
      this.orbitalRodUUID = uuid;
      if (uuid != null && !this.method_73183().method_8608()) {
         GlobalHooks.register(uuid, this.method_5667());
         this.orbital$manageChunkLoad(true);
      }
   }

   @Override
   public UUID orbital$getRodUUID() {
      return this.orbitalRodUUID;
   }

   @Override
   public void orbital$markForRemoval() {
      this.orbital$authorizedRemoval = true;
   }
}
