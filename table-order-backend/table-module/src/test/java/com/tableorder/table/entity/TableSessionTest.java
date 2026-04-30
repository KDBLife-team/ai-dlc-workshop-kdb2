package com.tableorder.table.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TableSession 엔티티 단위 테스트")
class TableSessionTest {

    @Nested
    @DisplayName("isExpired()")
    class IsExpired {

        @Test
        @DisplayName("lastActivityAt + 16시간 이후이면 만료")
        void expired() {
            TableSession session = TableSession.builder()
                    .status(TableSession.SessionStatus.ACTIVE)
                    .lastActivityAt(LocalDateTime.now().minusHours(17))
                    .build();

            assertThat(session.isExpired()).isTrue();
        }

        @Test
        @DisplayName("lastActivityAt + 16시간 이내이면 유효")
        void notExpired() {
            TableSession session = TableSession.builder()
                    .status(TableSession.SessionStatus.ACTIVE)
                    .lastActivityAt(LocalDateTime.now().minusHours(10))
                    .build();

            assertThat(session.isExpired()).isFalse();
        }

        @Test
        @DisplayName("COMPLETED 상태이면 만료 아님")
        void completedNotExpired() {
            TableSession session = TableSession.builder()
                    .status(TableSession.SessionStatus.COMPLETED)
                    .lastActivityAt(LocalDateTime.now().minusHours(20))
                    .build();

            assertThat(session.isExpired()).isFalse();
        }
    }

    @Nested
    @DisplayName("isActive()")
    class IsActive {

        @Test
        @DisplayName("ACTIVE 상태이고 만료되지 않으면 활성")
        void active() {
            TableSession session = TableSession.builder()
                    .status(TableSession.SessionStatus.ACTIVE)
                    .lastActivityAt(LocalDateTime.now().minusHours(1))
                    .build();

            assertThat(session.isActive()).isTrue();
        }

        @Test
        @DisplayName("ACTIVE 상태이지만 만료되면 비활성")
        void expiredNotActive() {
            TableSession session = TableSession.builder()
                    .status(TableSession.SessionStatus.ACTIVE)
                    .lastActivityAt(LocalDateTime.now().minusHours(17))
                    .build();

            assertThat(session.isActive()).isFalse();
        }
    }

    @Test
    @DisplayName("complete() - 세션 완료 처리")
    void complete() {
        TableSession session = TableSession.builder()
                .status(TableSession.SessionStatus.ACTIVE)
                .lastActivityAt(LocalDateTime.now())
                .build();

        session.complete();

        assertThat(session.getStatus()).isEqualTo(TableSession.SessionStatus.COMPLETED);
        assertThat(session.getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("expire() - 세션 만료 처리")
    void expire() {
        TableSession session = TableSession.builder()
                .status(TableSession.SessionStatus.ACTIVE)
                .lastActivityAt(LocalDateTime.now())
                .build();

        session.expire();

        assertThat(session.getStatus()).isEqualTo(TableSession.SessionStatus.EXPIRED);
        assertThat(session.getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("updateActivity() - 활동 시각 갱신")
    void updateActivity() {
        LocalDateTime before = LocalDateTime.now().minusMinutes(30);
        TableSession session = TableSession.builder()
                .status(TableSession.SessionStatus.ACTIVE)
                .lastActivityAt(before)
                .build();

        session.updateActivity();

        assertThat(session.getLastActivityAt()).isAfter(before);
    }
}
