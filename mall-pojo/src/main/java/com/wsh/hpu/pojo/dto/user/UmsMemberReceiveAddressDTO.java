package com.wsh.hpu.pojo.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UmsMemberReceiveAddressDTO {

    @NotBlank(message = "收货人姓名不能为空")
    private String name;

    @NotBlank(message = "联系电话不能为空")
    private String phoneNumber;

    private String province;

    private String city;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;
}
