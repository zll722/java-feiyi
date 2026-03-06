package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.dto.LineageSaveDTO;
import com.ich.entity.InheritorLineage;
import com.ich.mapper.InheritorLineageMapper;
import com.ich.service.InheritorLineageService;
import com.ich.vo.LineageTreeVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InheritorLineageServiceImpl extends ServiceImpl<InheritorLineageMapper, InheritorLineage> implements InheritorLineageService {

    @Override
    public List<LineageTreeVO> getProjectLineageTree(Long projectId) {
        // 1. 查询该项目下所有的师徒关系（平铺结构）
        List<InheritorLineageMapper.LineageRelationDO> relations = baseMapper.selectRelationsByProjectId(projectId);
        if (CollUtil.isEmpty(relations)) {
            return new ArrayList<>();
        }

        // 2. 找到所有作为 "师傅" 但从未在当前项目中作为 "徒弟" 的节点，这些就是顶级根节点
        List<Long> apprenticeIds = relations.stream()
                .map(InheritorLineageMapper.LineageRelationDO::getApprenticeId)
                .collect(Collectors.toList());

        List<LineageTreeVO> roots = new ArrayList<>();
        
        // 我们用一个 Map 来防止对象重复创建，提升查找效率
        // key=传承人ID, value=该传承人对应的树节点 VO
        Map<Long, LineageTreeVO> nodeMap = new java.util.HashMap<>();

        for (InheritorLineageMapper.LineageRelationDO relation : relations) {
            // 组装师傅节点 (如果不存在则创建)
            Long masterId = relation.getMasterId();
            LineageTreeVO masterNode = nodeMap.computeIfAbsent(masterId, k -> {
                LineageTreeVO vo = new LineageTreeVO();
                vo.setId(masterId);
                vo.setName(relation.getMasterName());
                vo.setAvatar(relation.getMasterAvatar());
                vo.setLevel(relation.getMasterLevel());
                vo.setSpecialty(relation.getMasterSpecialty());
                vo.setRegionName(relation.getMasterRegionName());
                vo.setChildren(new ArrayList<>());
                return vo;
            });

            // 组装徒弟节点 (如果不存在则创建)
            Long apprenticeId = relation.getApprenticeId();
            LineageTreeVO apprenticeNode = nodeMap.computeIfAbsent(apprenticeId, k -> {
                LineageTreeVO vo = new LineageTreeVO();
                vo.setId(apprenticeId);
                vo.setName(relation.getApprenticeName());
                vo.setAvatar(relation.getApprenticeAvatar());
                vo.setLevel(relation.getApprenticeLevel());
                vo.setSpecialty(relation.getApprenticeSpecialty());
                vo.setRegionName(relation.getApprenticeRegionName());
                vo.setChildren(new ArrayList<>());
                return vo;
            });

            // 设置徒弟节点上的“拜师信息”（作为边数据）
            LineageTreeVO.RelationInfo rInfo = new LineageTreeVO.RelationInfo();
            rInfo.setLineageId(relation.getLineageId());
            rInfo.setProjectId(relation.getProjectId());
            rInfo.setStartYear(relation.getStartYear());
            rInfo.setEndYear(relation.getEndYear());
            rInfo.setRelationDesc(relation.getRelationDesc());
            apprenticeNode.setRelationInfo(rInfo);

            // 将徒弟塞入师傅的 children
            masterNode.getChildren().add(apprenticeNode);
        }

        // 挑选出根节点（师傅ID不在全部徒弟ID列表中即为根节点）
        for (InheritorLineageMapper.LineageRelationDO relation : relations) {
            if (!apprenticeIds.contains(relation.getMasterId())) {
                LineageTreeVO root = nodeMap.get(relation.getMasterId());
                if (!roots.contains(root)) { // 避免同一个师傅收多个徒弟时重复加入 roots
                    roots.add(root);
                }
            }
        }

        return roots;
    }

    @Override
    public void saveLineage(LineageSaveDTO dto) {
        // 重复性检查
        long count = this.count(new LambdaQueryWrapper<InheritorLineage>()
                .eq(InheritorLineage::getMasterId, dto.getMasterId())
                .eq(InheritorLineage::getApprenticeId, dto.getApprenticeId())
                .eq(InheritorLineage::getProjectId, dto.getProjectId()));
        if (count > 0) {
            throw new RuntimeException("该师徒关系已存在，无法重复添加");
        }
        
        // 闭环检查（避免 A 是 B 师傅的徒弟，又收 B 为徒弟导致循环图，此处的简单预防）
        if (dto.getMasterId().equals(dto.getApprenticeId())) {
             throw new RuntimeException("师傅和徒弟不能为同一人");
        }

        InheritorLineage lineage = BeanUtil.copyProperties(dto, InheritorLineage.class);
        this.save(lineage);
    }

    @Override
    public void updateLineage(Long id, LineageSaveDTO dto) {
        InheritorLineage lineage = BeanUtil.copyProperties(dto, InheritorLineage.class);
        lineage.setId(id);
        this.updateById(lineage);
    }

    @Override
    public void deleteLineage(Long id) {
        this.removeById(id);
    }
}
