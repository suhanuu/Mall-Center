package com.wsh.hpu.pojo.vo.user;

import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
     * 副标题/卖点
     */
    private String subTitle;


    /**
     * 搜索关键字
     */
    private String keywords;


    /**
     * 销量
     */
    private Integer sale;

    /**
     * 时间
     */
    private LocalDateTime createTime;

    /**
     * 品牌描述
     */
    private PmsBrandVO brand;
    /**
     *  商品sku库存信息
     */

    private List<PmsSkuStock> skuStockList;

}

