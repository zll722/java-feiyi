package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.InheritorLogQueryDTO;
import com.ich.entity.InheritorLog;
import com.ich.vo.InheritorLogVO;

public interface InheritorLogService extends IService<InheritorLog> {
    
    /**
     * 后台管理员分页查询传承人日志
     */
    PageResult<InheritorLogVO> getLogPage(InheritorLogQueryDTO queryDTO);

    InheritorLogVO getLogDetail(Long id, Long inheritorId);

    void saveLog(com.ich.dto.InheritorLogSaveDTO dto, Long inheritorId);

    void updateLog(com.ich.dto.InheritorLogSaveDTO dto, Long inheritorId);

    void deleteLog(Long id, Long inheritorId);
}
