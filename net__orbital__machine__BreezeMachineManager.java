package net.orbital.machine;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_1923;
import net.minecraft.class_1928;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2761;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5321;
import net.minecraft.class_9238;

public class BreezeMachineManager {
   private static final Map<UUID, BreezeMachineManager.MachineData> machines = new HashMap();
   private static long lastProcessedTick = -1L;
   private static long fakeTime = 0L;
   private static final Map<UUID, Double> playerVisualTimeMap = new HashMap();
   private static final Map<UUID, class_243> playerLastPos = new HashMap();
   public static final int SPEED_FACTOR = 8;
   public static final double FADE_RADIUS = 20.0;

   public static class_1657 getMachineArrowOwner(class_3218 level) {
      if (machines.isEmpty()) {
         return null;
      }

      long now = System.currentTimeMillis();

      for (BreezeMachineManager.MachineData data : machines.values()) {
         if (data.centerPos != null) {
            boolean isAlive = now - data.lastTickTimestamp < 1000L;
            if (isAlive && data.isValid && data.isPowered) {
               class_238 box = new class_238(
                  data.centerPos.method_10263() - 0.2,
                  data.centerPos.method_10264() - 20.0,
                  data.centerPos.method_10260() - 0.2,
                  data.centerPos.method_10263() + 1.2,
                  data.centerPos.method_10264() + 20.0,
                  data.centerPos.method_10260() + 1.2
               );

               for (class_1665 arrow : level.method_18467(class_1665.class, box)) {
                  if (arrow.method_24921() instanceof class_1657 owner) {
                     return owner;
                  }
               }
            }
         }
      }

      return null;
   }

   public static double getDilationFactor(class_1937 level, double x, double z) {
      long now = System.currentTimeMillis();
      double maxFactor = 0.0;
      class_5321<class_1937> currentDim = level.method_27983();

      for (BreezeMachineManager.MachineData data : machines.values()) {
         if (data.dimension == currentDim && data.isPowered && data.isValid && data.centerPos != null && now - data.lastTickTimestamp < 1000L) {
            double cx = data.centerPos.method_10263();
            double cz = data.centerPos.method_10260();
            double minX = cx - 11100.0;
            double maxX = cx + 10.0;
            double minZ = cz - 125.0;
            double maxZ = cz + 125.0;
            double dx = Math.max(0.0, Math.max(minX - x, x - maxX));
            double dz = Math.max(0.0, Math.max(minZ - z, z - maxZ));
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist <= 0.0) {
               return 1.0;
            }

            if (dist < 20.0) {
               double factor = 1.0 - dist / 20.0;
               factor = factor * factor * (3.0 - 2.0 * factor);
               maxFactor = Math.max(maxFactor, factor);
            }
         }
      }

