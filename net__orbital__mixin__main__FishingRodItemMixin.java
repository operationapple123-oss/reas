package net.orbital.mixin.main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1536;
import net.minecraft.class_1657;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2743;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3468;
import net.minecraft.class_5712;
import net.minecraft.class_9238;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.minecraft.server.MinecraftServer;
import net.orbital.accessor.OrbitalHookAccessor;
import net.orbital.machine.BreezeMachineManager;
import net.orbital.main.GlobalHooks;
import net.orbital.main.OrbitalConfig;
import net.orbital.main.OrbitalStrike;
import net.orbital.main.PlayerSettingsManager;
import net.orbital.main.OrbitalConfig.RodActivation;
import net.orbital.main.OrbitalStrike.RemoteLink;
import net.orbital.main.PlayerSettingsManager.PlayerSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1787.class)
public class FishingRodItemMixin {
   @Inject(method = "method_7836", at = @At("HEAD"), cancellable = true)
   private void orbital$use(class_1937 level, class_1657 player, class_1268 hand, CallbackInfoReturnable<class_1269> cir) {
      if (level.method_8608()) {
         cir.setReturnValue(class_1269.field_5812);
      } else if (player instanceof class_3222 serverPlayer) {
         class_1799 stack = player.method_5998(hand);
         RodActivation mode = OrbitalConfig.get().rodActivation;
         UUID rodUUID = this.getOrAssignRodID(stack);
         if (mode == RodActivation.VANILLA) {
            this.handleVanillaMode(serverPlayer, stack, hand, rodUUID, cir);
         } else {
            this.handleUnstableMode(serverPlayer, stack, hand, rodUUID, cir);
         }
      }
   }

   @Unique
   private void handleVanillaMode(class_3222 player, class_1799 stack, class_1268 hand, UUID rodUUID, CallbackInfoReturnable<class_1269> cir) {
      RemoteLink link = OrbitalStrike.getRemoteLink(rodUUID);
      boolean isOrbital = OrbitalStrike.hasRodMode(stack) || link != null;
      boolean isInfinite = OrbitalStrike.isInfinite(stack);
      String mode = link != null ? link.mode() : OrbitalStrike.getRodMode(stack);
      boolean isMafia = "mafia".equals(mode);
      if (isOrbital) {
         this.performOrbitalMode(player, stack, player.method_51469(), null, rodUUID);
         if (link == null && !isInfinite && !isMafia) {
            OrbitalStrike.removeRodMode(stack);
         }

         if (!isInfinite) {
            this.damageRod(stack, player, hand, 4);
         }

         this.playRetrieveSound(player.method_51469(), player);
         player.method_23667(hand, true);
         if (link != null) {
            OrbitalStrike.clearRemoteLink(rodUUID);
         }

         cir.setReturnValue(class_1269.field_5812);
      } else {
         if (player.field_7513 != null) {
            class_1536 bobber = player.field_7513;
            int damage = 0;
            if (bobber.method_26957() != null) {
               damage = 3;
            } else if (bobber.method_24828()) {
               damage = 2;
            }

            if (bobber instanceof OrbitalHookAccessor acc) {
               acc.orbital$markForRemoval();
            }

            bobber.method_6957(stack);
            if (!isInfinite) {
               this.damageRod(stack, player, hand, damage);
            }

            this.playRetrieveSound(player.method_51469(), player);
            if (link != null) {
               OrbitalStrike.clearRemoteLink(rodUUID);
            }

            cir.setReturnValue(class_1269.field_5812);
         } else {
            this.performCast(player.method_51469(), player, stack, null);
            cir.setReturnValue(class_1269.field_5812);
         }
      }
   }

