package com.wsh.hpu.pojo.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class GenerateOrderDTO {

    @NotNull(message = "支付方式不能为空")
    private Integer payType; // 1:支付宝 2:微信

    @NotEmpty(message = "购物车ID不能为空")
    private List<Long> cartIds;

    @NotBlank(message = "幂等key不能为空")
    private String idempotentKey;
}