      return maxFactor;
   }

   public static int calculateExtraTicks(class_1937 level, double x, double z) {
      double factor = getDilationFactor(level, x, z);
      if (factor <= 0.0) {
         return 0;
      }

      double targetExtra = 7.0 * factor;
      int guaranteed = (int)targetExtra;
      double chance = targetExtra - guaranteed;
      return guaranteed + (Math.random() < chance ? 1 : 0);
   }

   public static double getCurrentSpeedFactor(class_1937 level, double x, double z) {
      return 1.0 + 7.0 * getDilationFactor(level, x, z);
   }

   public static boolean isEntityInStripe(class_1937 level, double x, double z) {
      return getDilationFactor(level, x, z) > 0.0;
   }

   public static void tickStand(class_1531 stand) {
      if (stand.method_73183() instanceof class_3218 level) {
         UUID var8 = stand.method_5667();
         BreezeMachineManager.MachineData data = (BreezeMachineManager.MachineData)machines.computeIfAbsent(var8, k -> new BreezeMachineManager.MachineData());
         data.dimension = level.method_27983();
         data.tickCounter++;
         data.lastTickTimestamp = System.currentTimeMillis();
         if (data.leverPos == null || !(level.method_8320(data.leverPos).method_26204() instanceof class_2401)) {
            data.leverPos = findLever(level, stand.method_24515());
            if (data.leverPos == null) {
               data.isValid = false;
               data.isPowered = false;
               return;
            }

            data.centerPos = data.leverPos.method_10069(-2, -10, 1);
         }

         if (data.centerPos != null) {
            int cx = data.centerPos.method_10263() >> 4;
            int cz = data.centerPos.method_10260() >> 4;
            if (!level.method_17984().contains(class_1923.method_8331(cx, cz))) {
               for (int x = -1; x <= 1; x++) {
                  for (int z = -1; z <= 1; z++) {
                     level.method_17988(cx + x, cz + z, true);
                  }
               }
            }
         }

         boolean currentlyPowered = !(Boolean)level.method_8320(data.leverPos).method_11654(class_2401.field_11265);
         if (currentlyPowered != data.isPowered && currentlyPowered) {
            data.isValid = validateMachine(level, data.centerPos);
         }

         data.isPowered = currentlyPowered;
         if (data.isPowered && data.isValid) {
            if (data.tickCounter % 125 == 0) {
               class_9238 charge = new class_9238(class_1299.field_49075, level);
               charge.method_5814(data.centerPos.method_10263() + 0.5, data.centerPos.method_10264() + 0.5, data.centerPos.method_10260() + 0.5);
               level.method_8649(charge);
            }

            if (data.tickCounter % 1900 == 0) {
               class_238 killBox = new class_238(data.centerPos).method_1014(75.0);
               level.method_18467(class_9238.class, killBox).forEach(class_1297::method_31472);
            }
         }

         long currentTick = level.method_75260();
         if (currentTick != lastProcessedTick) {
            lastProcessedTick = currentTick;
            processSmartTimeDilation(level);
         }
      }
   }

   private static void processSmartTimeDilation(class_3218 level) {
      long now = System.currentTimeMillis();
      boolean arrayActive = machines.values().stream().anyMatch(d -> d.isPowered && d.isValid && now - d.lastTickTimestamp < 1000L);
      boolean daylightCycle = (Boolean)level.method_64395().method_76185(class_1928.field_19396);
      if (arrayActive) {
         fakeTime += 50L;
      }

      long realTime = level.method_8532();

      for (class_3222 player : level.method_18456()) {
         UUID pid = player.method_5667();
         double factor = getDilationFactor(level, player.method_23317(), player.method_23321());
         double currentVisual = (Double)playerVisualTimeMap.getOrDefault(pid, (double)realTime);
         long forwardGap = (fakeTime - realTime) % 24000L;
         if (forwardGap < 0L) {
            forwardGap += 24000L;
         }

         double targetVisual = realTime + forwardGap * factor;
         class_243 currentPos = player.method_73189();
         class_243 lastPos = (class_243)playerLastPos.getOrDefault(pid, currentPos);
         if (currentPos.method_1025(lastPos) > 500.0) {
            currentVisual = targetVisual;
         }

         playerLastPos.put(pid, currentPos);
         double distance = (targetVisual - currentVisual) % 24000.0;
         if (distance < 0.0) {
            distance += 24000.0;
         }

         if (distance > 1.0 && distance < 23900.0) {
            double transitionSpeed = arrayActive ? 50.0 : 75.0;
            currentVisual += Math.min(transitionSpeed, distance);
            playerVisualTimeMap.put(pid, currentVisual);
            player.field_13987.method_14364(new class_2761(level.method_75260(), (long)currentVisual, daylightCycle));
         } else if (factor == 0.0 && !arrayActive) {
            playerVisualTimeMap.remove(pid);
            player.field_13987.method_14364(new class_2761(level.method_75260(), realTime, daylightCycle));
         } else {
            playerVisualTimeMap.put(pid, targetVisual);
            player.field_13987.method_14364(new class_2761(level.method_75260(), (long)targetVisual, daylightCycle));
         }
      }
   }

   private static class_2338 findLever(class_3218 level, class_2338 standPos) {
      class_2338 closestLever = null;
      double closestDist = Double.MAX_VALUE;

      for (class_2338 pos : class_2338.method_10097(standPos.method_10069(-25, -25, -25), standPos.method_10069(25, 25, 25))) {
         if (level.method_8320(pos).method_26204() instanceof class_2401) {
            double dist = pos.method_10262(standPos);
            if (dist < closestDist) {
               closestLever = pos.method_10062();
               closestDist = dist;
            }
         }
      }

      return closestLever;
   }

   private static boolean validateMachine(class_3218 level, class_2338 centerPos) {
      int glass = 0;
      int activatorRail = 0;
      int observer = 0;
      int plates = 0;

      for (int x = -50; x <= 50; x++) {
         for (int y = -50; y <= 50; y++) {
            for (int z = -50; z <= 50; z++) {
               class_2248 b = level.method_8320(centerPos.method_10069(x, y, z)).method_26204();
               if (b == class_2246.field_10033) {
                  glass++;
               } else if (b == class_2246.field_10546) {
                  activatorRail++;
               } else if (b == class_2246.field_10282) {
                  observer++;
               } else if (b == class_2246.field_10484) {
                  plates++;
               }
            }
         }
      }

      return glass >= 3066 && activatorRail >= 2452 && observer >= 476 && plates >= 112;
   }

   public static boolean isStrikeReady(class_3218 level, class_1657 player) {
      if (machines.isEmpty()) {
         return false;
      }

      long now = System.currentTimeMillis();

      for (BreezeMachineManager.MachineData data : machines.values()) {
         if (data.centerPos != null) {
            boolean isAlive = now - data.lastTickTimestamp < 1000L;
            if (isAlive && data.isValid && data.isPowered) {
               class_238 box = new class_238(
                  data.centerPos.method_10263() - 0.2,
                  data.centerPos.method_10264() - 20.0,
                  data.centerPos.method_10260() - 0.2,
                  data.centerPos.method_10263() + 1.2,
                  data.centerPos.method_10264() + 20.0,
                  data.centerPos.method_10260() + 1.2
               );
               if (!level.method_18467(class_1665.class, box).isEmpty()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static class MachineData {
      public class_2338 leverPos = null;
      public class_2338 centerPos = null;
      public class_5321<class_1937> dimension = null;
      public boolean isValid = false;
      public boolean isPowered = false;
      public boolean isChunkForced = false;
      public int tickCounter = 0;
      public long lastValidationTime = 0L;
      public long lastTickTimestamp = 0L;
   }
}
