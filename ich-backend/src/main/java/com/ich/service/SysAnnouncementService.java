package com.ich.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ich.common.PageResult;
import com.ich.dto.SysAnnouncementDTO;
import com.ich.dto.SysAnnouncementQueryDTO;
import com.ich.entity.SysAnnouncement;

import java.util.List;

public interface SysAnnouncementService extends IService<SysAnnouncement> {
    
    PageResult<SysAnnouncement> getAnnouncementPage(SysAnnouncementQueryDTO queryDTO);

    void saveAnnouncement(SysAnnouncementDTO dto, Long publisherId);

    void updateAnnouncement(Long id, SysAnnouncementDTO dto);

    void deleteAnnouncement(Long id);
    
    void updateStatus(Long id, Integer status);

    List<SysAnnouncement> listPortalAnnouncements();

    SysAnnouncement getPortalAnnouncementDetail(Long id);
}

