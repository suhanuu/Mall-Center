package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("oms_order_setting")
public class OrderSetting {
    private Long id;// id
    private Integer normalOrderOvertime;//正常订单超时时间
    private Integer confirmOvertime;//自动确认收货时间
}
