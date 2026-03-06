package com.ich.vo;

import lombok.Data;

import java.util.List;

/**
 * 数据大屏看板聚合 VO（一次请求返回所有看板数据，减少前端请求次数）
 */
@Data
public class DashboardVO {

    /** 非遗项目总数 */
    private Long totalProjects;

    /** 传承人总数（已审核通过） */
    private Long totalInheritors;

    /** 注册用户总数 */
    private Long totalUsers;

    /** 活动总数（已发布） */
    private Long totalActivities;

    /** 濒危项目数量 */
    private Long endangeredCount;

    /**
     * 各市非遗项目数量分布（地图热力/柱状图）
     * 格式：[{name:"济南市", value:45, longitude:117.12, latitude:36.65}, ...]
     */
    private List<EChartsVO> projectByCity;

    /**
     * 按保护状态统计项目数量占比（饼图）
     * 格式：[{name:"濒危", value:12}, {name:"一般", value:56}, {name:"良好", value:78}]
     */
    private List<EChartsVO> projectByStatus;

    /**
     * 按非遗类别统计项目数量（柱状图/雷达图）
     * 格式：[{name:"传统技艺", value:30}, ...]
     */
    private List<EChartsVO> projectByCategory;

    /**
     * 传承人年龄段分布（柱状图）
     * 格式：[{name:"18-30岁", value:5}, {name:"31-45岁", value:20}, ...]
     */
    private List<EChartsVO> inheritorByAge;

    /**
     * 传承人级别分布（饼图）
     * 格式：[{name:"国家级", value:3}, {name:"省级", value:12}, ...]
     */
    private List<EChartsVO> inheritorByLevel;
}
