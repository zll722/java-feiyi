package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.IchMediaQueryDTO;
import com.ich.dto.IchMediaSaveDTO;
import com.ich.vo.IchMediaVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 多媒体资料库 Service
 */
public interface IchMediaService {

    /**
     * 上传文件（校验后存本地，返回可访问 URL）
     *
     * @param file 上传的文件
     * @param type 类型 IMAGE / VIDEO / DOCUMENT
     * @return 文件 URL
     */
    String upload(MultipartFile file, String type);

    /**
     * 保存资料元数据（新增或修改）
     */
    Long save(IchMediaSaveDTO dto);

    void update(IchMediaSaveDTO dto);

    void delete(Long id);

    IchMediaVO getById(Long id);

    PageResult<IchMediaVO> pageQuery(IchMediaQueryDTO dto);

    /** 管理员审核 */
    void audit(Long id, String auditStatus, String remark);
}
