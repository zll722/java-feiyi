package com.ich.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 行政区划树节点 VO（供前端 Cascader 级联选择器使用）
 *
 * <p>前端 Element-Plus Cascader 标准格式：
 * <pre>
 * {
 *   "value": "370100",    // region_code
 *   "label": "济南市",
 *   "longitude": 117.12,
 *   "latitude":  36.65,
 *   "children": [...]     // 区/县列表（叶节点时为 null 或空）
 * }
 * </pre>
 */
@Data
public class RegionTreeVO {

    /** 区划编码（作为选择器 value） */
    private String code;

    /** 区划名称（作为选择器 label） */
    private String name;

    /** 层级：1=省，2=市，3=区/县 */
    private Integer level;

    /** 中心经度（用于非遗文化地图） */
    private BigDecimal longitude;

    /** 中心纬度 */
    private BigDecimal latitude;

    /** 子节点 */
    private List<RegionTreeVO> children;
}
