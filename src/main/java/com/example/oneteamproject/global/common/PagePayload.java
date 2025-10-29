package com.example.oneteamproject.global.common;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Getter
public class PagePayload<T> {
    private final List<T> content;
    private final int page;       // 1-based로 반환
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;

    private PagePayload(List<T> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
    }

    public static <T> PagePayload<T> from(Page<T> page) {
        return new PagePayload<>(
                page.getContent(),
                page.getNumber() + 1,   // Spring은 0-based, 우리는 1-based로 노출
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    public static <S, T> PagePayload<T> from(Page<S> page, Function<S, T> mapper) {
        return new PagePayload<>(
                page.map(mapper).getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}