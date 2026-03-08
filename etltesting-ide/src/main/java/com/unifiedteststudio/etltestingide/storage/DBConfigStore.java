package com.unifiedteststudio.etltestingide.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.file.*;
import java.util.*;

public class DBConfigStore {

    private static final String FILE = "connections.json";
    private static final String SECRET = "1234567812345678"; // Replace with stronger key

    public static void save(String name, Map<String, String> map) {
        try {
            Map<String, Map<String, String>> all = loadAll();
            all.put(name, encryptMap(map));
            new ObjectMapper().writeValue(Paths.get(FILE).toFile(), all);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Map<String, Map<String, String>> loadAll() {
        try {
            Path p = Paths.get(FILE);
            if (!Files.exists(p)) return new HashMap<>();

            Map<String, Map<String, String>> encrypted = new ObjectMapper()
                    .readValue(p.toFile(), new TypeReference<Map<String, Map<String, String>>>() {});

            Map<String, Map<String, String>> decrypted = new HashMap<>();
            for (String k : encrypted.keySet())
                decrypted.put(k, decryptMap(encrypted.get(k)));

            return decrypted;

        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    public static List<String> loadSavedNames() {
        return new ArrayList<>(loadAll().keySet());
    }

    private static Map<String, String> encryptMap(Map<String, String> input) throws Exception {
        Map<String, String> out = new HashMap<>();
        for (String key : input.keySet())
            out.put(key, encrypt(input.get(key)));
        return out;
    }

    private static Map<String, String> decryptMap(Map<String, String> input) throws Exception {
        Map<String, String> out = new HashMap<>();
        for (String key : input.keySet())
            out.put(key, decrypt(input.get(key)));
        return out;
    }

    private static String encrypt(String data) throws Exception {
        Cipher c = Cipher.getInstance("AES");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(SECRET.getBytes(), "AES"));
        return Base64.getEncoder().encodeToString(c.doFinal(data.getBytes()));
    }

    private static String decrypt(String enc) throws Exception {
        Cipher c = Cipher.getInstance("AES");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(SECRET.getBytes(), "AES"));
        return new String(c.doFinal(Base64.getDecoder().decode(enc)));
    }
}