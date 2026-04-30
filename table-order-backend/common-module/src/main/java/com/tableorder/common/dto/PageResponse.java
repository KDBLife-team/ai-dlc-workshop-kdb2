package com.tableorder.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 페이징 처리된 목록 응답을 위한 공통 DTO.
 *
 * <p>Spring Data의 {@link Page} 객체를 API 응답에 적합한 형태로 변환한다.</p>
 *
 * @param <T> 목록 항목의 타입
 */
@Getter
@Builder
@AllArgsConstructor
public class PageResponse<T> {

    /** 현재 페이지의 데이터 목록 */
    private final List<T> content;

    /** 현재 페이지 번호 (0부터 시작) */
    private final int page;

    /** 페이지 크기 (한 페이지당 항목 수) */
    private final int size;

    /** 전체 항목 수 */
    private final long totalElements;

    /** 전체 페이지 수 */
    private final int totalPages;

    /** 첫 번째 페이지 여부 */
    private final boolean first;

    /** 마지막 페이지 여부 */
    private final boolean last;

    /**
     * Spring Data {@link Page} 객체를 PageResponse로 변환한다.
     *
     * @param page Spring Data Page 객체
     * @param <T>  항목 타입
     * @return 변환된 PageResponse
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
