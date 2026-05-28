package com.wsh.hpu.pojo.entity.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    private Long id;
    private String orderSn;
    private Integer totalAmount;
    private Integer payAmount;
    private Integer status;
    private LocalDateTime createTime;
}
