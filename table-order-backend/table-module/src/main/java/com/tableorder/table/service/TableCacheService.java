package com.tableorder.table.service;

import com.tableorder.table.dto.TableDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class TableCacheService {

    private static final long CACHE_TTL_MINUTES = 5;

    private final ConcurrentHashMap<Long, CacheEntry<List<TableDto>>> tableCache = new ConcurrentHashMap<>();

    public List<TableDto> get(Long storeId) {
        CacheEntry<List<TableDto>> entry = tableCache.get(storeId);
        if (entry != null && !entry.isExpired()) {
            log.debug("Cache hit for storeId={}", storeId);
            return entry.getData();
        }
        return null;
    }

    public void put(Long storeId, List<TableDto> tables) {
        tableCache.put(storeId, new CacheEntry<>(tables));
        log.debug("Cache updated for storeId={}, size={}", storeId, tables.size());
    }

    public void evict(Long storeId) {
        tableCache.remove(storeId);
        log.debug("Cache evicted for storeId={}", storeId);
    }

    public void evictAll() {
        tableCache.clear();
        log.debug("All cache evicted");
    }

    private static class CacheEntry<T> {
        private final T data;
        private final Instant cachedAt;

        CacheEntry(T data) {
            this.data = data;
            this.cachedAt = Instant.now();
        }

        T getData() {
            return data;
        }

        boolean isExpired() {
            return cachedAt.plus(CACHE_TTL_MINUTES, ChronoUnit.MINUTES).isBefore(Instant.now());
        }
    }
}
