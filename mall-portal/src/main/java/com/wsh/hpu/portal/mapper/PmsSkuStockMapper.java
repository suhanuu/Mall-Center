package com.wsh.hpu.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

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

    /**
     * 同步库存（仅在 Redis 值小于 MySQL 值时更新，保证不覆盖已售出）
     * 即：如果 MySQL 里的库存比 Redis 多，说明有订单扣了 Redis 但没同步 → 同步
     *     如果 MySQL 里的库存和 Redis 一样或更少 → 跳过
     */
    @Update("UPDATE pms_sku_stock SET stock = #{stock} WHERE id = #{id} AND stock > #{stock}")
    int syncStock(@Param("id") Long id, @Param("stock") Integer stock);
}
