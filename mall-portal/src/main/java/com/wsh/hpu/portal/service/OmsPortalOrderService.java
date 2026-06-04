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
     * 创建支付 → 返回支付参数给前端
     * @param orderId
     * @return 支付宝返回HTML表单
     */
    String createPay(Long orderId);

    /**
     * 处理支付成功回调（由支付平台异步通知触发）
     * @param orderSn 订单号
     */
    void handlePaySuccess(String orderSn);

    /**
     * 支付成功回调（旧接口，前端同步调用，保留兼容）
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

    /**
     * 获取幂等健（前端下单调用，返回唯一个唯一token）
     * @return 幂等字符串
     */
    String generateIdempotentToken();
}
