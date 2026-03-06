package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.InheritorProfileQueryDTO;
import com.ich.dto.InheritorProfileSaveDTO;
import com.ich.entity.InheritorLineage;
import com.ich.entity.InheritorProfile;
import com.ich.exception.BusinessException;
import com.ich.mapper.InheritorLineageMapper;
import com.ich.mapper.InheritorProfileMapper;
import com.ich.security.UserContext;
import com.ich.service.InheritorService;
import com.ich.vo.InheritorProfileVO;
import com.ich.vo.LineageTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 传承人业务 Service 实现（含传承谱系树构建核心算法）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InheritorServiceImpl implements InheritorService {

    private final InheritorProfileMapper profileMapper;
    private final InheritorLineageMapper lineageMapper;

    // ============================================================
    // 传承人档案 CRUD
    // ============================================================

    @Override
    public PageResult<InheritorProfileVO> pageQuery(InheritorProfileQueryDTO dto, boolean isPortal) {
        String applyStatus = isPortal ? "APPROVED" : dto.getApplyStatus();
        long offset = (dto.getCurrent() - 1) * dto.getSize();

        List<InheritorProfileVO> list = profileMapper.selectProfileList(
                dto.getRealName(), dto.getRegionCode(), dto.getLevel(),
                applyStatus, offset, dto.getSize()
        );
        long total = profileMapper.countProfileList(
                dto.getRealName(), dto.getRegionCode(), dto.getLevel(), applyStatus
        );

        PageResult<InheritorProfileVO> result = new PageResult<>();
        result.setRecords(list);
        result.setTotal(total);
        result.setCurrent(dto.getCurrent());
        result.setSize(dto.getSize());
        result.setPages((total + dto.getSize() - 1) / dto.getSize());
        return result;
    }

    @Override
    public List<InheritorProfile> listByIds(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return Collections.emptyList();
        }
        return profileMapper.selectBatchIds(idList);
    }

    @Override
    public InheritorProfile getByUserId(Long userId) {
        LambdaQueryWrapper<InheritorProfile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(InheritorProfile::getUserId, userId)
                    .eq(InheritorProfile::getDeleted, 0);
        return profileMapper.selectOne(queryWrapper);
    }

    @Override
    public InheritorProfileVO getProfile(Long id) {
        InheritorProfileVO vo = profileMapper.selectProfileVO(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "传承人档案不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(InheritorProfileSaveDTO dto) {
        InheritorProfile profile = buildEntityFromDTO(dto);
        if (UserContext.hasRole("ADMIN")) {
            // 管理员代建档案，userId 设为 0L（占位，表示由系统/管理员创建）
            profile.setUserId(0L);
        } else {
            profile.setUserId(UserContext.getUserId());
        }
        profile.setApplyStatus("PENDING");
        profileMapper.insert(profile);
        return profile.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(InheritorProfileSaveDTO dto) {
        InheritorProfile exist = profileMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "传承人档案不存在");
        }
        // 传承人只能修改自己的档案；管理员可修改任何档案
        if (!UserContext.hasRole("ADMIN")) {
            Long currentUserId = UserContext.getUserId();
            if (currentUserId == null || !currentUserId.equals(exist.getUserId())) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权修改他人档案");
            }
        }
        InheritorProfile profile = buildEntityFromDTO(dto);
        profile.setId(dto.getId());
        profileMapper.updateById(profile);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        profileMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, String applyStatus, String remark) {
        InheritorProfile exist = profileMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "传承人档案不存在");
        }
        InheritorProfile update = new InheritorProfile();
        update.setId(id);
        update.setApplyStatus(applyStatus);
        update.setApplyRemark(remark);
        profileMapper.updateById(update);
    }

    // ============================================================
    // 传承谱系树构建（核心难点）
    // ============================================================

    @Override
    public List<LineageTreeVO> getLineageTree(Long projectId) {
        // 1. 一次性查出该项目下所有师徒关系（扁平列表）
        List<InheritorLineageMapper.LineageRelationDO> relations =
                lineageMapper.selectRelationsByProjectId(projectId);

        if (relations == null || relations.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 构建 masterId → apprenticeId 的邻接表，同时收集所有出现过的 apprenticeId
        Map<Long, List<InheritorLineageMapper.LineageRelationDO>> masterToRelations = new HashMap<>();
        Set<Long> allApprenticeIds = new HashSet<>();

        for (InheritorLineageMapper.LineageRelationDO rel : relations) {
            masterToRelations
                    .computeIfAbsent(rel.getMasterId(), k -> new ArrayList<>())
                    .add(rel);
            allApprenticeIds.add(rel.getApprenticeId());
        }

        // 3. 找出根节点：作为师傅出现且从未作为徒弟出现的传承人（谱系树的祖师）
        List<Long> rootMasterIds = masterToRelations.keySet().stream()
                .filter(id -> !allApprenticeIds.contains(id))
                .collect(Collectors.toList());

        // 4. 递归构建树（用 visited 防止数据异常导致的环路）
        Set<Long> visited = new HashSet<>();
        return rootMasterIds.stream()
                .map(rootId -> buildNode(rootId, relations, masterToRelations, visited))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 递归构建单个传承人节点
     *
     * @param inheritorId    当前传承人 ID
     * @param allRelations   所有关系（用于提取当前节点的根信息）
     * @param masterToRelations 邻接表（masterId → 其所有徒弟关系）
     * @param visited        已访问集合（防环）
     */
    private LineageTreeVO buildNode(
            Long inheritorId,
            List<InheritorLineageMapper.LineageRelationDO> allRelations,
            Map<Long, List<InheritorLineageMapper.LineageRelationDO>> masterToRelations,
            Set<Long> visited) {

        if (visited.contains(inheritorId)) {
            log.warn("传承谱系中检测到环路，传承人ID: {}", inheritorId);
            return null;
        }
        visited.add(inheritorId);

        // 从关系列表中取得该传承人的基础信息（作为师傅角色的第一条记录）
        LineageTreeVO node = new LineageTreeVO();
        node.setId(inheritorId);

        // 该传承人可能是根节点（无关系记录中的 master 信息），尝试从 master 侧取
        Optional<InheritorLineageMapper.LineageRelationDO> masterRecord = allRelations.stream()
                .filter(r -> r.getMasterId().equals(inheritorId))
                .findFirst();

        if (masterRecord.isPresent()) {
            InheritorLineageMapper.LineageRelationDO rel = masterRecord.get();
            node.setName(rel.getMasterName());
            node.setAvatar(rel.getMasterAvatar());
            node.setLevel(rel.getMasterLevel());
            node.setSpecialty(rel.getMasterSpecialty());
            node.setRegionName(rel.getMasterRegionName());
        } else {
            // 作为徒弟出现过，从 apprentice 侧取（例如：某人既是徒弟也是师傅）
            allRelations.stream()
                    .filter(r -> r.getApprenticeId().equals(inheritorId))
                    .findFirst()
                    .ifPresent(rel -> {
                        node.setName(rel.getApprenticeLevel());
                        node.setAvatar(rel.getApprenticeAvatar());
                        node.setLevel(rel.getApprenticeLevel());
                        node.setSpecialty(rel.getApprenticeSpecialty());
                        node.setRegionName(rel.getApprenticeRegionName());
                    });
        }

        // 递归构建子节点（徒弟）
        List<InheritorLineageMapper.LineageRelationDO> apprenticeRelations =
                masterToRelations.getOrDefault(inheritorId, Collections.emptyList());

        List<LineageTreeVO> children = new ArrayList<>();
        for (InheritorLineageMapper.LineageRelationDO rel : apprenticeRelations) {
            LineageTreeVO child = buildNode(rel.getApprenticeId(), allRelations, masterToRelations, new HashSet<>(visited));
            if (child != null) {
                // 将关系元数据挂在子节点上（供前端 tooltip 展示）
                LineageTreeVO.RelationInfo relationInfo = new LineageTreeVO.RelationInfo();
                relationInfo.setRelationDesc(rel.getRelationDesc());
                relationInfo.setStartYear(rel.getStartYear());
                relationInfo.setEndYear(rel.getEndYear());
                child.setRelationInfo(relationInfo);
                children.add(child);
            }
        }
        node.setChildren(children);

        return node;
    }

    // ============================================================
    // 师徒关系 CRUD
    // ============================================================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLineage(Long masterId, Long apprenticeId, Long projectId,
                           Integer startYear, String relationDesc) {
        // 防止重复添加
        long count = lineageMapper.selectCount(new LambdaQueryWrapper<InheritorLineage>()
                .eq(InheritorLineage::getMasterId,     masterId)
                .eq(InheritorLineage::getApprenticeId, apprenticeId)
                .eq(InheritorLineage::getProjectId,    projectId)
        );
        if (count > 0) {
            throw new BusinessException("该师徒关系在此项目下已存在");
        }
        InheritorLineage lineage = new InheritorLineage();
        lineage.setMasterId(masterId);
        lineage.setApprenticeId(apprenticeId);
        lineage.setProjectId(projectId);
        lineage.setStartYear(startYear);
        lineage.setRelationDesc(relationDesc);
        lineageMapper.insert(lineage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLineage(Long lineageId) {
        lineageMapper.deleteById(lineageId);
    }

    // ============================================================
    // 私有工具方法
    // ============================================================

    private InheritorProfile buildEntityFromDTO(InheritorProfileSaveDTO dto) {
        InheritorProfile p = new InheritorProfile();
        p.setRealName(dto.getRealName());
        p.setGender(dto.getGender());
        p.setBirthDate(dto.getBirthDate());
        p.setRegionCode(dto.getRegionCode());
        p.setAddress(dto.getAddress());
        p.setLevel(dto.getLevel());
        p.setSpecialty(dto.getSpecialty());
        p.setBio(dto.getBio());
        p.setHonor(dto.getHonor());
        p.setCertUrl(dto.getCertUrl());
        return p;
    }
}
