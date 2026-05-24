package com.wsh.hpu.pojo.dto;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PmsProductDTO {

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
    @NotBlank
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
    @NotNull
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
     * 销量
     */
    private Integer sale;

    /**
     * 商品sku库存信息
     */
    private List<PmsSkuStockDTO> skuStockList;//商品sku库存信息


}
