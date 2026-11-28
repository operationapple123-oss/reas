package net.orbital.main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_1536;
import net.minecraft.class_3218;
import net.orbital.accessor.OrbitalHookAccessor;

public class GlobalHooks {
   private static final Map<UUID, Set<UUID>> rodToBobbers = new ConcurrentHashMap();

   public static void register(UUID rodId, UUID bobberId) {
      ((Set)rodToBobbers.computeIfAbsent(rodId, k -> Collections.synchronizedSet(new HashSet()))).add(bobberId);
   }

   public static void unregister(UUID rodId, UUID bobberId) {
      if (rodToBobbers.containsKey(rodId)) {
         ((Set)rodToBobbers.get(rodId)).remove(bobberId);
      }
   }

   public static List<class_1536> getAllBobbersForRod(UUID rodId, Iterable<class_3218> levels) {
      List<class_1536> found = new ArrayList();
      Set<UUID> targetIDs = (Set<UUID>)rodToBobbers.get(rodId);
      if (targetIDs != null && !targetIDs.isEmpty()) {
         for (class_3218 level : levels) {
            for (UUID bobberId : targetIDs) {
               if (level.method_66347(bobberId) instanceof class_1536 hook) {
                  found.add(hook);
               }
            }
         }

         return found;
      } else {
         return found;
      }
   }

   public static void destroyAllBobbers(UUID rodId, Iterable<class_3218> levels) {
      if (rodId != null) {
         for (class_1536 bobber : getAllBobbersForRod(rodId, levels)) {
            if (bobber instanceof OrbitalHookAccessor acc) {
               acc.orbital$markForRemoval();
            }

            bobber.method_31472();
            if (bobber.method_73183() instanceof class_3218 sl) {
               sl.method_14178().method_18753(bobber);
            }
         }

         rodToBobbers.remove(rodId);
      }
   }
}
