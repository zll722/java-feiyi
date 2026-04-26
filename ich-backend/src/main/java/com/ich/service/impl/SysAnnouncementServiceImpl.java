package com.ich.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.SysAnnouncementDTO;
import com.ich.dto.SysAnnouncementQueryDTO;
import com.ich.entity.SysAnnouncement;
import com.ich.exception.BusinessException;
import com.ich.mapper.SysAnnouncementMapper;
import com.ich.service.SysAnnouncementService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysAnnouncementServiceImpl extends ServiceImpl<SysAnnouncementMapper, SysAnnouncement> implements SysAnnouncementService {

    @Override
    public PageResult<SysAnnouncement> getAnnouncementPage(SysAnnouncementQueryDTO queryDTO) {
        Page<SysAnnouncement> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<SysAnnouncement> wrapper = new LambdaQueryWrapper<>();

        wrapper.like(StrUtil.isNotBlank(queryDTO.getTitle()), SysAnnouncement::getTitle, queryDTO.getTitle())
                .eq(StrUtil.isNotBlank(queryDTO.getTargetRole()), SysAnnouncement::getTargetRole, queryDTO.getTargetRole())
                .eq(queryDTO.getStatus() != null, SysAnnouncement::getStatus, queryDTO.getStatus())
                .orderByDesc(SysAnnouncement::getIsTop)
                .orderByDesc(SysAnnouncement::getCreateTime);

        Page<SysAnnouncement> announcementPage = this.page(page, wrapper);
        return new PageResult<>(announcementPage.getTotal(), announcementPage.getRecords());
    }

    @Override
    public void saveAnnouncement(SysAnnouncementDTO dto, Long publisherId) {
        SysAnnouncement announcement = BeanUtil.copyProperties(dto, SysAnnouncement.class);
        announcement.setPublisherId(publisherId);
        if (announcement.getStatus() == null) {
            announcement.setStatus(1);
        }
        if (announcement.getIsTop() == null) {
            announcement.setIsTop(0);
        }
        if (StrUtil.isBlank(announcement.getTargetRole())) {
            announcement.setTargetRole("ALL");
        }
        this.save(announcement);
    }

    @Override
    public void updateAnnouncement(Long id, SysAnnouncementDTO dto) {
        SysAnnouncement announcement = BeanUtil.copyProperties(dto, SysAnnouncement.class);
        announcement.setId(id);
        this.updateById(announcement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        this.removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysAnnouncement announcement = new SysAnnouncement();
        announcement.setId(id);
        announcement.setStatus(status);
        this.updateById(announcement);
    }

    @Override
    public List<SysAnnouncement> listPortalAnnouncements() {
        LambdaQueryWrapper<SysAnnouncement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAnnouncement::getStatus, 1)
                .and(w -> w.eq(SysAnnouncement::getTargetRole, "ALL").or().eq(SysAnnouncement::getTargetRole, "USER"))
                .orderByDesc(SysAnnouncement::getIsTop)
                .orderByDesc(SysAnnouncement::getCreateTime)
                .last("limit 5");
        return this.list(wrapper);
    }

    @Override
    public SysAnnouncement getPortalAnnouncementDetail(Long id) {
        LambdaQueryWrapper<SysAnnouncement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAnnouncement::getId, id)
                .eq(SysAnnouncement::getStatus, 1)
                .and(w -> w.eq(SysAnnouncement::getTargetRole, "ALL").or().eq(SysAnnouncement::getTargetRole, "USER"));
        SysAnnouncement announcement = this.getOne(wrapper, false);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在或不可见");
        }
        return announcement;
    }
}
