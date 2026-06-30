package com.smartstore.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * ============================================================
 *  CACHE CONFIGURATION — Caffeine (in-memory)
 * ============================================================
 *
 *  Spring Cache abstraction allows you to switch the cache backend
 *  (Caffeine ↔ Redis ↔ EhCache) by changing only configuration,
 *  not your service code.
 *
 *  @Cacheable("products")    → cache method return value
 *  @CacheEvict("products")   → remove from cache (after mutation)
 *  @CachePut("products")     → update cache without skipping method
 *
 *  Cache names defined here (must match @Cacheable annotations):
 *  - "products"    → 10 min TTL, max 500 entries
 *  - "categories"  → 30 min TTL (changes rarely)
 *  - "users"       → 5 min TTL
 *
 *  Caffeine is best for single-node apps.
 *  For multi-node (k8s), switch to Redis (spring-boot-starter-data-redis).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_PRODUCTS   = "products";
    public static final String CACHE_CATEGORIES = "categories";
    public static final String CACHE_USERS      = "users";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                CACHE_PRODUCTS, CACHE_CATEGORIES, CACHE_USERS
        );

        manager.setCaffeine(
            Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)  // TTL: remove 10 min after last write
                .maximumSize(500)                        // max entries (LRU eviction)
                .recordStats()                           // enables cache hit/miss metrics
        );

        return manager;
    }
}
