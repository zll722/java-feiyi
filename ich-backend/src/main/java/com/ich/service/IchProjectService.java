package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.IchProjectQueryDTO;
import com.ich.dto.IchProjectSaveDTO;
import com.ich.vo.IchProjectDetailVO;
import com.ich.vo.IchProjectVO;

/**
 * 非遗项目 Service
 */
public interface IchProjectService {

    /** 分页条件查询（前台：固定 auditStatus=APPROVED；后台：可传所有状态） */
    PageResult<IchProjectVO> pageQuery(IchProjectQueryDTO dto, boolean isPortal);

    /** 批量查询 */
    java.util.List<com.ich.entity.IchProject> listByIds(java.util.Collection<Long> idList);

    /** 查询详情 */
    IchProjectDetailVO getDetail(Long id, boolean isPortal);

    /** 新增项目（传承人提交 → PENDING；管理员直接 → APPROVED） */
    Long save(IchProjectSaveDTO dto);

    /** 修改项目 */
    void update(IchProjectSaveDTO dto);

    /** 逻辑删除 */
    void delete(Long id);

    /** 管理员审核 */
    void audit(Long id, String auditStatus, String remark);
}
