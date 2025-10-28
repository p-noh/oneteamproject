package com.example.oneteamproject.domain.admin.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** 1-based 페이지 응답 규약: page는 항상 1부터. */
public class PageResponse<T> {
    private List<T> items;
    private int page;   // 1-based
    private int size;
    private long total;

    public PageResponse() {}
    public PageResponse(List<T> items, int page, int size, long total) {
        this.items = items; this.page = page; this.size = size; this.total = total;
    }

    public static <T, U> PageResponse<U> from(Page<T> page, Function<T, U> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements()
        );
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotal() { return total; }
}
