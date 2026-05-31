package com.wsh.hpu.common.payment;

import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝支付服务实现
 * 使用支付宝沙箱环境，alipay-sdk-java 进行支付/退款/查询操作
 */
@Service("alipayService")
@Slf4j
public class AlipayServiceImpl implements PaymentService {

    @Autowired
    private AlipayConfig alipayConfig;

    private AlipayClient alipayClient;

    @PostConstruct
    public void init() {
        this.alipayClient = new DefaultAlipayClient(
                alipayConfig.getGatewayUrl(),
                alipayConfig.getAppId(),
                alipayConfig.getPrivateKey(),
                alipayConfig.getFormat(),
                alipayConfig.getCharset(),
                alipayConfig.getAlipayPublicKey(),
                alipayConfig.getSignType()
        );
        log.info("支付宝客户端初始化完成，网关: {}", alipayConfig.getGatewayUrl());
    }

    /**
     * 创建电脑网站支付 → 返回 HTML 表单，前端直接渲染即可跳转支付宝收银台
     */
    @Override
    public String createPay(String orderSn, BigDecimal amount, String subject) {
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        request.setReturnUrl(alipayConfig.getReturnUrl());

        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("out_trade_no", orderSn);
        bizContent.put("total_amount", amount.toString());
        bizContent.put("subject", subject);
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        request.setBizContent(JSONUtil.toJsonStr(bizContent));

        try {
            String form = alipayClient.pageExecute(request).getBody();
            log.info("创建支付订单成功，orderSn: {}, amount: {}", orderSn, amount);
            return form;
        } catch (AlipayApiException e) {
            log.error("创建支付订单失败，orderSn: {}", orderSn, e);
            throw new RuntimeException("支付宝下单失败：" + e.getErrMsg());
        }
    }

    /**
     * 验证支付宝异步通知签名
     */
    @Override
    public boolean verifyNotify(Map<String, String> params) {
        try {
            boolean signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getAlipayPublicKey(),
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType()
            );

            if (!signVerified) {
                log.error("支付宝异步通知验签失败");
                return false;
            }

            String tradeStatus = params.get("trade_status");
            log.info("支付宝异步通知，订单号: {}, 交易状态: {}",
                    params.get("out_trade_no"), tradeStatus);

            return "TRADE_SUCCESS".equals(tradeStatus)
                    || "TRADE_FINISHED".equals(tradeStatus);

        } catch (AlipayApiException e) {
            log.error("支付宝异步通知验签异常", e);
            return false;
        }
    }

    /**
     * 支付宝退款
     */
    @Override
    public boolean refund(String orderSn, BigDecimal refundAmount, BigDecimal totalAmount) {
        AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();

        Map<String, Object> bizContent = new HashMap<>();
        bizContent.put("out_trade_no", orderSn);
        bizContent.put("refund_amount", refundAmount.toString());
        request.setBizContent(JSONUtil.toJsonStr(bizContent));

        try {
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            if (response.isSuccess() && "10000".equals(response.getCode())) {
                log.info("退款成功，orderSn: {}, refundAmount: {}", orderSn, refundAmount);
                return true;
            } else {
                log.error("退款失败，orderSn: {}, code: {}, msg: {}",
                        orderSn, response.getCode(), response.getMsg());
                return false;
            }
        } catch (AlipayApiException e) {
            log.error("退款异常，orderSn: {}", orderSn, e);
            throw new RuntimeException("支付宝退款失败：" + e.getErrMsg());
        }
    }

    /**
     * 查询支付状态
     * @return WAIT_BUYER_PAY(等待付款) / TRADE_SUCCESS(支付成功) / TRADE_CLOSED(交易关闭)
     */
    @Override
    public String queryPayStatus(String orderSn) {
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();

        Map<String, String> bizContent = new HashMap<>();
        bizContent.put("out_trade_no", orderSn);
        request.setBizContent(JSONUtil.toJsonStr(bizContent));

        try {
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                return response.getTradeStatus();
            } else {
                log.error("查询支付状态失败，orderSn: {}, code: {}", orderSn, response.getCode());
                return null;
            }
        } catch (AlipayApiException e) {
            log.error("查询支付状态异常，orderSn: {}", orderSn, e);
            return null;
        }
    }

    @Override
    public Integer getPayType() {
        return 1; // 1=支付宝
    }
}
