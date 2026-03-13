package com.crsc.uts.bean.mp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author chenliangming
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DevPage<T> {
    private List<T> records;
    private String total;
    private String size;
    private String current;
    private List<Object> orders;
    private Boolean optimizeCountSql;
    private Boolean searchCount;
    private Object countId;
    private Long maxLimit;
    private String pages;
}
