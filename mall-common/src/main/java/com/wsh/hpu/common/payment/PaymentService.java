package com.wsh.hpu.common.payment;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付服务抽象接口
 * 支付宝和微信支付都实现此接口，便于统一调用和扩展
 */
public interface PaymentService {

    /**
     * 创建支付 → 返回给前端的支付参数
     * @param orderSn   订单号
     * @param amount    支付金额（元）
     * @param subject   商品标题
     * @return 支付宝返回HTML表单 / 微信返回JSAPI参数
     */
    String createPay(String orderSn, BigDecimal amount, String subject);

    /**
     * 验证异步通知签名
     * @param params 支付平台POST过来的参数
     * @return true=验签通过且支付成功
     */
    boolean verifyNotify(Map<String, String> params);

    /**
     * 申请退款
     * @param orderSn       订单号
     * @param refundAmount  退款金额
     * @param totalAmount   原订单金额
     * @return true=退款成功
     */
    boolean refund(String orderSn, BigDecimal refundAmount, BigDecimal totalAmount);

    /**
     * 查询支付状态（供前端轮询或定时任务使用）
     * @param orderSn 订单号
     * @return 交易状态：WAIT_BUYER_PAY / TRADE_SUCCESS / TRADE_CLOSED
     */
    String queryPayStatus(String orderSn);

    /**
     * 返回支付类型
     * @return 1=支付宝，2=微信
     */
    Integer getPayType();
}
