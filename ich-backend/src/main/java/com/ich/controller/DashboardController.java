package com.ich.controller;

import com.ich.common.Result;
import com.ich.security.RequireRole;
import com.ich.service.impl.DashboardService;
import com.ich.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计大屏看板控制器
 *
 * <p>所有接口仅对管理员开放（@RequireRole("ADMIN")）。
 * 前端大屏页面加载时建议首先调用 /overview 一次性获取所有数据，
 * 再按需轮询单项接口刷新具体图表（减少带宽占用）。
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@RequireRole("ADMIN")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 全量看板数据（一次性返回所有图表数据，减少前端并发请求）
     * GET /api/admin/dashboard/overview
     *
     * <p>响应结构（DashboardVO）：
     * <pre>
     * {
     *   "totalProjects":    120,
     *   "totalInheritors":  89,
     *   "totalUsers":       3200,
     *   "totalActivities":  45,
     *   "endangeredCount":  12,
     *   "projectByCity":    [{name:"济南市", value:45, longitude:117.12, latitude:36.65}, ...],
     *   "projectByStatus":  [{name:"良好", value:78}, {name:"一般", value:56}, {name:"濒危", value:12}],
     *   "projectByCategory":[{name:"传统技艺", value:30}, ...],
     *   "inheritorByAge":   [{name:"18-30岁", value:5}, {name:"31-45岁", value:20}, ...],
     *   "inheritorByLevel": [{name:"国家级", value:3}, {name:"省级", value:12}, ...]
     * }
     * </pre>
     */
    @GetMapping("/overview")
    public Result<DashboardVO> overview() {
        return Result.ok(dashboardService.getFullDashboard());
    }

    /**
     * 各地级市非遗项目数量分布（地图热力图专用）
     * GET /api/admin/dashboard/project-by-city
     *
     * <p>ECharts Map 绑定方式：
     * <pre>
     * series: [{
     *   type: 'map',
     *   map: 'shandong',
     *   data: response.data   // [{name, value, longitude, latitude}]
     * }]
     * </pre>
     */
    @GetMapping("/project-by-city")
    public Result<?> projectByCity() {
        return Result.ok(dashboardService.getCityDistribution());
    }

    /**
     * 按保护状态统计项目占比（饼图专用）
     * GET /api/admin/dashboard/project-by-status
     *
     * <p>ECharts Pie 绑定方式：
     * <pre>
     * series: [{type:'pie', data: response.data}]
     * // data = [{name:"濒危", value:12}, {name:"一般", value:56}, {name:"良好", value:78}]
     * </pre>
     */
    @GetMapping("/project-by-status")
    public Result<?> projectByStatus() {
        return Result.ok(dashboardService.getStatusDistribution());
    }

    /**
     * 传承人年龄段分布（柱状图专用）
     * GET /api/admin/dashboard/inheritor-by-age
     *
     * <p>ECharts Bar 绑定方式：
     * <pre>
     * xAxis: { data: response.data.map(d => d.name) }
     * series: [{ type:'bar', data: response.data.map(d => d.value) }]
     * </pre>
     */
    @GetMapping("/inheritor-by-age")
    public Result<?> inheritorByAge() {
        return Result.ok(dashboardService.getInheritorAgeDistribution());
    }
}
