package com.tableorder.table.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderHistoryFilterRequest {

    @NotNull(message = "시작 날짜를 입력해 주세요.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate from;

    @NotNull(message = "종료 날짜를 입력해 주세요.")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate to;

    private Integer tableNumber;

    private String orderStatus;
}
