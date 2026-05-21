package com.wsh.hpu.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;

// 2. SKU实体
@Data

public class PmsSkuStock {
    private Long id;
    private Long productId;
    private String skuCode;
    private BigDecimal price;
    private Integer stock;
    private Integer lowStock;
    private String pic;
    private String spData; // 销售属性JSON字符串
}