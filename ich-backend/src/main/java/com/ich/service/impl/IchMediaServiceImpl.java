package com.ich.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ich.common.FileUploadUtil;
import com.ich.common.PageResult;
import com.ich.common.ResultCode;
import com.ich.dto.IchMediaQueryDTO;
import com.ich.dto.IchMediaSaveDTO;
import com.ich.entity.IchMedia;
import com.ich.exception.BusinessException;
import com.ich.mapper.IchMediaMapper;
import com.ich.security.UserContext;
import com.ich.service.IchMediaService;
import com.ich.vo.IchMediaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 多媒体资料库 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IchMediaServiceImpl implements IchMediaService {

    private final IchMediaMapper  mediaMapper;
    private final FileUploadUtil  fileUploadUtil;

    @Override
    public String upload(MultipartFile file, String type) {
        return fileUploadUtil.upload(file, type);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(IchMediaSaveDTO dto) {
        IchMedia media = buildEntity(dto);
        media.setUploaderId(UserContext.getUserId());
        // 传承人/普通用户上传需审核，管理员直接通过
        String role = UserContext.getRole();
        media.setAuditStatus("ADMIN".equals(role) ? "APPROVED" : "PENDING");
        mediaMapper.insert(media);
        return media.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(IchMediaSaveDTO dto) {
        IchMedia exist = mediaMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资料不存在");
        }
        // 非管理员只能修改自己上传的资料
        if (!"ADMIN".equals(UserContext.getRole())
                && !exist.getUploaderId().equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权修改他人资料");
        }
        IchMedia media = buildEntity(dto);
        media.setId(dto.getId());
        mediaMapper.updateById(media);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        IchMedia exist = mediaMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资料不存在");
        }
        if (!"ADMIN".equals(UserContext.getRole())
                && !exist.getUploaderId().equals(UserContext.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权删除他人资料");
        }
        mediaMapper.deleteById(id);
    }

    @Override
    public IchMediaVO getById(Long id) {
        // 简单查询，直接复用分页方法取单条（生产可优化为单独 SQL）
        IchMedia media = mediaMapper.selectById(id);
        if (media == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资料不存在");
        }
        // 将 entity 转为 VO（基础字段映射）
        IchMediaVO vo = new IchMediaVO();
        vo.setId(media.getId());
        vo.setProjectId(media.getProjectId());
        vo.setUploaderId(media.getUploaderId());
        vo.setType(media.getType());
        vo.setTitle(media.getTitle());
        vo.setDescription(media.getDescription());
        vo.setFileUrl(media.getFileUrl());
        vo.setFileName(media.getFileName());
        vo.setFileSize(media.getFileSize());
        vo.setDuration(media.getDuration());
        vo.setCoverUrl(media.getCoverUrl());
        vo.setAuditStatus(media.getAuditStatus());
        vo.setAuditRemark(media.getAuditRemark());
        vo.setSortOrder(media.getSortOrder());
        vo.setCreateTime(media.getCreateTime());
        return vo;
    }

    @Override
    public PageResult<IchMediaVO> pageQuery(IchMediaQueryDTO dto) {
        Page<IchMediaVO> page = new Page<>(dto.getCurrent(), dto.getSize());
        Page<IchMediaVO> result = mediaMapper.selectMediaPage(
                page,
                dto.getProjectId(),
                dto.getUploaderId(),
                dto.getType(),
                dto.getAuditStatus(),
                dto.getTitle()
        );
        return PageResult.of(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, String auditStatus, String remark) {
        IchMedia exist = mediaMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资料不存在");
        }
        IchMedia update = new IchMedia();
        update.setId(id);
        update.setAuditStatus(auditStatus);
        update.setAuditRemark(remark);
        mediaMapper.updateById(update);
    }

    private IchMedia buildEntity(IchMediaSaveDTO dto) {
        IchMedia m = new IchMedia();
        m.setProjectId(dto.getProjectId());
        m.setType(dto.getType());
        m.setTitle(dto.getTitle());
        m.setDescription(dto.getDescription());
        m.setFileUrl(dto.getFileUrl());
        m.setFileName(dto.getFileName());
        m.setFileSize(dto.getFileSize());
        m.setDuration(dto.getDuration());
        m.setCoverUrl(dto.getCoverUrl());
        m.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        return m;
    }
}
