package com.wsh.hpu.portal.service;

import com.wsh.hpu.pojo.vo.user.GenerOrderVO;

public interface SeckillService {
    /**
     * 秒杀下单
     * @param skuId           SKU ID
     * @param quantity         购买数量
     * @param idempotentKey    幂等键（防重复提交）
     * @return 订单信息
     */
    GenerOrderVO placeSeckillOrder(Long skuId, Integer quantity, String idempotentKey);

    /**
     * 将指定 SKU 库存预热到 Redis
     * @param skuId SKU ID
     */
    void preheatStock(Long skuId);
}
