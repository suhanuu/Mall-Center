package com.wsh.hpu.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonAppend;
import lombok.Data;

@Data
public class OmsOrderPageDTO {
    private String orderSn; // 订单编号
    private Integer status; // 订单状态：0待付款 1待发货 2已发货 3已完成 4已关闭
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createTime; //创建时间
    private Integer pageNum = 1; // 当前页码
    private Integer pageSize = 10;// 每页数量
}
