package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.OmsOrderPageDTO;
import com.wsh.hpu.pojo.vo.OmsOrderVO;

public interface OmsOrderService {
    /**
     * 分页查询订单
     * @param omsOrderPageDTO
     * @return
     */
    PageResult list(OmsOrderPageDTO omsOrderPageDTO);

    /**
     * 获取订单详情
     * @param id
     * @return
     */
    OmsOrderVO getOrder(Long id);
}
