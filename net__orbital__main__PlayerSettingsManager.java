package net.orbital.main;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_3222;
import net.orbital.main.OrbitalStrike.RemoteLink;

public class PlayerSettingsManager {
   public static final Map<UUID, RemoteLink> remoteLinks = new HashMap();
   public static final UUID COMMAND_BLOCK_UUID = UUID.nameUUIDFromBytes("OrbitalCommandBlock".getBytes());
   public static final Map<UUID, Map<String, PlayerSettingsManager.PlayerSettings>> presets = new HashMap();
   public static final Map<UUID, String> barrelLinks = new HashMap();
   private static final Map<UUID, PlayerSettingsManager.PlayerSettings> settingsMap = new HashMap();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String SECRET = "OrbitalSystemSecureKey_TargetLock_2026";

   public static void set(UUID uuid, PlayerSettingsManager.PlayerSettings settings) {
      settingsMap.put(uuid, settings);
   }

   public static PlayerSettingsManager.PlayerSettings get(class_3222 player) {
      return get(player.method_5667());
   }

   public static PlayerSettingsManager.PlayerSettings get(UUID uuid) {
      return (PlayerSettingsManager.PlayerSettings)settingsMap.computeIfAbsent(uuid, k -> new PlayerSettingsManager.PlayerSettings());
   }

   public static void save() {
      File dir = OrbitalConfig.getCurrentConfigDir();
      if (dir != null) {
         File file = new File(dir, "ps.dat");

         try {
            PlayerSettingsManager.SaveData data = new PlayerSettingsManager.SaveData();
            data.players = settingsMap;
            data.links = remoteLinks;
            data.barrelLinks = barrelLinks;
            String json = GSON.toJson(data);
            byte[] encrypted = encrypt(json);
            FileOutputStream fos = new FileOutputStream(file);

            try {
               fos.write(encrypted);
            } catch (Throwable var9) {
               try {
                  fos.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }

               throw var9;
            }

            fos.close();
         } catch (Exception e) {
            System.err.println("Orbital: Failed to save encrypted player settings.");
            e.printStackTrace();
         }
      }
   }

   public static void load() {
      File dir = OrbitalConfig.getCurrentConfigDir();
      if (dir != null && dir.exists()) {
         File file = new File(dir, "ps.dat");
         if (file.exists()) {
            try {
               FileInputStream fis = new FileInputStream(file);

               byte[] fileBytes;
               try {
                  fileBytes = fis.readAllBytes();
               } catch (Throwable var7) {
                  try {
                     fis.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }

                  throw var7;
               }

               fis.close();
               if (fileBytes.length == 0) {
                  return;
               }

               String json = decrypt(fileBytes);
               PlayerSettingsManager.SaveData loaded = (PlayerSettingsManager.SaveData)GSON.fromJson(json, PlayerSettingsManager.SaveData.class);
               if (loaded != null) {
                  if (loaded.players != null) {
                     settingsMap.clear();
                     settingsMap.putAll(loaded.players);
                  }

                  if (loaded.links != null) {
                     remoteLinks.clear();
                     remoteLinks.putAll(loaded.links);
                  }

                  if (loaded.barrelLinks != null) {
                     barrelLinks.clear();
                     barrelLinks.putAll(loaded.barrelLinks);
                  }
               }

               System.out.println("Orbital: Loaded " + settingsMap.size() + " settings and " + remoteLinks.size() + " machine links.");
            } catch (Exception e) {
               System.err.println("Orbital: Failed to load player settings.");
               file.renameTo(new File(dir, "ps.dat.corrupt"));
            }

            loadPresets();
         }
      }
   }

   private static SecretKey getSecretKey() throws Exception {
      MessageDigest sha = MessageDigest.getInstance("SHA-256");
      byte[] key = sha.digest("OrbitalSystemSecureKey_TargetLock_2026".getBytes(StandardCharsets.UTF_8));
      return new SecretKeySpec(key, "AES");
   }

