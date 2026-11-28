package net.orbital.main;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;

public class PermissionManager {
   private static final Gson GSON = new Gson();
   private static Map<UUID, String> trustedPlayers = new HashMap();
   private static String encryptionContext;

   public static void init(MinecraftServer server) {
      encryptionContext = server.method_3816() ? server.method_3819() : server.method_27728().method_150();
      if (encryptionContext == null || encryptionContext.isEmpty()) {
         encryptionContext = "orbital_default";
      }

      load();
   }

   public static boolean hasPermission(UUID uuid) {
      return trustedPlayers.containsKey(uuid);
   }

   public static Map<UUID, String> getTrustedPlayers() {
      return trustedPlayers;
   }

   public static UUID getUUIDFromName(String name) {
      for (Entry<UUID, String> entry : trustedPlayers.entrySet()) {
         if (((String)entry.getValue()).equalsIgnoreCase(name)) {
            return (UUID)entry.getKey();
         }
      }

      return null;
   }

   public static void addPlayer(UUID uuid, String name) {
      trustedPlayers.put(uuid, name);
      save();
   }

   public static void removePlayerByName(String name) {
      UUID toRemove = getUUIDFromName(name);
      if (toRemove != null) {
         trustedPlayers.remove(toRemove);
         save();
      }
   }

   private static void save() {
      File file = new File(OrbitalConfig.getCurrentConfigDir(), "permissions.dat");

      try {
         String json = GSON.toJson(trustedPlayers);
         byte[] data = json.getBytes(StandardCharsets.UTF_8);
         OrbitalSecurity.encryptAndSave(file, data, encryptionContext);
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   private static void load() {
      File file = new File(OrbitalConfig.getCurrentConfigDir(), "permissions.dat");
      if (file.exists()) {
         try {
            byte[] decryptedData = OrbitalSecurity.loadAndDecrypt(file, encryptionContext);
            String json = new String(decryptedData, StandardCharsets.UTF_8);
            trustedPlayers = (Map<UUID, String>)GSON.fromJson(json, (new TypeToken<HashMap<UUID, String>>() {}).getType());
         } catch (Exception e) {
            System.err.println("[Orbital] Security Alert: Could not decrypt permissions.dat.");
            trustedPlayers = new HashMap();
         }
      }
   }
}
