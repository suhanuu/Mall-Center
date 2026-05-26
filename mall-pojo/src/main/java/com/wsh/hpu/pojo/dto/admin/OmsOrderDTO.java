package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OmsOrderDTO {

    @NotNull
    private Long orderId; //订单ID
    @NotBlank
    private String deliveryCompany;//配送公司
    @NotBlank
    private String deliverySn;//配送单号

}
