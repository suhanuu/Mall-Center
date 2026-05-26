package com.wsh.hpu.pojo.dto.admin;

import lombok.Data;

@Data
public class OrderSettingDTO {
    private Integer normalOrderOvertime;//正常订单超时时间
    private Integer confirmOvertime;//自动确认收货时间
}
