package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.UcUgcContentQueryDTO;
import com.ich.entity.UcUgcContent;
import com.ich.vo.UcUgcContentVO;

public interface UcUgcContentService extends IService<UcUgcContent> {
    
    /**
     * 后台分页查询 UGC 用户共建内容
     */
    PageResult<UcUgcContentVO> getUgcPage(UcUgcContentQueryDTO queryDTO);

    /**
     * 更新状态：隐藏/通过
     */
    void updateStatus(Long id, Integer status);
}
