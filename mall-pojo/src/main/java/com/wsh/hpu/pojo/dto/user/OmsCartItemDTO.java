package com.wsh.hpu.pojo.dto.user;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OmsCartItemDTO {

    @NotNull(message = "商品ID不能为空")
    private Long productId;//商品id

    private Long productSkuId;//商品SKU id
    private Integer quantity;//商品数量
}
