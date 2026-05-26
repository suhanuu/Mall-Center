package com.wsh.hpu.pojo.vo.admin;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PmsProductVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 品牌id
     */
    private Long brandId;

    /**
     * 关联商品分类表
     */
    private Long productCategoryId;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品主图
     */
    private String pic;

    /**
     * 货号
     */
    private String productSn;

    /**
     * 商品价格
     */
    private BigDecimal price;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 上架状态：0->下架 1->上架
     */
    private Integer publishStatus;

    /**
     * 副标题/卖点
     */
    private String subTitle;

    /**
     * 商品描述
     */
    private String description;

    /**
     * 搜索关键字
     */
    private String keywords;

    /**
     * 排序字段
     */
    private Integer sort;

    /**
     * 商品Sku
     */
    private List<PmsSkuStockVO> skuStatusList;

    /**
     * 父分类
     */
    private Long cateParentId;
}
