package net.orbital.machine;

import java.util.List;
import java.util.UUID;
import net.minecraft.class_1657;
import net.minecraft.class_1694;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.orbital.main.OrbitalStrike;

public class OrbitalMachineValidator {
   public static void attemptLink(class_3218 level, class_2338 platePos, class_1657 player) {
      class_2338 centerPos = platePos.method_10069(16, 0, -48);
      int obsidian = 0;
      int activatorRail = 0;
      int observer = 0;
      int glass = 0;
      int redstone = 0;

      for (int x = -37; x <= 37; x++) {
         for (int y = -37; y <= 37; y++) {
            for (int z = -37; z <= 37; z++) {
               class_2248 b = level.method_8320(centerPos.method_10069(x, y, z)).method_26204();
               if (b == class_2246.field_10540) {
                  obsidian++;
               } else if (b == class_2246.field_10546) {
                  activatorRail++;
               } else if (b == class_2246.field_10282) {
                  observer++;
               } else if (b == class_2246.field_10033) {
                  glass++;
               } else if (b == class_2246.field_10091) {
                  redstone++;
               }
            }
         }
      }

      boolean passed = obsidian >= 1485 && activatorRail >= 648 && observer >= 645 && glass >= 491 && redstone >= 408;
      if (passed) {
         class_2338 cartPos = platePos.method_10069(-3, 14, -32);
         class_238 searchBox = new class_238(cartPos).method_1014(2.0);
         List<class_1694> carts = level.method_18467(class_1694.class, searchBox);
         String modeFound = null;

         for (class_1694 cart : carts) {
            for (int i = 0; i < cart.method_5439(); i++) {
               class_1799 item = cart.method_5438(i);
               if (item.method_31574(class_1802.field_22016)) {
                  modeFound = "remote_stab";
                  break;
               }

               if (item.method_31574(class_1802.field_16539)) {
                  modeFound = "remote_nuke";
                  break;
               }
            }

            if (modeFound != null) {
               break;
            }
         }

         if (modeFound != null) {
            class_1799 rod = player.method_6047();
            boolean isMainHand = rod.method_7909() instanceof class_1787;
            if (!isMainHand) {
               rod = player.method_6079();
            }

            if (rod.method_7909() instanceof class_1787) {
               class_9279 data = (class_9279)rod.method_58695(class_9334.field_49628, class_9279.field_49302);
               class_2487 tag = data.method_57461();
               if (tag.method_10545("OrbitalIDMost")) {
                  long most = (Long)tag.method_10537("OrbitalIDMost").orElse(0L);
                  long least = (Long)tag.method_10537("OrbitalIDLeast").orElse(0L);
                  UUID rodUUID = new UUID(most, least);
                  String linkString = centerPos.method_10263() + "," + centerPos.method_10264() + "," + centerPos.method_10260();
                  OrbitalStrike.setRemoteLink(rodUUID, modeFound, linkString);
               }
            }
         }
      }
   }
}
