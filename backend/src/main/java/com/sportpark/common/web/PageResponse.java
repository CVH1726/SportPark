package com.sportpark.common.web;

import org.springframework.data.domain.Page;

import java.util.List;

/** Khung phân trang chung cho các API danh sách; trang đánh số từ 0. */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