   @Unique
   private void handleUnstableMode(class_3222 player, class_1799 stack, class_1268 hand, UUID rodUUID, CallbackInfoReturnable<class_1269> cir) {
      List<class_1536> globalBobbers = GlobalHooks.getAllBobbersForRod(rodUUID, player.method_51469().method_8503().method_3738());
      List<class_1536> nearbyBobbers = this.getBobbersViaRaycast(player, rodUUID);
      Set<class_1536> allAccessibleBobbers = new HashSet(globalBobbers);
      allAccessibleBobbers.addAll(nearbyBobbers);
      boolean shouldCast = nearbyBobbers.isEmpty();
      if (shouldCast) {
         this.performCast(player.method_51469(), player, stack, rodUUID);
         cir.setReturnValue(class_1269.field_5812);
      } else {
         RemoteLink link = OrbitalStrike.getRemoteLink(rodUUID);
         boolean isOrbital = OrbitalStrike.hasRodMode(stack) || link != null;
         boolean orbitalAttempted = false;
         boolean anyHooked = false;
         boolean anyOnGround = false;

         for (class_1536 bobber : allAccessibleBobbers) {
            if (bobber.method_26957() != null) {
               anyHooked = true;
            }

            if (bobber.method_24828()) {
               anyOnGround = true;
            }

            if (isOrbital) {
               if (!orbitalAttempted && bobber.method_73183() instanceof class_3218 sl) {
                  this.performOrbitalMode(player, stack, sl, bobber, rodUUID);
                  orbitalAttempted = true;
               }
            } else {
               int dmg = 0;
               if (bobber.method_26957() != null) {
                  dmg = 5;
               } else if (bobber.method_24828() || allAccessibleBobbers.size() > 1) {
                  dmg = 4;
               }

               if (bobber instanceof OrbitalHookAccessor acc) {
                  acc.orbital$markForRemoval();
               }

               bobber.method_6957(stack);
               if (dmg > 0) {
                  this.damageRod(stack, player, hand, dmg);
               }

               player.method_7339(class_3468.field_15391, 1);
            }

            if (bobber instanceof OrbitalHookAccessor acc) {
               acc.orbital$markForRemoval();
            }

            bobber.method_31472();
            if (player.field_7513 == bobber) {
               player.field_7513 = null;
            }
         }

         boolean isInfinite = OrbitalStrike.isInfinite(stack);
         String mode = link != null ? link.mode() : OrbitalStrike.getRodMode(stack);
         boolean isMafia = "mafia".equals(mode);
         if (isOrbital && orbitalAttempted) {
            if (link == null && !isInfinite && !isMafia) {
               OrbitalStrike.removeRodMode(stack);
            }

            int dmg = 0;
            if (!isMafia) {
               dmg = 4;
               if (anyHooked) {
                  dmg = 5;
               }
            } else if (anyHooked) {
               dmg = 5;
            } else if (anyOnGround) {
               dmg = 4;
            }

            if (dmg > 0 && !isInfinite) {
               this.damageRod(stack, player, hand, dmg);
            }

            player.method_23667(hand, true);
            if (link != null) {
               OrbitalStrike.clearRemoteLink(rodUUID);
            }
         }

         this.playRetrieveSound(player.method_51469(), player);
         player.method_32876(class_5712.field_28146);
         cir.setReturnValue(class_1269.field_5812);
      }
   }

