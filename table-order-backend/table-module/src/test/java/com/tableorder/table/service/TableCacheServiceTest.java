package com.tableorder.table.service;

import com.tableorder.table.dto.TableDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TableCacheService 단위 테스트")
class TableCacheServiceTest {

    private TableCacheService cacheService;

    @BeforeEach
    void setUp() {
        cacheService = new TableCacheService();
    }

    @Test
    @DisplayName("캐시에 데이터 저장 후 조회 성공")
    void putAndGet() {
        List<TableDto> tables = List.of(
                TableDto.builder().id(1L).tableNumber(1).build()
        );

        cacheService.put(1L, tables);
        List<TableDto> result = cacheService.get(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTableNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("캐시 미스 시 null 반환")
    void cacheMiss() {
        assertThat(cacheService.get(999L)).isNull();
    }

    @Test
    @DisplayName("특정 매장 캐시 무효화")
    void evict() {
        cacheService.put(1L, List.of());
        cacheService.evict(1L);

        assertThat(cacheService.get(1L)).isNull();
    }

    @Test
    @DisplayName("전체 캐시 초기화")
    void evictAll() {
        cacheService.put(1L, List.of());
        cacheService.put(2L, List.of());
        cacheService.evictAll();

        assertThat(cacheService.get(1L)).isNull();
        assertThat(cacheService.get(2L)).isNull();
    }
}
