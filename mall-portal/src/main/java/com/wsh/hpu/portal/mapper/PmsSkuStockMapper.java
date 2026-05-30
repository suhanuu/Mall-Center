package com.wsh.hpu.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PmsSkuStockMapper extends BaseMapper<PmsSkuStock> {

    /**
     * 原子扣减库存 UPDATE ... SET stock = stock - ? WHERE id = ? AND stock >= ?
     * @return 影响行数，0 表示库存不足
     */
    int reduceStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    /**
     * 恢复库存（取消订单/退款时用）
     */
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
