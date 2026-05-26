package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OmsOrderUpdateAdressDTO {
    @NotNull
    private Long orderId;//订单ID
    @NotBlank
    private String receiverName;//收货人姓名
    @NotBlank
    private String receiverPhone;//收货人电话
    @NotBlank
    private String receiverDetailAddress;//收货详细地址
}
