package com.tableorder.table.service;

import com.tableorder.common.exception.BusinessException;
import com.tableorder.table.dto.SessionDto;
import com.tableorder.table.dto.SessionSummaryDto;
import com.tableorder.table.entity.RestaurantTable;
import com.tableorder.table.entity.TableSession;
import com.tableorder.table.repository.RestaurantTableRepository;
import com.tableorder.table.repository.TableSessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("TableSessionService 단위 테스트")
class TableSessionServiceTest {

    @Mock
    private TableSessionRepository tableSessionRepository;
    @Mock
    private RestaurantTableRepository restaurantTableRepository;
    @Mock
    private TableCacheService tableCacheService;

    @InjectMocks
    private TableSessionService tableSessionService;

    private RestaurantTable createTestTable() {
        return RestaurantTable.builder()
                .id(1L).storeId(1L).tableNumber(1)
                .status(RestaurantTable.TableStatus.AVAILABLE).isActive(true)
                .build();
    }

    private TableSession createActiveSession() {
        return TableSession.builder()
                .id(1L).sessionUuid("uuid-123").tableId(1L).storeId(1L)
                .status(TableSession.SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now().minusHours(1))
                .lastActivityAt(LocalDateTime.now().minusMinutes(10))
                .build();
    }

    @Nested
    @DisplayName("getOrCreateSession()")
    class GetOrCreateSession {

        @Test
        @DisplayName("활성 세션이 있으면 기존 세션 반환 및 활동 갱신")
        void existingActiveSession() {
            TableSession session = createActiveSession();
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.of(session));

            SessionDto result = tableSessionService.getOrCreateSession(1L, 1L);

            assertThat(result.getSessionUuid()).isEqualTo("uuid-123");
            verify(tableSessionRepository).save(session);
        }

        @Test
        @DisplayName("활성 세션이 없으면 새 세션 생성")
        void noActiveSession() {
            RestaurantTable table = createTestTable();
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.empty());
            given(restaurantTableRepository.findById(1L)).willReturn(Optional.of(table));

            SessionDto result = tableSessionService.getOrCreateSession(1L, 1L);

            assertThat(result.getStatus()).isEqualTo("ACTIVE");
            verify(tableSessionRepository).save(any(TableSession.class));
            verify(tableCacheService).evict(1L);
        }
    }

    @Nested
    @DisplayName("completeSession()")
    class CompleteSession {

        @Test
        @DisplayName("이용 완료 성공")
        void success() {
            RestaurantTable table = createTestTable();
            TableSession session = createActiveSession();

            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(1L, 1L))
                    .willReturn(Optional.of(table));
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.of(session));

            SessionSummaryDto result = tableSessionService.completeSession(1L, 1L);

            assertThat(result.getSessionUuid()).isEqualTo("uuid-123");
            assertThat(session.getStatus()).isEqualTo(TableSession.SessionStatus.COMPLETED);
            assertThat(table.getStatus()).isEqualTo(RestaurantTable.TableStatus.AVAILABLE);
            verify(tableCacheService).evict(1L);
        }

        @Test
        @DisplayName("활성 세션 없으면 BusinessException 발생")
        void noActiveSession() {
            RestaurantTable table = createTestTable();
            given(restaurantTableRepository.findByIdAndStoreIdAndIsActiveTrue(1L, 1L))
                    .willReturn(Optional.of(table));
            given(tableSessionRepository.findByTableIdAndStatus(1L, TableSession.SessionStatus.ACTIVE))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> tableSessionService.completeSession(1L, 1L))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("활성 세션이 없습니다");
        }
    }
}
