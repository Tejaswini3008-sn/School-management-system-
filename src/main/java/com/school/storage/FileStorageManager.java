package com.school.storage;

import com.school.security.SecurityManager;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * File Storage Manager for encrypted local file storage
 * Handles serialization, encryption, and persistence of data objects
 */
public class FileStorageManager {
    private static final FileStorageManager instance = new FileStorageManager();
    private static final String DATA_DIR = "data";
    private static final String FILE_EXTENSION = ".dat";
    private final SecurityManager securityManager;
    private final Map<String, String> checksums = new ConcurrentHashMap<>();
    
    private FileStorageManager() {
        this.securityManager = SecurityManager.getInstance();
        ensureDataDirectory();
    }
    
    public static FileStorageManager getInstance() {
        return instance;
    }
    
    /**
     * Ensure data directory exists
     */
    private void ensureDataDirectory() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }
    
    /**
     * Save serializable object to encrypted file
     * @param fileName name of the file (without extension)
     * @param data object to save
     * @return true if successful
     */
    public boolean saveToFile(String fileName, Serializable data) {
        try {
            // Serialize object to bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(data);
            oos.close();
            
            // Encrypt serialized data
            String encryptedData = securityManager.encrypt(baos.toString());
            
            // Store checksum
            String checksum = securityManager.generateChecksum(encryptedData);
            checksums.put(fileName, checksum);
            
            // Write to file
            File file = new File(DATA_DIR, fileName + FILE_EXTENSION);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(encryptedData);
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("Error saving to file " + fileName + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Save HashMap (Map) to encrypted file
     * @param fileName name of the file (without extension)
     * @param data HashMap to save
     * @return true if successful
     */
    public boolean saveMapToFile(String fileName, Map<?, ?> data) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(new HashMap<>(data));
            oos.close();
            
            String encryptedData = securityManager.encrypt(baos.toString());
            String checksum = securityManager.generateChecksum(encryptedData);
            checksums.put(fileName, checksum);
            
            File file = new File(DATA_DIR, fileName + FILE_EXTENSION);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(encryptedData);
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("Error saving map to file " + fileName + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Load object from encrypted file
     * @param fileName name of the file (without extension)
     * @return deserialized object or null if error
     */
    public Object loadFromFile(String fileName) {
        try {
            File file = new File(DATA_DIR, fileName + FILE_EXTENSION);
            if (!file.exists()) {
                return null;
            }
            
            // Read encrypted content
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line);
                }
            }
            
            // Verify checksum
            String storedChecksum = checksums.get(fileName);
            String calculatedChecksum = securityManager.generateChecksum(content.toString());
            if (storedChecksum != null && !storedChecksum.equals(calculatedChecksum)) {
                System.err.println("Checksum mismatch for file: " + fileName + " (corruption detected)");
                return null;
            }
            
            // Decrypt content
            String decryptedData = securityManager.decrypt(content.toString());
            
            // Deserialize object
            ByteArrayInputStream bais = new ByteArrayInputStream(decryptedData.getBytes());
            ObjectInputStream ois = new ObjectInputStream(bais);
            Object obj = ois.readObject();
            ois.close();
            
            return obj;
        } catch (Exception e) {
            System.err.println("Error loading from file " + fileName + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Load HashMap from encrypted file
     * @param fileName name of the file (without extension)
     * @return HashMap or empty map if error
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> loadMapFromFile(String fileName) {
        try {
            Object obj = loadFromFile(fileName);
            if (obj instanceof Map) {
                return (Map<String, Object>) obj;
            }
            return new HashMap<>();
        } catch (Exception e) {
            System.err.println("Error loading map from file " + fileName + ": " + e.getMessage());
            return new HashMap<>();
        }
    }
    
    /**
     * Check if file exists
     * @param fileName name of the file (without extension)
     * @return true if file exists
     */
    public boolean fileExists(String fileName) {
        File file = new File(DATA_DIR, fileName + FILE_EXTENSION);
        return file.exists();
    }
    
    /**
     * Delete file
     * @param fileName name of the file (without extension)
     * @return true if successful
     */
    public boolean deleteFile(String fileName) {
        try {
            File file = new File(DATA_DIR, fileName + FILE_EXTENSION);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    checksums.remove(fileName);
                }
                return deleted;
            }
            return true;
        } catch (Exception e) {
            System.err.println("Error deleting file " + fileName + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get data directory path
     * @return absolute path to data directory
     */
    public String getDataDirectory() {
        return new File(DATA_DIR).getAbsolutePath();
    }
}
