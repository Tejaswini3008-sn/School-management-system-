package com.school.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Security Manager for encryption, decryption, and password hashing
 * Uses AES-256 for data encryption and SHA-256 for password hashing
 */
public class SecurityManager {
    private static final String AES = "AES";
    private static final String SHA256 = "SHA-256";
    private static final int AES_KEY_SIZE = 256;
    private static final byte[] FIXED_KEY = "TejaMatricSchool12345678901234".getBytes(StandardCharsets.UTF_8);
    
    private static SecurityManager instance;
    private SecretKey secretKey;
    
    private SecurityManager() {
        initializeKey();
    }
    
    public static synchronized SecurityManager getInstance() {
        if (instance == null) {
            instance = new SecurityManager();
        }
        return instance;
    }
    
    /**
     * Initialize AES secret key (deterministic for consistent encryption/decryption)
     */
    private void initializeKey() {
        // Use fixed key for consistent encryption across sessions
        secretKey = new SecretKeySpec(FIXED_KEY, 0, FIXED_KEY.length, AES);
    }
    
    /**
     * Encrypt data using AES-256
     * @param plainText data to encrypt
     * @return encrypted data as Base64 string
     */
    public String encrypt(String plainText) {
        try {
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Decrypt data using AES-256
     * @param encryptedText encrypted data as Base64 string
     * @return decrypted plaintext
     */
    public String decrypt(String encryptedText) {
        try {
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decodedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decrypted = cipher.doFinal(decodedBytes);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Hash password using SHA-256
     * @param password plaintext password
     * @return hashed password as Base64 string
     */
    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA256);
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify password against hash
     * @param plainPassword plaintext password to verify
     * @param hash stored password hash
     * @return true if password matches hash
     */
    public boolean verifyPassword(String plainPassword, String hash) {
        return hashPassword(plainPassword).equals(hash);
    }
    
    /**
     * Generate secure random token for session management
     * @return secure random token as hex string
     */
    public String generateSecureToken() {
        byte[] tokenBytes = new byte[32];
        new SecureRandom().nextBytes(tokenBytes);
        return bytesToHex(tokenBytes);
    }
    
    /**
     * Convert bytes to hexadecimal string
     * @param bytes input bytes
     * @return hex representation
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    /**
     * Generate checksum for file integrity verification
     * @param data content to checksum
     * @return checksum as hex string
     */
    public String generateChecksum(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA256);
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Checksum generation failed: " + e.getMessage(), e);
        }
    }
}