   @Unique
   private boolean performOrbitalMode(class_3222 player, class_1799 stack, class_3218 level, class_1536 contextHook, UUID rodUUID) {
      String mode = OrbitalStrike.getRodMode(stack);
      String remoteMachinePos = null;
      RemoteLink link = OrbitalStrike.getRemoteLink(rodUUID);
      if (link != null) {
         mode = link.mode();
         remoteMachinePos = link.pos();
      }

      if (mode == null) {
         return false;
      }

      if ("stasis".equals(mode)) {
         return OrbitalStrike.performStasis(level, player, stack);
      }

      if ("mafia".equals(mode)) {
         List<class_1536> allBobbers = new ArrayList();
         if (contextHook != null) {
            allBobbers.addAll(GlobalHooks.getAllBobbersForRod(rodUUID, level.method_8503().method_3738()));
         } else if (player.field_7513 != null) {
            allBobbers.add(player.field_7513);
         }

         for (class_1536 bobber : allBobbers) {
            if (bobber.method_26957() instanceof class_3222 targetPlayer) {
               double voidY = level.method_31607() - 4.0;
               targetPlayer.method_5859(targetPlayer.method_23317(), voidY, targetPlayer.method_23321());
               level.method_43128(
                  null, targetPlayer.method_23317(), voidY, targetPlayer.method_23321(), class_3417.field_46945, class_3419.field_15248, 1.0F, 1.0F
               );
               targetPlayer.method_18800(0.0, -15.0, 0.0);
               targetPlayer.field_6037 = true;
               targetPlayer.field_13987.method_14364(new class_2743(targetPlayer));

               for (int i = 0; i < 200; i++) {
                  class_9238 charge = new class_9238(class_1299.field_49075, level);
                  double ox = (level.field_9229.method_43058() - 0.5) * 1.5;
                  double oz = (level.field_9229.method_43058() - 0.5) * 1.5;
                  charge.method_5814(targetPlayer.method_23317() + ox, voidY + 3.0, targetPlayer.method_23321() + oz);
                  charge.method_18800(0.0, -4.0, 0.0);
                  level.method_8649(charge);
               }
            }
         }

         return true;
      } else if ("thorns_machine".equals(mode)) {
         List<UUID> targets = OrbitalStrike.getUuidTargets(stack, "OrbitalThornsTargets");
         if (!targets.isEmpty()) {
            List<class_3222> victims = new ArrayList();

            for (UUID id : targets) {
               class_3222 targetPlayer = level.method_8503().method_3760().method_14602(id);
               if (targetPlayer != null && targetPlayer.method_5805()) {
                  victims.add(targetPlayer);
               }
            }

            if (!victims.isEmpty()) {
               PlayerSettings s = PlayerSettingsManager.get(player);
               OrbitalStrike.startThornsSession(level, victims, s.thornsDelay, s.thornsInterval);
            }
         }

         return true;
      } else {
         if (!List.of("stab", "nuke", "remote_stab", "remote_nuke", "wolf", "railgun", "wither", "boss").contains(mode)) {
            return false;
         }

         class_3218 strikeLevel = level;
         class_1657 targeter = player;
         boolean isRemote = "remote_stab".equals(mode) || "remote_nuke".equals(mode);
         boolean checkOwner = OrbitalConfig.get().orbitalOwnership || isRemote;
         if (checkOwner) {
            String ownerStr = (String)((class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302))
               .method_57461()
               .method_10558("OrbitalOwner")
               .orElse("");
            if (!ownerStr.isEmpty()) {
               try {
                  UUID ownerId = UUID.fromString(ownerStr);
                  class_3222 trueOwner = level.method_8503().method_3760().method_14602(ownerId);
                  if (trueOwner != null && trueOwner.method_5805()) {
                     targeter = trueOwner;
                     strikeLevel = trueOwner.method_51469();
                  }
               } catch (Exception var21) {
               }
            }
         }

         if (isRemote) {
            if (!BreezeMachineManager.isStrikeReady(level, player)) {
               return false;
            }

            class_1657 arrowOwner = BreezeMachineManager.getMachineArrowOwner(level);
            if (arrowOwner != null && arrowOwner.method_5805()) {
               targeter = arrowOwner;
               if (arrowOwner.method_73183() instanceof class_3218 sl) {
                  strikeLevel = sl;
               }
            }
         }

         class_243 targetPos = OrbitalStrike.getTargetPos(strikeLevel, targeter);
         if (targetPos == null) {
            if ("railgun".equals(mode)) {
               targetPos = targeter.method_33571().method_1019(targeter.method_5720().method_1021(100.0));
            } else {
               if (!"wolf".equals(mode) && !"boss".equals(mode)) {
                  return true;
               }

               targetPos = targeter.method_73189();
            }
         }

         if (isRemote) {
            if (remoteMachinePos != null) {
               String[] parts = remoteMachinePos.split(",");
               if (parts.length == 3) {
                  int chunkX = Integer.parseInt(parts[0]) >> 4;
                  int chunkZ = Integer.parseInt(parts[2]) >> 4;
                  if (level.method_8393(chunkX, chunkZ)) {
                     return false;
                  }
               }
            }

            if ("remote_stab".equals(mode)) {
               OrbitalStrike.performStabAt(strikeLevel, player, targetPos);
            }

            if ("remote_nuke".equals(mode)) {
               OrbitalStrike.performNukeAt(strikeLevel, player, targetPos);
            }

            return true;
         } else {
            switch (mode) {
               case "stab":
                  OrbitalStrike.performStabAt(strikeLevel, player, targetPos);
                  break;
               case "nuke":
                  OrbitalStrike.performNukeAt(strikeLevel, player, targetPos);
                  break;
               case "wolf":
                  OrbitalStrike.performWolfSummon(strikeLevel, player, PlayerSettingsManager.get(player).wolfAmount, targetPos);
                  break;
               case "railgun":
                  OrbitalStrike.performArrowCannonAt(strikeLevel, player, targetPos);
                  break;
               case "wither":
                  OrbitalStrike.performWitherCannonAt(strikeLevel, player, targetPos);
                  break;
               case "boss":
                  OrbitalStrike.performBossCannonAt(strikeLevel, player, targetPos);
            }

            return true;
         }
      }
   }

