package com.tableorder.table.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RestaurantTable 엔티티 단위 테스트")
class RestaurantTableTest {

    @Test
    @DisplayName("displayName이 있으면 displayLabel로 반환")
    void displayLabelWithName() {
        RestaurantTable table = RestaurantTable.builder()
                .tableNumber(1)
                .displayName("창가석 1")
                .build();

        assertThat(table.getDisplayLabel()).isEqualTo("창가석 1");
    }

    @Test
    @DisplayName("displayName이 null이면 '테이블 N' 형식으로 반환")
    void displayLabelWithoutName() {
        RestaurantTable table = RestaurantTable.builder()
                .tableNumber(5)
                .build();

        assertThat(table.getDisplayLabel()).isEqualTo("테이블 5");
    }

    @Test
    @DisplayName("AVAILABLE 상태 확인")
    void isAvailable() {
        RestaurantTable table = RestaurantTable.builder()
                .status(RestaurantTable.TableStatus.AVAILABLE)
                .build();

        assertThat(table.isAvailable()).isTrue();
        assertThat(table.isOccupied()).isFalse();
    }

    @Test
    @DisplayName("OCCUPIED 상태 확인")
    void isOccupied() {
        RestaurantTable table = RestaurantTable.builder()
                .status(RestaurantTable.TableStatus.OCCUPIED)
                .build();

        assertThat(table.isOccupied()).isTrue();
        assertThat(table.isAvailable()).isFalse();
    }
}
