package com.ich.service.impl;

import com.ich.mapper.DashboardMapper;
import com.ich.vo.DashboardVO;
import com.ich.vo.PortalHomeStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据统计看板 Service
 *
 * <p>所有统计数据均实时查询（测试环境）。
 * 生产环境建议加 @Cacheable + Redis TTL 缓存（如 5 分钟），避免频繁全表扫描。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardMapper dashboardMapper;

    /**
     * 一次性返回全部看板数据（聚合接口，减少前端多次请求开销）
     */
    public DashboardVO getFullDashboard() {
        DashboardVO vo = new DashboardVO();

        // 基础计数（5 条简单 COUNT 查询）
        vo.setTotalProjects(dashboardMapper.countApprovedProjects());
        vo.setTotalInheritors(dashboardMapper.countApprovedInheritors());
        vo.setTotalUsers(dashboardMapper.countUsers());
        vo.setTotalActivities(dashboardMapper.countPublishedActivities());
        vo.setEndangeredCount(dashboardMapper.countEndangeredProjects());

        // ECharts 图表数据（5 条聚合查询）
        vo.setProjectByCity(dashboardMapper.projectCountByCity());
        vo.setProjectByStatus(dashboardMapper.projectCountByStatus());
        vo.setProjectByCategory(dashboardMapper.projectCountByCategory());
        vo.setInheritorByAge(dashboardMapper.inheritorCountByAge());
        vo.setInheritorByLevel(dashboardMapper.inheritorCountByLevel());

        return vo;
    }

    public PortalHomeStatsVO getPortalHomeStats() {
        PortalHomeStatsVO vo = new PortalHomeStatsVO();
        vo.setProjects(dashboardMapper.countApprovedProjects());
        vo.setInheritors(dashboardMapper.countApprovedInheritors());
        vo.setActivities(dashboardMapper.countPublishedActivities());
        vo.setUsers(dashboardMapper.countActivePortalUsers());
        return vo;
    }

    /** 单独获取地图热力数据（避免大屏地图频繁轮询时加载全量数据） */
    public Object getCityDistribution() {
        return dashboardMapper.projectCountByCity();
    }

    /** 单独获取保护状态饼图数据 */
    public Object getStatusDistribution() {
        return dashboardMapper.projectCountByStatus();
    }

    /** 单独获取传承人年龄段分布数据 */
    public Object getInheritorAgeDistribution() {
        return dashboardMapper.inheritorCountByAge();
    }
}
