package com.wsh.hpu.pojo.vo.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PmsSkuStockVO {
    private Long id;// 商品id
    private Long productId;// 商品sku编号
    private String skuCode;// 商品sku编码
    private BigDecimal price;// 商品价格
    private Integer stock;// 商品库存
    private String spData;// 商品销售属性，json格式

}
