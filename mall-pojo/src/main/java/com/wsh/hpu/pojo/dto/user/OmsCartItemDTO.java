package com.wsh.hpu.pojo.dto.user;

import lombok.Data;

@Data
public class OmsCartItemDTO {

    private Long productId;//商品id
    private Long productSkuId;//商品SKU id
    private Integer quantity;//商品数量
}
