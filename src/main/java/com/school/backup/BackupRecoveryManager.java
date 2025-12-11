package com.school.backup;

import com.school.security.SecurityManager;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Backup & Recovery Manager for full system backup and restore
 * Creates ZIP backups, verifies integrity, and enables recovery
 */
public class BackupRecoveryManager {
    private static final BackupRecoveryManager instance = new BackupRecoveryManager();
    private static final String BACKUPS_DIR = "backups";
    private static final String DATA_DIR = "data";
    private static final String BACKUP_MANIFEST = "manifest.txt";
    private static final String CHECKSUM_FILE = "checksums.txt";
    
    private final SecurityManager securityManager;
    
    private BackupRecoveryManager() {
        this.securityManager = SecurityManager.getInstance();
        ensureBackupDirectory();
    }
    
    public static BackupRecoveryManager getInstance() {
        return instance;
    }
    
    /**
     * Ensure backups directory exists
     */
    private void ensureBackupDirectory() {
        File backupDir = new File(BACKUPS_DIR);
        if (!backupDir.exists()) {
            backupDir.mkdirs();
        }
    }
    
    /**
     * Create full system backup
     * @return backup file name or null if failed
     */
    public String createBackup() {
        try {
            String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String backupFileName = "backup_" + timestamp + ".zip";
            File backupFile = new File(BACKUPS_DIR, backupFileName);
            
            // Create ZIP file with all data files
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(backupFile))) {
                File dataDir = new File(DATA_DIR);
                if (dataDir.exists()) {
                    addDirectoryToZip(dataDir, "", zos);
                }
                
                // Add manifest
                addManifestToZip(zos, timestamp);
            }
            
