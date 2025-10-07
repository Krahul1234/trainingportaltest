package com.nic.trainingportal.controller;

import javax.crypto.Cipher;

import com.nic.trainingportal.config.KeyInfo;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AESUtil {

//	private static final KeyPair keyPair;
    private static final ConcurrentHashMap<String, KeyPair> keyPairs = new ConcurrentHashMap<>();
    // 🔹 Generate RSA Key Pair at Startup
//    static {
//        try {
//            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
//            keyPairGenerator.initialize(2048);
//            keyPair = keyPairGenerator.generateKeyPair();
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to generate RSA Key Pair", e);
//        }
//    }

    // 🔹 Get Public Key (Base64 Encoded) - For Frontend
    public static KeyInfo  getPublicKey() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair keyPair = keyGen.generateKeyPair();

            String keyId = UUID.randomUUID().toString();  // unique key ID
            keyPairs.put(keyId, keyPair);

            String publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());

            return new KeyInfo(keyId, publicKeyBase64);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate RSA Key Pair", e);
        }
    }

    private static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            return keyGen.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);



        }
    }


    // 🔹 Get Private Key (Base64 Encoded) - NEVER expose this in production
//    public static String getPrivateKey() {
//        return Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
//    }

    // 🔹 Encrypt Data using RSA Public Key
    public static String encrypt(String publicKeyBase64, String message) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBase64);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(new java.security.spec.X509EncodedKeySpec(publicKeyBytes));

        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encryptedBytes = cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // 🔹 Decrypt Data using RSA Private Key
    public static String decrypt(String keyId, String encryptedMessage) throws Exception {
        KeyPair keyPair = keyPairs.get(keyId);
        if (keyPair == null) {
            throw new IllegalArgumentException("No key pair found for keyId: " + keyId);
        }

        byte[] decodedBytes = Base64.getDecoder().decode(encryptedMessage);
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8).trim();
    }


}
