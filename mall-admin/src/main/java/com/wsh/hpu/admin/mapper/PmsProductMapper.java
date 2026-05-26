package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PmsProductMapper extends BaseMapper<PmsProduct> {
    /**
     * 批量修改商品上架状态
     * @param ids
     * @param publishStatus
     */
    void updatePublishStatus(List<Long> ids, Integer publishStatus);

    /**
     * 批量修改商品删除状态
     * @param ids
     * @param deleteStatus
     */
    void updateDeleteStatus(List<Long> ids, Integer deleteStatus);
}