            System.out.println("[Backup] Created: " + backupFileName);
            return backupFileName;
        } catch (Exception e) {
            System.err.println("[Backup] Failed to create backup: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Recursively add directory contents to ZIP
     */
    private void addDirectoryToZip(File dir, String zipPath, ZipOutputStream zos) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;
        
        for (File file : files) {
            String entryPath = zipPath.isEmpty() ? file.getName() : zipPath + "/" + file.getName();
            
            if (file.isDirectory()) {
                addDirectoryToZip(file, entryPath, zos);
            } else {
                ZipEntry entry = new ZipEntry(entryPath);
                zos.putNextEntry(entry);
                
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        zos.write(buffer, 0, bytesRead);
                    }
                }
                
                zos.closeEntry();
            }
        }
    }
    
    /**
     * Add manifest to backup ZIP
     */
    private void addManifestToZip(ZipOutputStream zos, String timestamp) throws IOException {
        ZipEntry entry = new ZipEntry(BACKUP_MANIFEST);
        zos.putNextEntry(entry);
        
        StringBuilder manifest = new StringBuilder();
        manifest.append("Backup Timestamp: ").append(timestamp).append("\n");
        manifest.append("System Version: 1.0\n");
        manifest.append("Backup Date: ").append(new Date()).append("\n");
        
        zos.write(manifest.toString().getBytes());
        zos.closeEntry();
    }
    
    /**
     * Restore from backup file
     * @param backupFileName name of backup file to restore from
     * @return true if successful
     */
    public boolean restoreFromBackup(String backupFileName) {
        try {
            File backupFile = new File(BACKUPS_DIR, backupFileName);
            if (!backupFile.exists()) {
                System.err.println("[Restore] Backup file not found: " + backupFileName);
                return false;
            }
            
            // Create temporary directory
            File tempDir = new File("temp_restore");
            tempDir.mkdirs();
            
            // Extract ZIP to temporary directory
            try (ZipInputStream zis = new ZipInputStream(new FileInputStream(backupFile))) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.getName().equals(BACKUP_MANIFEST) &&
                        !entry.getName().equals(CHECKSUM_FILE)) {
                        extractZipEntry(zis, entry, tempDir);
                    }
                }
            }
            
            // Backup current data
            File currentDataDir = new File(DATA_DIR);
            File backupDir = new File(DATA_DIR + "_backup_" + System.currentTimeMillis());
            if (currentDataDir.exists()) {
                Files.move(currentDataDir.toPath(), backupDir.toPath());
            }
            
            // Move restored data
            File restoredDataDir = new File(tempDir, DATA_DIR);
            if (restoredDataDir.exists()) {
                Files.move(restoredDataDir.toPath(), currentDataDir.toPath());
            }
            
            // Clean up temporary directory
            deleteDirectory(tempDir);
            
            System.out.println("[Restore] Successfully restored from: " + backupFileName);
            return true;
        } catch (Exception e) {
            System.err.println("[Restore] Failed to restore backup: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Extract ZIP entry to directory
     */
    private void extractZipEntry(ZipInputStream zis, ZipEntry entry, File destDir) throws IOException {
        File destFile = new File(destDir, entry.getName());
        
        // Ensure parent directory exists
        destFile.getParentFile().mkdirs();
        
        if (!entry.isDirectory()) {
            try (FileOutputStream fos = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = zis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
        }
    }
    
    /**
     * List all available backups
     * @return list of backup file names
     */
    public List<String> listBackups() {
        List<String> backups = new ArrayList<>();
        File backupDir = new File(BACKUPS_DIR);
        
        File[] files = backupDir.listFiles((dir, name) -> name.endsWith(".zip"));
        if (files != null) {
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            for (File file : files) {
                backups.add(file.getName());
            }
        }
        
        return backups;
    }
    
    /**
     * Get backup information
     * @param backupFileName name of backup file
     * @return map with backup details
     */
    public Map<String, Object> getBackupInfo(String backupFileName) {
        Map<String, Object> info = new HashMap<>();
        File backupFile = new File(BACKUPS_DIR, backupFileName);
        
        if (backupFile.exists()) {
            info.put("name", backupFileName);
            info.put("size", backupFile.length());
            info.put("lastModified", new Date(backupFile.lastModified()));
            info.put("path", backupFile.getAbsolutePath());
        }
        
        return info;
    }
    
    /**
     * Verify backup integrity
     * @param backupFileName name of backup file
     * @return true if backup is valid
     */
    public boolean verifyBackupIntegrity(String backupFileName) {
        try {
            File backupFile = new File(BACKUPS_DIR, backupFileName);
            if (!backupFile.exists()) {
                return false;
            }
            
            // Check if ZIP is valid
            try (ZipInputStream zis = new ZipInputStream(new FileInputStream(backupFile))) {
                ZipEntry entry;
                int entryCount = 0;
                while ((entry = zis.getNextEntry()) != null) {
                    entryCount++;
                    byte[] buffer = new byte[4096];
                    while (zis.read(buffer) != -1) {
                        // Read to verify integrity
                    }
                }
                
                System.out.println("[Verify] Backup " + backupFileName + " is valid (" + entryCount + " entries)");
                return entryCount > 0;
            }
        } catch (Exception e) {
            System.err.println("[Verify] Backup " + backupFileName + " is corrupted: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete backup file
     * @param backupFileName name of backup file
     * @return true if successful
     */
    public boolean deleteBackup(String backupFileName) {
        try {
            File backupFile = new File(BACKUPS_DIR, backupFileName);
            if (backupFile.exists()) {
                boolean deleted = backupFile.delete();
                if (deleted) {
                    System.out.println("[Backup] Deleted: " + backupFileName);
                }
                return deleted;
            }
            return true;
        } catch (Exception e) {
            System.err.println("[Backup] Failed to delete: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete directory recursively
     */
    private boolean deleteDirectory(File directory) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        return directory.delete();
    }
    
    /**
     * Get backup directory path
     * @return absolute path to backups directory
     */
    public String getBackupDirectory() {
        return new File(BACKUPS_DIR).getAbsolutePath();
    }
}
