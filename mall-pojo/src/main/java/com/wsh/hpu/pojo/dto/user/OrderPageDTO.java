package com.wsh.hpu.pojo.dto.user;

import lombok.Data;

@Data
public class OrderPageDTO {
    private Integer status;//订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭
    private Integer pageNum;
    private Integer pageSize;
}