   public static void savePresets() {
      File configDir = FabricLoader.getInstance().getConfigDir().resolve("orbital").toFile();
      if (!configDir.exists()) {
         configDir.mkdirs();
      }

      try {
         FileWriter writer = new FileWriter(new File(configDir, "presets.json"));

         try {
            GSON.toJson(presets, writer);
         } catch (Throwable var5) {
            try {
               writer.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }

            throw var5;
         }

         writer.close();
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   public static void loadPresets() {
      File configDir = FabricLoader.getInstance().getConfigDir().resolve("orbital").toFile();
      File presetFile = new File(configDir, "presets.json");
      if (presetFile.exists()) {
         try {
            FileReader reader = new FileReader(presetFile);

            try {
               Type type = (new TypeToken<Map<UUID, Map<String, PlayerSettingsManager.PlayerSettings>>>() {}).getType();
               Map<UUID, Map<String, PlayerSettingsManager.PlayerSettings>> loaded = (Map<UUID, Map<String, PlayerSettingsManager.PlayerSettings>>)GSON.fromJson(
                  reader, type
               );
               if (loaded != null) {
                  presets.putAll(loaded);
               }
            } catch (Throwable var6) {
               try {
                  reader.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }

               throw var6;
            }

            reader.close();
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   private static byte[] encrypt(String plainText) throws Exception {
      SecretKey key = getSecretKey();
      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      byte[] iv = new byte[16];
      new SecureRandom().nextBytes(iv);
      cipher.init(1, key, new IvParameterSpec(iv));
      byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
      byte[] combined = new byte[iv.length + cipherText.length];
      System.arraycopy(iv, 0, combined, 0, iv.length);
      System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);
      return combined;
   }

   private static String decrypt(byte[] encryptedData) throws Exception {
      SecretKey key = getSecretKey();
      Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
      byte[] iv = new byte[16];
      System.arraycopy(encryptedData, 0, iv, 0, iv.length);
      int cipherSize = encryptedData.length - 16;
      byte[] cipherText = new byte[cipherSize];
      System.arraycopy(encryptedData, 16, cipherText, 0, cipherSize);
      cipher.init(2, key, new IvParameterSpec(iv));
      return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
   }

   public enum BossType {
      WITHER,
      WARDEN,
      CREAKING;
   }

   public static class EffectData {
      public int duration;
      public int amplifier;
      public boolean hideParticles;

      public EffectData(int d, int a, boolean h) {
         this.duration = d;
         this.amplifier = a;
         this.hideParticles = h;
      }
   }

   public enum NukeType {
      DEFAULT,
      MK2,
      RINGS,
      REDSTONE,
      SUPERNOVA;
   }

   public static class PlayerSettings {
      public PlayerSettingsManager.NukeType nukeType = PlayerSettingsManager.NukeType.DEFAULT;
      public int nukeSize = 10;
      public PlayerSettingsManager.StabType stabType = PlayerSettingsManager.StabType.DEFAULT;
      public int stabDepth = 80;
      public int wolfAmount = 200;
      public int arrowAmount = 50;
      public float railgunAccuracy = 1.0F;
      public float railgunPrecision = 1.0F;
      public float witherDensity = 1.0F;
      public String witherName = "Wither Cannon";
      public float witherDelay = 40.0F;
      public float witherInterval = 100.0F;
      public float witherRange = 100.0F;
      public int witherShotsAmount = 1;
      public boolean oscMultiDimensional = false;
      public PlayerSettingsManager.BossType bossType = PlayerSettingsManager.BossType.WARDEN;
      public int bossAmount = 50;
      public int bossDelay = 20;
      public String bossName = "Boss Cannon";
      public int bossDurability = 4;
      public int thornsDelay = 20;
      public int thornsInterval = 20;
      public String thornsName = "Thorns Machine";
      public int nullTotemDelay = 20;
      public String mafiaName = "Mafia Rod";
      public int nukeDelay = 10;
      public int stabDelay = 10;
      public int wolfDelay = 20;
      public int stasisDelay = 10;
      public int arrowDelay = 10;
      public boolean chatFeedback = true;
      public boolean chatWarnings = true;
      public boolean wolfArmorEnabled = true;
      public Map<String, PlayerSettingsManager.EffectData> wolfEffects = new HashMap(
         Map.of(
            "minecraft:fire_resistance",
            new PlayerSettingsManager.EffectData(9600, 0, false),
            "minecraft:strength",
            new PlayerSettingsManager.EffectData(1800, 1, false),
            "minecraft:speed",
            new PlayerSettingsManager.EffectData(1800, 1, false)
         )
      );
      public String stabName = "Stab shot";
      public String nukeName = "Nuke shot";
      public String stasisName = "Stasis Rod";
      public String wolfName = "Wolf Rod";
      public String railgunName = "Railgun Arrow";
      public String stasisTotemName = "";
      public float oscExplosionDamage = 1.0F;
      public float oscExplosionPower = 4.0F;
      public int stabDurability = 4;
      public int nukeDurability = 4;
      public int wolfDurability = 4;
      public int railgunDurability = 4;
      public int witherDurability = 4;
      public int thornsDurability = 64;
      public int stasisDurability = 4;

      public void setNukeType(PlayerSettingsManager.NukeType type) {
         this.nukeType = type;
         if (type == PlayerSettingsManager.NukeType.MK2) {
            this.nukeSize = 20;
         } else if (type == PlayerSettingsManager.NukeType.RINGS) {
            this.nukeSize = 15;
         } else if (type == PlayerSettingsManager.NukeType.REDSTONE) {
            this.nukeSize = 16;
         } else if (type == PlayerSettingsManager.NukeType.SUPERNOVA) {
            this.nukeSize = 25;
         } else {
            this.nukeSize = 10;
         }

         this.nukeSize = Math.min(Math.max(this.nukeSize, 1), 31);
      }

      public void setStabType(PlayerSettingsManager.StabType type) {
         this.stabType = type;
         this.stabDepth = Math.min(Math.max(this.stabDepth, 1), 276);
      }

      public void reset() {
         this.nukeType = PlayerSettingsManager.NukeType.DEFAULT;
         this.nukeSize = 10;
         this.nukeDelay = 10;
         this.stabType = PlayerSettingsManager.StabType.DEFAULT;
         this.stabDepth = 80;
         this.stabDelay = 10;
         this.wolfAmount = 200;
         this.wolfDelay = 20;
         this.arrowAmount = 50;
         this.arrowDelay = 10;
         this.railgunAccuracy = 1.0F;
         this.railgunPrecision = 1.0F;
         this.stasisDelay = 10;
         this.chatFeedback = true;
         this.wolfArmorEnabled = true;
         this.wolfEffects = new HashMap(
            Map.of(
               "minecraft:fire_resistance",
               new PlayerSettingsManager.EffectData(9600, 0, false),
               "minecraft:strength",
               new PlayerSettingsManager.EffectData(1800, 1, false),
               "minecraft:speed",
               new PlayerSettingsManager.EffectData(1800, 1, false)
            )
         );
         this.stabName = "Stab shot";
         this.nukeName = "Nuke shot";
         this.stasisName = "Stasis Rod";
         this.wolfName = "Wolf Rod";
         this.railgunName = "Railgun Arrow";
         this.stasisTotemName = "";
         this.witherName = "Wither Cannon";
         this.witherDensity = 1.0F;
         this.witherDelay = 40.0F;
         this.witherRange = 100.0F;
         this.witherInterval = 100.0F;
         this.witherShotsAmount = 1;
         this.bossType = PlayerSettingsManager.BossType.WITHER;
         this.bossAmount = 50;
         this.bossDelay = 20;
         this.bossName = "Boss Cannon";
         this.bossDurability = 4;
         this.thornsDelay = 20;
         this.thornsInterval = 20;
         this.mafiaName = "Mafia Rod";
         this.oscExplosionDamage = 1.0F;
         this.oscExplosionPower = 4.0F;
         this.nullTotemDelay = 20;
         this.stabDurability = 4;
         this.nukeDurability = 4;
         this.wolfDurability = 4;
         this.railgunDurability = 4;
         this.witherDurability = 4;
         this.thornsDurability = 64;
         this.stasisDurability = 4;
      }
   }

   private static class SaveData {
      public Map<UUID, PlayerSettingsManager.PlayerSettings> players = new HashMap();
      public Map<UUID, RemoteLink> links = new HashMap();
      public Map<UUID, String> barrelLinks = new HashMap();
   }

   public enum StabType {
      DEFAULT,
      SQUARE,
      CIRCLE,
      STAR,
      SPIRAL;
   }
}
