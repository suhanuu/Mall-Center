package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.OmsOrderDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderPageDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderUpdateAdressDTO;
import com.wsh.hpu.pojo.vo.admin.OmsOrderVO;

import java.util.List;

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

    /**
     * 批量发货
     * @param omsOrderDTO
     */
    void updateDelivery(OmsOrderDTO omsOrderDTO);

    /**
     * 批量关闭订单
     * @param ids
     */
    void updateClose(List<Long> ids);

    /**
     * 批量删除订单
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 修改收货人信息
     * @param omsOrderUpdateAdressDTO
     */
    void updateReceiverInfo(OmsOrderUpdateAdressDTO omsOrderUpdateAdressDTO);

    /**
     * 修改订单备注
     * @param orderId
     * @param note
     */
    void updateNote(Long orderId, String note);
}
