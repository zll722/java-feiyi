package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.dto.LineageSaveDTO;
import com.ich.entity.InheritorLineage;
import com.ich.vo.LineageTreeVO;

import java.util.List;

public interface InheritorLineageService extends IService<InheritorLineage> {
    
    /**
     * 获取指定项目下的完整传承谱系图谱（树状结构）
     */
    List<LineageTreeVO> getProjectLineageTree(Long projectId);

    /**
     * 新增师徒关系
     */
    void saveLineage(LineageSaveDTO dto);

    /**
     * 更新师徒关系
     */
    void updateLineage(Long id, LineageSaveDTO dto);

    /**
     * 解除师徒关系（删除）
     */
    void deleteLineage(Long id);
}
