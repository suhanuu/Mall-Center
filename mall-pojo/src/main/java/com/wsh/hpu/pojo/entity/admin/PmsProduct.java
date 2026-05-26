package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品表
 */
@Data
@TableName("pms_product")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PmsProduct implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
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
     * 删除状态：0->未删除 1->已删除
     */
    private Integer deleteStatus;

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
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}