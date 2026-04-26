package com.ich.mapper;

import com.ich.vo.EChartsVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 统计看板 Mapper（专用于聚合查询，不继承 BaseMapper）
 *
 * <p>所有方法均在 DashboardMapper.xml 中编写原生 SQL，
 * 使用 GROUP BY + 聚合函数，充分发挥数据库统计能力。
 */
@Mapper
public interface DashboardMapper {

    // ============================================================
    // 计数类统计
    // ============================================================

    /** 已审核通过的非遗项目总数 */
    Long countApprovedProjects();

    /** 已审核通过的传承人总数 */
    Long countApprovedInheritors();

    /** 注册用户总数（排除 ADMIN） */
    Long countUsers();

    /** 已发布活动总数 */
    Long countPublishedActivities();

    /** 濒危保护状态项目数量 */
    Long countEndangeredProjects();

    /** 有真实交互的用户数（报名 / 收藏 / 评论 / 线索 / 咨询 / 共建） */
    Long countActivePortalUsers();

    // ============================================================
    // ECharts 图表数据：直接返回 {name, value} 格式
    // ============================================================

    /**
     * 各地级市非遗项目数量分布（用于地图热力图 / 柱状图）
     *
     * <p>返回格式（含经纬度，供 ECharts Map 使用）：
     * <pre>
     * [{"name":"济南市","value":45,"longitude":117.12,"latitude":36.65}, ...]
     * </pre>
     * SQL 思路：
     *   - 连表 sys_region（level=2，即地级市）
     *   - GROUP BY 地级市编码
     *   - 仅统计 audit_status='APPROVED' 的项目
     */
    List<EChartsVO> projectCountByCity();

    /**
     * 按保护状态统计项目数量占比（用于饼图 pie）
     *
     * <p>返回格式：
     * <pre>
     * [{"name":"良好","value":78},{"name":"一般","value":56},{"name":"濒危","value":12}]
     * </pre>
     */
    List<EChartsVO> projectCountByStatus();

    /**
     * 按非遗类别统计项目数量（用于柱状图 bar / 雷达图 radar）
     *
     * <p>返回格式：
     * <pre>
     * [{"name":"传统技艺","value":30},{"name":"民俗","value":18}, ...]
     * </pre>
     */
    List<EChartsVO> projectCountByCategory();

    /**
     * 传承人年龄段分布（用于柱状图 bar）
     *
     * <p>分段规则：
     * <ul>
     *   <li>18-30岁</li>
     *   <li>31-45岁</li>
     *   <li>46-60岁</li>
     *   <li>61-75岁</li>
     *   <li>75岁以上</li>
     * </ul>
     * SQL 使用 CASE WHEN 在数据库层分段，避免应用层循环。
     */
    List<EChartsVO> inheritorCountByAge();

    /**
     * 传承人级别分布（用于饼图 pie）
     *
     * <p>返回格式：
     * <pre>
     * [{"name":"国家级","value":3},{"name":"省级","value":12},
     *  {"name":"市级","value":35},{"name":"县级","value":60}]
     * </pre>
     */
    List<EChartsVO> inheritorCountByLevel();
}
