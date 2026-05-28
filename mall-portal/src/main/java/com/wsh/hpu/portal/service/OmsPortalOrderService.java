package com.wsh.hpu.portal.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.user.GenerateOrderDTO;
import com.wsh.hpu.pojo.dto.user.OrderPageDTO;
import com.wsh.hpu.pojo.vo.user.GenerOrderVO;
import com.wsh.hpu.pojo.vo.user.GetUserOrderDetainVO;
import com.wsh.hpu.pojo.vo.user.UserOrderDetailVO;

import java.util.List;

public interface OmsPortalOrderService {
    /**
     * 生成订单确认信息
     * @return
     */
    UserOrderDetailVO generateConfirmOrder(List<Long> cartIds );

    /**
     * 生成订单
     * @param generateOrderDTO
     * @return
     */
    GenerOrderVO generateOrder(GenerateOrderDTO generateOrderDTO);

    /**
     * 支付成功回调
     * @param id
     * @param payType
     */
    void paySucess(Long id, Integer payType);

    /**
     * 获取订单列表
     * @param orderPageDTO
     * @return
     */
    PageResult list(OrderPageDTO orderPageDTO);

    /**
     * 获取订单详情
     * @param orderId
     * @return
     */
    GetUserOrderDetainVO detail(Long orderId);

    /**
     * 取消订单
     * @param orderId
     */
    void cancelUserOrder(Long orderId);

    /**
     * 确认收货
     * @param orderId
     */
    void confirmReceiveOrder(Long orderId);

    /**
     * 删除订单
     * @param orderId
     */
    void deleteOrder(Long orderId);
}
