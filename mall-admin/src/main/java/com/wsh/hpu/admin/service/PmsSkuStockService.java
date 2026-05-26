package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.dto.admin.PmsSkuStockDTO;
import com.wsh.hpu.pojo.vo.admin.PmsSkuStockVO;

import java.util.List;

public interface PmsSkuStockService {
    /**
     * 根据商品id和关键字段获取SKU库存列表
     * @param pid
     * @param keyword
     * @return
     */
    List<PmsSkuStockVO> getSkuStock(Long pid, String keyword);

    /**
     * 批量修改商品库存
     * @param pid
     * @param pmsSkuStockDTOList
     */
    void updateSkuStock(Long pid, List<PmsSkuStockDTO> pmsSkuStockDTOList);
}
