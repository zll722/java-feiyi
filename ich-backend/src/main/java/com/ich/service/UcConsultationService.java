package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.UcConsultationQueryDTO;
import com.ich.entity.UcConsultation;
import com.ich.vo.UcConsultationVO;

public interface UcConsultationService extends IService<UcConsultation> {
    
    /**
     * 后台分页查询咨询列表
     */
    PageResult<UcConsultationVO> getConsultationPage(UcConsultationQueryDTO queryDTO);

    /**
     * 传承人回复咨询
     */
    void replyConsultation(Long id, Long inheritorId, String answer);

    /**
     * 用户提交咨询
     */
    void submitConsultation(Long inheritorId, String question);

    /**
     * 普通用户查看自己的咨询列表（含传承人回复）
     */
    PageResult<UcConsultationVO> getMyConsultations(int current, int size);
}
