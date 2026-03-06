package com.ich.common;

import lombok.Data;

import java.util.List;

/**
 * 统一分页响应体
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResult<T> {

    /** 当前页数据列表 */
    private List<T> records;
    /** 总记录数 */
    private Long    total;
    /** 当前页码 */
    private Long    current;
    /** 每页条数 */
    private Long    size;
    /** 总页数 */
    private Long    pages;

    public PageResult() {
    }

    public PageResult(Long total, List<T> records) {
        this.total = total;
        this.records = records;
    }

    public static <T> PageResult<T> of(com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }
}
