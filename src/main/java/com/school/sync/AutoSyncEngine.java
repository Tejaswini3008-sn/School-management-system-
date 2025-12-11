package com.school.sync;

import com.school.storage.CacheManager;
import com.school.storage.FileStorageManager;

import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Auto Sync Engine for background data synchronization
 * Syncs dirty cache data to encrypted files every 5 seconds
 * Ensures data consistency and crash safety
 */
public class AutoSyncEngine {
    private static final AutoSyncEngine instance = new AutoSyncEngine();
    private static final int SYNC_INTERVAL_SECONDS = 5;
    private static final String[] RESOURCE_TYPES = {
        "users", "students", "teachers", "parents",
        "attendance", "homework", "submissions", "marks",
        "notifications", "auditlog"
    };
    
    private final ScheduledExecutorService executor;
    private final CacheManager cacheManager;
    private final FileStorageManager storageManager;
    private boolean running = false;
    private long lastSyncTime = 0;
    private int syncCount = 0;
    
    private AutoSyncEngine() {
        this.executor = new ScheduledThreadPoolExecutor(1);
        this.cacheManager = CacheManager.getInstance();
        this.storageManager = FileStorageManager.getInstance();
    }
    
    public static AutoSyncEngine getInstance() {
        return instance;
    }
    
    /**
     * Start the auto sync engine
     */
    public synchronized void start() {
        if (running) {
            return;
        }
        
        running = true;
        executor.scheduleAtFixedRate(
            this::performSync,
            0,
            SYNC_INTERVAL_SECONDS,
            TimeUnit.SECONDS
        );
        
        System.out.println("[AutoSyncEngine] Started with " + SYNC_INTERVAL_SECONDS + " second interval");
    }
    
    /**
     * Stop the auto sync engine
     */
    public synchronized void stop() {
        if (!running) {
            return;
        }
        
        running = false;
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
        
        System.out.println("[AutoSyncEngine] Stopped");
    }
    
    /**
     * Perform synchronization of all dirty resources
     */
    private void performSync() {
        try {
            long startTime = System.currentTimeMillis();
            List<String> dirtyResources = cacheManager.getDirtyResources();
            
            if (dirtyResources.isEmpty()) {
                return; // Nothing to sync
            }
            
            int syncedCount = 0;
            for (String resourceType : dirtyResources) {
                if (syncResourceToFile(resourceType)) {
                    syncedCount++;
                }
            }
            
            long duration = System.currentTimeMillis() - startTime;
            lastSyncTime = System.currentTimeMillis();
            syncCount++;
            
            if (syncedCount > 0) {
                System.out.println(String.format(
                    "[AutoSync] Synced %d resources in %dms (total syncs: %d)",
                    syncedCount, duration, syncCount
                ));
            }
        } catch (Exception e) {
            System.err.println("[AutoSyncEngine] Sync failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Sync specific resource type to file
     * @param resourceType type of resource
     * @return true if successful
     */
    private boolean syncResourceToFile(String resourceType) {
        try {
            if (!cacheManager.isDirty(resourceType)) {
                return false;
            }
            
            // Export cache data
            Map<String, Object> cacheData = cacheManager.exportCache(resourceType);
            
            // Save to encrypted file
            boolean saved = storageManager.saveMapToFile(resourceType, cacheData);
            
            if (saved) {
                cacheManager.clearDirty(resourceType);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("[AutoSyncEngine] Failed to sync " + resourceType + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Force immediate synchronization
     */
    public void forceSync() {
        performSync();
    }
    
    /**
     * Force synchronization of specific resource
     * @param resourceType type of resource
     */
    public void forceSyncResource(String resourceType) {
        try {
            syncResourceToFile(resourceType);
        } catch (Exception e) {
            System.err.println("[AutoSyncEngine] Force sync failed for " + resourceType + ": " + e.getMessage());
        }
    }
    
    /**
     * Load all resources from disk into cache
     */
    public void loadAllFromDisk() {
        System.out.println("[AutoSyncEngine] Loading all resources from disk...");
        int loadedCount = 0;
        
        for (String resourceType : RESOURCE_TYPES) {
            try {
                if (storageManager.fileExists(resourceType)) {
                    Object data = storageManager.loadFromFile(resourceType);
                    if (data != null) {
                        cacheManager.loadCache(resourceType, data);
                        loadedCount++;
                    }
                }
            } catch (Exception e) {
                System.err.println("[AutoSyncEngine] Failed to load " + resourceType + ": " + e.getMessage());
            }
        }
        
        System.out.println("[AutoSyncEngine] Loaded " + loadedCount + " resources from disk");
    }
    
    /**
     * Check engine status
     * @return true if running
     */
    public boolean isRunning() {
        return running;
    }
    
    /**
     * Get last sync timestamp
     * @return last sync time in milliseconds
     */
    public long getLastSyncTime() {
        return lastSyncTime;
    }
    
    /**
     * Get total sync count
     * @return number of syncs performed
     */
    public int getSyncCount() {
        return syncCount;
    }
    
    /**
     * Get sync statistics
     * @return statistics map
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("running", running);
        stats.put("syncCount", syncCount);
        stats.put("lastSyncTime", lastSyncTime);
        stats.put("dirtyResources", cacheManager.getDirtyResources().size());
        stats.put("syncInterval", SYNC_INTERVAL_SECONDS);
        return stats;
    }
}
