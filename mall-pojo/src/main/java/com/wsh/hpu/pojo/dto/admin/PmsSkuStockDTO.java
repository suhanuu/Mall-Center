package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PmsSkuStockDTO {
    private String skuCode;// 商品sku编码
    @NotNull
    @Min(value = 0)
    private BigDecimal price;// 商品价格
    @NotNull
    @Min(value = 0)
    private Integer stock;// 商品库存
    private String spData;// 商品销售属性，json格式
}
