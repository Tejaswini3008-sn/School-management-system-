package com.school.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-Memory Cache Manager for ultra-fast read/write operations
 * Uses HashMap for thread-safe caching with dirty tracking
 */
public class CacheManager {
    private static final CacheManager instance = new CacheManager();
    private final Map<String, Map<String, Object>> caches = new ConcurrentHashMap<>();
    private final Map<String, Boolean> dirtyFlags = new ConcurrentHashMap<>();
    
    private CacheManager() {
    }
    
    public static CacheManager getInstance() {
        return instance;
    }
    
    /**
     * Get or create cache for a resource type
     * @param resourceType type of resource (e.g., "users", "students")
     * @return cache map for the resource
     */
    private Map<String, Object> getOrCreateCache(String resourceType) {
        return caches.computeIfAbsent(resourceType, k -> new ConcurrentHashMap<>());
    }
    
    /**
     * Add item to cache
     * @param resourceType type of resource
     * @param key item key/ID
     * @param value item value
     */
    public void put(String resourceType, String key, Object value) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        cache.put(key, value);
        setDirty(resourceType);
    }
    
    /**
     * Get item from cache
     * @param resourceType type of resource
     * @param key item key/ID
     * @return item value or null
     */
    public Object get(String resourceType, String key) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        return cache.get(key);
    }
    
    /**
     * Get all items from cache
     * @param resourceType type of resource
     * @return all items in cache
     */
    public Map<String, Object> getAll(String resourceType) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        return new HashMap<>(cache);
    }
    
    /**
     * Remove item from cache
     * @param resourceType type of resource
     * @param key item key/ID
     * @return removed value or null
     */
    public Object remove(String resourceType, String key) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        Object removed = cache.remove(key);
        if (removed != null) {
            setDirty(resourceType);
        }
        return removed;
    }
    
    /**
     * Clear entire cache for a resource type
     * @param resourceType type of resource
     */
    public void clear(String resourceType) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        cache.clear();
        setDirty(resourceType);
    }
    
    /**
     * Clear all caches
     */
    public void clearAll() {
        caches.clear();
        dirtyFlags.clear();
    }
    
    /**
     * Check if item exists in cache
     * @param resourceType type of resource
     * @param key item key/ID
     * @return true if exists
     */
    public boolean contains(String resourceType, String key) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        return cache.containsKey(key);
    }
    
    /**
     * Get cache size
     * @param resourceType type of resource
     * @return number of items in cache
     */
    public int size(String resourceType) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        return cache.size();
    }
    
    /**
     * Mark resource as dirty (needs to be synced to disk)
     * @param resourceType type of resource
     */
    public void setDirty(String resourceType) {
        dirtyFlags.put(resourceType, true);
    }
    
    /**
     * Check if resource is dirty
     * @param resourceType type of resource
     * @return true if dirty
     */
    public boolean isDirty(String resourceType) {
        return dirtyFlags.getOrDefault(resourceType, false);
    }
    
    /**
     * Clear dirty flag
     * @param resourceType type of resource
     */
    public void clearDirty(String resourceType) {
        dirtyFlags.put(resourceType, false);
    }
    
    /**
     * Get all dirty resource types
     * @return list of dirty resource types
     */
    public java.util.List<String> getDirtyResources() {
        return new java.util.ArrayList<>(
            dirtyFlags.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList()
        );
    }
    
    /**
     * Load cache from storage
     * @param resourceType type of resource
     * @param data map of data to load
     */
    @SuppressWarnings("unchecked")
    public void loadCache(String resourceType, Object data) {
        if (data instanceof Map) {
            Map<String, Object> cache = getOrCreateCache(resourceType);
            cache.clear();
            cache.putAll((Map<String, Object>) data);
            clearDirty(resourceType);
        }
    }
    
    /**
     * Export cache as map
     * @param resourceType type of resource
     * @return copy of cache
     */
    public Map<String, Object> exportCache(String resourceType) {
        Map<String, Object> cache = getOrCreateCache(resourceType);
        return new HashMap<>(cache);
    }
}
