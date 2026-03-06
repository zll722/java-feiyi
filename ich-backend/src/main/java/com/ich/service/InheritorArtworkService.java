package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.InheritorArtworkQueryDTO;
import com.ich.entity.InheritorArtwork;
import com.ich.vo.InheritorArtworkVO;

public interface InheritorArtworkService extends IService<InheritorArtwork> {
    
    /**
     * 后台管理员分页查询传承人作品
     */
    PageResult<InheritorArtworkVO> getArtworkPage(InheritorArtworkQueryDTO queryDTO);

    /**
     * 传承人端获取作品详情（校验归属）
     */
    InheritorArtworkVO getArtworkDetail(Long id, Long inheritorId);

    /**
     * 添加本人作品
     */
    void saveArtwork(com.ich.dto.InheritorArtworkSaveDTO dto, Long inheritorId);

    /**
     * 修改本人作品
     */
    void updateArtwork(com.ich.dto.InheritorArtworkSaveDTO dto, Long inheritorId);

    /**
     * 删除本人作品
     */
    void deleteArtwork(Long id, Long inheritorId);

}
