package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.InheritorLogQueryDTO;
import com.ich.dto.InheritorLogSaveDTO;
import com.ich.entity.InheritorLog;
import com.ich.vo.InheritorLogVO;
import com.ich.vo.PortalInheritorLogVO;

import java.util.List;

public interface InheritorLogService extends IService<InheritorLog> {
    
    PageResult<InheritorLogVO> getLogPage(InheritorLogQueryDTO queryDTO);

    InheritorLogVO getLogDetail(Long id, Long inheritorId);

    void saveLog(InheritorLogSaveDTO dto, Long inheritorId);

    void updateLog(InheritorLogSaveDTO dto, Long inheritorId);

    void deleteLog(Long id, Long inheritorId);

    List<PortalInheritorLogVO> listPublicLogsByInheritorId(Long inheritorId);
}

