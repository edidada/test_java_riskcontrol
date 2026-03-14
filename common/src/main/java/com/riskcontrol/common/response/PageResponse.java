package com.riskcontrol.common.response;

import lombok.Data;

import java.io.Serializable;

@Data
public class PageResponse<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private int pageNum;

    private int pageSize;

    private long total;

    private int totalPages;

    private boolean hasPrevious;

    private boolean hasNext;

    private T data;

    public PageResponse() {
    }

    public PageResponse(int pageNum, int pageSize, long total, T data) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.data = data;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
        this.hasPrevious = pageNum > 1;
        this.hasNext = pageNum < totalPages;
    }

    public static <T> PageResponse<T> of(int pageNum, int pageSize, long total, T data) {
        return new PageResponse<>(pageNum, pageSize, total, data);
    }
}
