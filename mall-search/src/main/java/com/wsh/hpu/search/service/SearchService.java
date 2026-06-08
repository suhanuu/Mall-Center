package com.wsh.hpu.search.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.search.dto.ProductSearchDTO;

/**
 * 商品服务搜索接口
 */
public interface SearchService {

    /**
     * 根据搜索条件查询商品
     * @param productSearchDTO 搜索条件（关键词、品牌、分类、价格、排序、分页）
     * @return 分页搜索结果
     */
    PageResult search(ProductSearchDTO productSearchDTO);
}
