package net.orbital.main;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.AllowChatMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.class_124;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_2561;
import net.minecraft.class_2767;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public class Orbital implements ModInitializer {
   public static final String MOD_ID = "orbital";

   public void onInitialize() {
      System.out.println("Orbital Systems Online.");
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> {
         OrbitalConfig.load(server);
         PermissionManager.init(server);
         PlayerSettingsManager.load();
         System.out.println("Orbital+: Systems Initialized.");
      });
      CommandRegistrationCallback.EVENT
         .register((CommandRegistrationCallback)(dispatcher, registryAccess, environment) -> OrbitalStrike.registerCommands(dispatcher));
      ServerTickEvents.END_SERVER_TICK.register(OrbitalStrike::onServerTick);
      ServerLivingEntityEvents.AFTER_DEATH.register(this::onPlayerDeath);
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)server -> {
         System.out.println("Orbital: Saving player settings...");
         PlayerSettingsManager.save();
      });
      ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((AllowChatMessage)(message, sender, params) -> {
         OrbitalConfig config = OrbitalConfig.get();
         class_3218 level = sender.method_51469();
         class_2561 displayName = sender.method_5476();

         class_2561 vanillaStyledMessage = class_2561.method_43469("chat.type.text", new Object[]{displayName, message.method_46291()});
         if (config.proximityMessages) {
            this.broadcastProximity(level, sender, vanillaStyledMessage, config.proximityRange);
            return false;
         } else {
            level.method_8503().method_3760().method_43514(vanillaStyledMessage, false);
            return false;
         }
      });
      ServerPlayConnectionEvents.JOIN
         .register(
            (Join)(handler, sender, server) -> {
               if (OrbitalConfig.get().proximityMessages) {
                  class_3218 level = handler.field_14140.method_51469();
                  class_2561 msg = class_2561.method_43469("multiplayer.player.joined", new Object[]{handler.field_14140.method_5476()})
                     .method_27692(class_124.field_1054);
                  this.broadcastProximity(level, handler.field_14140, msg, OrbitalConfig.get().proximityRange);
               }
            }
         );
      ServerPlayConnectionEvents.DISCONNECT
         .register(
            (Disconnect)(handler, server) -> {
               if (OrbitalConfig.get().proximityMessages) {
                  class_3218 level = handler.field_14140.method_51469();
                  class_2561 msg = class_2561.method_43469("multiplayer.player.left", new Object[]{handler.field_14140.method_5476()})
                     .method_27692(class_124.field_1054);
                  this.broadcastProximity(level, handler.field_14140, msg, OrbitalConfig.get().proximityRange);
               }
            }
         );
   }

   private void onPlayerDeath(class_1309 entity, class_1282 source) {
      if (entity instanceof class_3222 player) {
         OrbitalConfig config = OrbitalConfig.get();
         class_3218 level = player.method_51469();
         class_2561 deathMessage = source.method_5506(player);
         double rangeSq = config.proximityRange * config.proximityRange;

         for (class_3222 other : level.method_18456()) {
            double distanceSq = other.method_5858(player);
            boolean inRange = distanceSq <= rangeSq;
            if (config.proximityMessages && inRange) {
               other.method_64398(deathMessage);
            }
         }
      }
   }

   private void broadcastProximity(class_3218 level, class_3222 origin, class_2561 message, int range) {
      double rangeSq = range * range;

      for (class_3222 other : level.method_18456()) {
         if (other == origin || other.method_5858(origin) <= rangeSq) {
            other.method_64398(message);
         }
      }
   }
}
