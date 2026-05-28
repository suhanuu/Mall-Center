package com.wsh.hpu.pojo.dto.user;

import lombok.Data;

import java.util.List;

@Data
public class GenerateOrderDTO {
    private Integer payType; // 1:支付宝 2:微信
    private List<Long> cartIds;
}
