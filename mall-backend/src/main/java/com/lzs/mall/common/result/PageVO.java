package com.lzs.mall.common.result;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@Data
public class PageVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<T> records;
    private Long    total;
    private Long    pageNum;
    private Long    pageSize;
    private Long    pages;

    public static <T> PageVO<T> of(List<T> records, long total, long pageNum, long pageSize) {
        PageVO<T> v = new PageVO<>();
        v.records = records == null ? Collections.emptyList() : records;
        v.total = total;
        v.pageNum = pageNum;
        v.pageSize = pageSize;
        v.pages = pageSize == 0 ? 0 : (total + pageSize - 1) / pageSize;
        return v;
    }
}
