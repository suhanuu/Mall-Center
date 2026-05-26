package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PmsProductCategoryMapper extends BaseMapper<PmsProductCategory> {
    /**
     * 修改显示状态
     *
     * @param ids
     * @param showStatus
     */
    void updateShowStatus(List<Long> ids, Integer showStatus);

    /**
     * 修改导航栏显示状态
     * @param ids
     * @param navStatus
     */
    void updateNavStatus(List<Long> ids, Integer navStatus);
}
