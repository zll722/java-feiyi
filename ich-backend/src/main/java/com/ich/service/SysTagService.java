package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.dto.SysTagDTO;
import com.ich.entity.SysTag;

import java.util.List;

public interface SysTagService extends IService<SysTag> {
    
    List<SysTag> listAllTags();

    void saveTag(SysTagDTO dto);

    void updateTag(Long id, SysTagDTO dto);

    void deleteTag(Long id);
}
