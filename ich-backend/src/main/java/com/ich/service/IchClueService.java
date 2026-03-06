package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.IchClueQueryDTO;
import com.ich.entity.IchClue;
import com.ich.vo.IchClueVO;

public interface IchClueService extends IService<IchClue> {
    
    /**
     * 后台分页查询线索
     */
    PageResult<IchClueVO> getCluePage(IchClueQueryDTO queryDTO);

    /**
     * 管理员审核线索
     */
    void auditClue(Long id, String status, String remark, Long auditorId);

    /**
     * 用户提交线索
     */
    void submitClue(com.ich.dto.IchClueSaveDTO dto);

    /**
     * 用户查询自己的线索
     */
    PageResult<IchClueVO> getMyCluePage(IchClueQueryDTO queryDTO);
}
