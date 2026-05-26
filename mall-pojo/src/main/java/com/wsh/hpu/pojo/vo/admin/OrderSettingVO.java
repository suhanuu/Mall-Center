package com.wsh.hpu.pojo.vo.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSettingVO {
    private Long id;
    private Integer normalOrderOvertime;//正常订单超时时间
    private Integer confirmOvertime;//自动确认收货时间
}
