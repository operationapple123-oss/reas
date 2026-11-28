package net.orbital.main;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class OrbitalSecurity {
   private static final int AES_KEY_SIZE = 256;
   private static final int GCM_IV_LENGTH = 12;
   private static final int GCM_TAG_LENGTH = 128;
   private static final String ALGORITHM = "AES/GCM/NoPadding";
   private static final byte[] SALT = "Orbital_Internal_Salt_99".getBytes();

   private static SecretKey deriveKey(String context) throws Exception {
      SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
      KeySpec spec = new PBEKeySpec(context.toCharArray(), SALT, 65536, 256);
      return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
   }

   public static void encryptAndSave(File file, byte[] data, String context) throws Exception {
      SecretKey key = deriveKey(context);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      byte[] iv = new byte[12];
      new SecureRandom().nextBytes(iv);
      cipher.init(1, key, new GCMParameterSpec(128, iv));
      byte[] cipherText = cipher.doFinal(data);
      byte[] combined = new byte[iv.length + cipherText.length];
      System.arraycopy(iv, 0, combined, 0, iv.length);
      System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);
      Files.write(file.toPath(), combined, new OpenOption[0]);
   }

   public static byte[] loadAndDecrypt(File file, String context) throws Exception {
      byte[] combined = Files.readAllBytes(file.toPath());
      SecretKey key = deriveKey(context);
      byte[] iv = new byte[12];
      System.arraycopy(combined, 0, iv, 0, iv.length);
      byte[] cipherText = new byte[combined.length - 12];
      System.arraycopy(combined, iv.length, cipherText, 0, cipherText.length);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(2, key, new GCMParameterSpec(128, iv));
      return cipher.doFinal(cipherText);
   }
}
