package com.ich.service;

import com.ich.common.PageResult;
import com.ich.dto.UcCollectionQueryDTO;
import com.ich.vo.UcCollectionVO;

public interface UcCollectionService {

    /** 获取当前用户的收藏列表 */
    PageResult<UcCollectionVO> pageQueryMyCollections(UcCollectionQueryDTO dto);

    /** 添加/取消收藏 */
    void toggleCollection(String targetType, Long targetId);

    /** 判断是否已收藏 */
    boolean isCollected(String targetType, Long targetId);
}
