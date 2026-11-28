package net.orbital.main;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_5218;
import net.minecraft.server.MinecraftServer;

public class OrbitalConfig {
   public OrbitalConfig.RodActivation rodActivation = OrbitalConfig.RodActivation.UNSTABLE;
   public boolean proximityMessages = false;
   public int proximityRange = 50;
   public boolean pearlDisappear = false;
   public boolean totemStasis = true;
   public boolean orbitalOwnership = false;
   public boolean performanceMode = false;
   public Map<UUID, String> immortals = new HashMap();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static OrbitalConfig INSTANCE;
   private static File currentConfigDir;

   public void reset() {
      this.rodActivation = OrbitalConfig.RodActivation.UNSTABLE;
      this.proximityMessages = false;
      this.proximityRange = 50;
      this.pearlDisappear = false;
      this.totemStasis = true;
      this.orbitalOwnership = false;
      this.performanceMode = false;
   }

   public static OrbitalConfig get() {
      if (INSTANCE == null) {
         INSTANCE = new OrbitalConfig();
      }

      return INSTANCE;
   }

   public static File getCurrentConfigDir() {
      return currentConfigDir;
   }

   public static void load(MinecraftServer server) {
      String subPath;
      if (server.method_3816()) {
         String ip = server.method_3819();
         if (ip == null || ip.isEmpty()) {
            ip = "dedicated_server";
         }

         subPath = "multiplayer/" + ip.replace(":", "_");
      } else {
         Path worldFolderPath = server.method_27050(class_5218.field_24188);
         Path normalizedPath = worldFolderPath.toAbsolutePath().normalize();
         String folderName = normalizedPath.getFileName().toString();
         subPath = "singleplayer/" + folderName;
      }

      Path configDirPath = FabricLoader.getInstance().getConfigDir().resolve("strike/config").resolve(subPath);
      currentConfigDir = configDirPath.toFile();
      if (!currentConfigDir.exists()) {
         currentConfigDir.mkdirs();
      }

      File configFile = new File(currentConfigDir, "config.json");
      if (configFile.exists()) {
         try {
            FileReader reader = new FileReader(configFile);

            try {
               INSTANCE = (OrbitalConfig)GSON.fromJson(reader, OrbitalConfig.class);
            } catch (Throwable var8) {
               try {
                  reader.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }

               throw var8;
            }

            reader.close();
         } catch (IOException e) {
            INSTANCE = new OrbitalConfig();
            e.printStackTrace();
         }

         if (INSTANCE == null) {
            INSTANCE = new OrbitalConfig();
         }
      } else {
         INSTANCE = new OrbitalConfig();
         save();
      }

      INSTANCE.rodActivation = OrbitalConfig.RodActivation.UNSTABLE;
      INSTANCE.orbitalOwnership = false;
      INSTANCE.proximityMessages = false;
      INSTANCE.pearlDisappear = false;
      INSTANCE.totemStasis = true;
   }

   public static void save() {
      if (currentConfigDir != null) {
         File configFile = new File(currentConfigDir, "config.json");

         try {
            FileWriter writer = new FileWriter(configFile);

            try {
               GSON.toJson(INSTANCE, writer);
            } catch (Throwable var5) {
               try {
                  writer.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }

               throw var5;
            }

            writer.close();
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
   }

   public enum RodActivation {
      VANILLA,
      UNSTABLE;
   }
}
