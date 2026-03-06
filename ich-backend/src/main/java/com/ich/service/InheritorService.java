package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.InheritorProfileQueryDTO;
import com.ich.dto.InheritorProfileSaveDTO;
import com.ich.vo.InheritorProfileVO;
import com.ich.vo.LineageTreeVO;

import java.util.List;

/**
 * 传承人业务 Service
 */
public interface InheritorService {

    PageResult<InheritorProfileVO> pageQuery(InheritorProfileQueryDTO dto, boolean isPortal);

    List<com.ich.entity.InheritorProfile> listByIds(java.util.Collection<Long> idList);

    com.ich.entity.InheritorProfile getByUserId(Long userId);

    InheritorProfileVO getProfile(Long id);

    Long save(InheritorProfileSaveDTO dto);

    void update(InheritorProfileSaveDTO dto);

    void delete(Long id);

    void audit(Long id, String applyStatus, String remark);

    /** 获取指定项目的完整传承谱系树（供 ECharts 渲染） */
    List<LineageTreeVO> getLineageTree(Long projectId);

    void addLineage(Long masterId, Long apprenticeId, Long projectId,
                    Integer startYear, String relationDesc);

    void deleteLineage(Long lineageId);
}