   @Unique
   private List<class_1536> getBobbersViaRaycast(class_3222 player, UUID rodUUID) {
      if (player.method_51469() instanceof class_3218 serverLevel) {
         MinecraftServer server = serverLevel.method_8503();
         int simDist = server.method_3760().method_38651();
         if (simDist <= 0) {
            simDist = 10;
         }

         int radius = simDist * 16;
         return player.method_51469()
            .method_8390(
               class_1536.class,
               player.method_5829().method_1014(radius),
               h -> h.method_6947() == player && h instanceof OrbitalHookAccessor && rodUUID.equals(((OrbitalHookAccessor)h).orbital$getRodUUID())
            );
      } else {
         return Collections.emptyList();
      }
   }

   @Unique
   private void performCast(class_1937 level, class_3222 player, class_1799 stack, UUID rodUUID) {
      this.playCastSound(level, player);
      class_1536 newHook = new class_1536(player, level, 0, 0);
      if (rodUUID != null) {
         ((OrbitalHookAccessor)newHook).orbital$setRodUUID(rodUUID);
      }

      level.method_8649(newHook);
      player.method_7259(class_3468.field_15372.method_14956(stack.method_7909()));
      player.method_32876(class_5712.field_28145);
   }

   @Unique
   private UUID getOrAssignRodID(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      if (tag.method_10545("OrbitalIDMost")) {
         long most = (Long)tag.method_10537("OrbitalIDMost").orElse(0L);
         long least = (Long)tag.method_10537("OrbitalIDLeast").orElse(0L);
         return new UUID(most, least);
      } else {
         UUID newID = UUID.randomUUID();
         tag.method_10544("OrbitalIDMost", newID.getMostSignificantBits());
         tag.method_10544("OrbitalIDLeast", newID.getLeastSignificantBits());
         stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
         return newID;
      }
   }

   @Unique
   private void playRetrieveSound(class_1937 level, class_1657 player) {
      level.method_43128(
         null,
         player.method_23317(),
         player.method_23318(),
         player.method_23321(),
         class_3417.field_15093,
         class_3419.field_15254,
         1.0F,
         0.4F / (level.field_9229.method_43057() * 0.4F + 0.8F)
      );
   }

   @Unique
   private void playCastSound(class_1937 level, class_1657 player) {
      level.method_43128(
         null,
         player.method_23317(),
         player.method_23318(),
         player.method_23321(),
         class_3417.field_14596,
         class_3419.field_15254,
         0.5F,
         0.4F / (level.field_9229.method_43057() * 0.4F + 0.8F)
      );
   }

   @Unique
   private void damageRod(class_1799 stack, class_3222 player, class_1268 hand, int amount) {
      UUID rodId = this.getOrAssignRodID(stack);
      stack.method_7956(amount, player.method_51469(), player, item -> {
         player.method_20235(item, hand == class_1268.field_5808 ? class_1304.field_6173 : class_1304.field_6171);
         if (rodId != null) {
            GlobalHooks.destroyAllBobbers(rodId, player.method_51469().method_8503().method_3738());
         }
      });
   }
}
