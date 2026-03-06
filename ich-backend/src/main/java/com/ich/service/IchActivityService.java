package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.IchActivityQueryDTO;
import com.ich.dto.IchActivitySaveDTO;
import com.ich.vo.IchActivityVO;

/**
 * 活动 Service
 */
public interface IchActivityService {

    PageResult<IchActivityVO> pageQuery(IchActivityQueryDTO dto, boolean isPortal);

    IchActivityVO getDetail(Long id);

    Long publish(IchActivitySaveDTO dto);

    void update(IchActivitySaveDTO dto);

    /** 下架活动（置为 CANCELLED） */
    void cancel(Long id);

    /** 标记活动结束（置为 FINISHED，可由定时任务调用） */
    void finish(Long id);
}
