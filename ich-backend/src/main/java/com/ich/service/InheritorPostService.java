package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.InheritorPostQueryDTO;
import com.ich.entity.InheritorPost;
import com.ich.vo.InheritorPostVO;

public interface InheritorPostService extends IService<InheritorPost> {
    
    /**
     * 后台管理员分页查询动态
     */
    PageResult<InheritorPostVO> getPostPage(InheritorPostQueryDTO queryDTO);

}
