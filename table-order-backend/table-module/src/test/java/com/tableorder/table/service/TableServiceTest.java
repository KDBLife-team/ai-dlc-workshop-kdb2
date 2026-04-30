package com.tableorder.table.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.table.dto.TableDetailDto;
import com.tableorder.table.dto.TableDto;
import com.tableorder.table.dto.TableSetupRequest;
import com.tableorder.table.entity.RestaurantTable;
import com.tableorder.table.entity.TableCredential;
import com.tableorder.table.entity.TableSession;
import com.tableorder.table.repository.RestaurantTableRepository;
import com.tableorder.table.repository.TableCredentialRepository;
import com.tableorder.table.repository.TableSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("TableService 단위 테스트")
class TableServiceTest {

    @Mock
    private RestaurantTableRepository restaurantTableRepository;
    @Mock
    private TableCredentialRepository tableCredentialRepository;
    @Mock
    private TableSessionRepository tableSessionRepository;
    @Mock
    private TableCacheService tableCacheService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TableService tableService;

    private RestaurantTable createTestTable() {
        return RestaurantTable.builder()
                .id(1L).storeId(1L).tableNumber(1).displayName("창가석 1")
                .status(RestaurantTable.TableStatus.AVAILABLE).isActive(true)
                .build();
    }

    @Nested
    @DisplayName("setupTable()")
    class SetupTable {

        @Test
        @DisplayName("새 테이블 설정 성공")
        void newTable() {
            TableSetupRequest request = new TableSetupRequest(1, "창가석 1", "1234");
            given(restaurantTableRepository.findByStoreIdAndTableNumberAndIsActiveTrue(1L, 1))
                    .willReturn(Optional.empty());
            given(passwordEncoder.encode("1234")).willReturn("encoded");
            given(restaurantTableRepository.save(any())).willAnswer(inv -> {
                RestaurantTable t = inv.getArgument(0);
                t.setId(1L);
                return t;
            });
            given(tableCredentialRepository.findByTableId(1L)).willReturn(Optional.empty());

            TableDto result = tableService.setupTable(1L, request);

            assertThat(result.getTableNumber()).isEqualTo(1);
            verify(tableCacheService).evict(1L);
        }

        @Test
        @DisplayName("기존 테이블 재설정 성공")
        void existingTable() {
            RestaurantTable existing = createTestTable();
            TableSetupRequest request = new TableSetupRequest(1, "새 이름", "5678");

            given(restaurantTableRepository.findByStoreIdAndTableNumberAndIsActiveTrue(1L, 1))
                    .willReturn(Optional.of(existing));
            given(passwordEncoder.encode("5678")).willReturn("encoded");
            given(restaurantTableRepository.save(any())).willReturn(existing);
            given(tableCredentialRepository.findByTableId(1L))
                    .willReturn(Optional.of(TableCredential.builder().tableId(1L).storeId(1L).build()));

            TableDto result = tableService.setupTable(1L, request);

            assertThat(result.getDisplayLabel()).isEqualTo("새 이름");
        }
    }

    @Nested
    @DisplayName("getTablesByStore()")
    class GetTablesByStore {

        @Test
        @DisplayName("캐시 히트 시 캐시 데이터 반환")
        void cacheHit() {
            List<TableDto> cached = List.of(TableDto.builder().id(1L).tableNumber(1).build());
            given(tableCacheService.get(1L)).willReturn(cached);

            List<TableDto> result = tableService.getTablesByStore(1L);

            assertThat(result).hasSize(1);
        }

        @Test
        @DisplayName("캐시 미스 시 DB 조회 후 캐시 저장")
        void cacheMiss() {
            given(tableCacheService.get(1L)).willReturn(null);
            RestaurantTable table = createTestTable();
            given(restaurantTableRepository.findByStoreIdAndIsActiveTrueOrderByTableNumber(1L))
                    .willReturn(List.of(table));
            given(tableCredentialRepository.findByTableId(1L))
                    .willReturn(Optional.of(TableCredential.builder().isConfigured(true).build()));

            List<TableDto> result = tableService.getTablesByStore(1L);

            assertThat(result).hasSize(1);
            verify(tableCacheService).put(any(), any());
        }
    }

    @Nested
    @DisplayName("getTableDetail()")
    class GetTableDetail {

        @Test
        @DisplayName("테이블 상세 조회 성공")
        void success() {
            RestaurantTable table = createTestTable();
            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(1L, 1L))
                    .willReturn(Optional.of(table));
            given(tableCredentialRepository.findByTableId(1L))
                    .willReturn(Optional.of(TableCredential.builder().isConfigured(true).build()));
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.empty());

            TableDetailDto result = tableService.getTableDetail(1L, 1L);

            assertThat(result.getTableNumber()).isEqualTo(1);
            assertThat(result.getIsConfigured()).isTrue();
            assertThat(result.getActiveSession()).isNull();
        }

        @Test
        @DisplayName("존재하지 않는 테이블 조회 시 BusinessException")
        void notFound() {
            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(999L, 1L))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> tableService.getTableDetail(1L, 999L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("테이블을 찾을 수 없습니다");
        }
    }

    @Nested
    @DisplayName("resetTable()")
    class ResetTable {

        @Test
        @DisplayName("테이블 리셋 성공")
        void success() {
            RestaurantTable table = createTestTable();
            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(1L, 1L))
                    .willReturn(Optional.of(table));
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.empty());
            given(tableCredentialRepository.findByTableId(1L))
                    .willReturn(Optional.of(TableCredential.builder().isConfigured(true).build()));

            tableService.resetTable(1L, 1L);

            assertThat(table.getStatus()).isEqualTo(RestaurantTable.TableStatus.INACTIVE);
            verify(tableCacheService).evict(1L);
        }

        @Test
        @DisplayName("활성 세션 존재 시 리셋 실패")
        void activeSessionExists() {
            RestaurantTable table = createTestTable();
            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(1L, 1L))
                    .willReturn(Optional.of(table));
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.of(TableSession.builder().build()));

            assertThatThrownBy(() -> tableService.resetTable(1L, 1L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("활성 세션이 존재합니다");
        }
    }
}
