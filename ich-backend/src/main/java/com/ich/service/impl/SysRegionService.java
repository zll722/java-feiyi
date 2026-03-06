package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.entity.SysRegion;
import com.ich.mapper.SysRegionMapper;
import com.ich.vo.RegionTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 行政区划 Service（含三级树构建）
 */
@Service
@RequiredArgsConstructor
public class SysRegionService {

    private final SysRegionMapper regionMapper;

    /**
     * 获取山东省三级行政区划树
     *
     * <p>算法：一次 SELECT 全表 → 内存分组构建树（三次遍历，O(N)）
     * <ol>
     *   <li>按 level=1（省）筛出根节点</li>
     *   <li>按 parentCode 分组构建 Map</li>
     *   <li>递归/分层装配 children</li>
     * </ol>
     * N ≈ 200 条（省1 + 市16 + 县区160+），一次全加载性能足够，可加缓存。
     */
    public List<RegionTreeVO> getRegionTree() {
        // 1. 一次查出全部地区，按 sort_order 排序
        List<SysRegion> all = regionMapper.selectList(
                new LambdaQueryWrapper<SysRegion>().orderByAsc(SysRegion::getLevel, SysRegion::getSortOrder)
        );

        // 2. 转 VO 并建立 code→VO 映射
        Map<String, RegionTreeVO> voMap = new LinkedHashMap<>();
        for (SysRegion r : all) {
            voMap.put(r.getCode(), toVO(r));
        }

        // 3. 构建父子关系
        List<RegionTreeVO> roots = new ArrayList<>();
        for (SysRegion r : all) {
            RegionTreeVO vo = voMap.get(r.getCode());
            if (r.getParentCode() == null || r.getParentCode().isBlank()) {
                roots.add(vo);
            } else {
                RegionTreeVO parent = voMap.get(r.getParentCode());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(vo);
                }
            }
        }
        return roots;
    }

    /**
     * 仅获取地级市列表（扁平，用于下拉选择器）
     */
    public List<RegionTreeVO> getCityList() {
        List<SysRegion> cities = regionMapper.selectList(
                new LambdaQueryWrapper<SysRegion>()
                        .eq(SysRegion::getLevel, 2)
                        .orderByAsc(SysRegion::getSortOrder)
        );
        return cities.stream().map(this::toVO).collect(Collectors.toList());
    }

    private RegionTreeVO toVO(SysRegion r) {
        RegionTreeVO vo = new RegionTreeVO();
        vo.setCode(r.getCode());
        vo.setName(r.getName());
        vo.setLevel(r.getLevel());
        vo.setLongitude(r.getLongitude());
        vo.setLatitude(r.getLatitude());
        return vo;
    }
}
