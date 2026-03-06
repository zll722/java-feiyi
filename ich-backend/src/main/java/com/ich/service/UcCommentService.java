package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.UcCommentQueryDTO;
import com.ich.entity.UcComment;
import com.ich.vo.UcCommentVO;

public interface UcCommentService extends IService<UcComment> {
    
    /**
     * 后台管理员分页查询评论（包含用户信息）
     */
    PageResult<UcCommentVO> getCommentPage(UcCommentQueryDTO queryDTO);

    /**
     * 封禁/恢复正常显示评论
     */
    void updateStatus(Long id, Integer status);

    /**
     * 用户发表评论及打分
     */
    void postComment(com.ich.dto.UcCommentSaveDTO dto);

    /**
     * 前台查询公开评论列表
     */
    PageResult<UcCommentVO> getPublicCommentPage(UcCommentQueryDTO queryDTO);
}
