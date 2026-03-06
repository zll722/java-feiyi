package com.ich.vo;

import lombok.Data;

/**
 * ECharts 通用数据点 VO（name + value 键值对）
 *
 * <p>适用于饼图（pie）、柱状图（bar）、地图（map）等多种图表类型。
 * <p>ECharts 标准格式：
 * <pre>
 * // 饼图 series.data
 * [{"name":"濒危","value":12},{"name":"一般","value":56},{"name":"良好","value":78}]
 *
 * // 地图 visualMap / series.data
 * [{"name":"济南市","value":45,"longitude":117.12,"latitude":36.65}]
 * </pre>
 */
@Data
public class EChartsVO {

    /** 数据标签（x轴/图例名/地区名） */
    private String name;

    /** 数据值 */
    private Long value;

    /** 扩展字段：经度（地图类图表使用） */
    private Double longitude;

    /** 扩展字段：纬度 */
    private Double latitude;

    public EChartsVO() {}

    public EChartsVO(String name, Long value) {
        this.name  = name;
        this.value = value;
    }
}
