package com.ich.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ich.entity.SysRegion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 行政区划 Mapper（直接继承 BaseMapper，无需自定义方法——树构建在 Service 层完成）
 */
@Mapper
public interface SysRegionMapper extends BaseMapper<SysRegion> {
}
