package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.payment.PaymentService;
import com.wsh.hpu.portal.service.OmsPortalOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付异步通知回调
 * 注意：这个接口是支付宝/微信直接调用的，不走登录拦截器，需要在拦截器白名单中放行
 */
@RestController
@RequestMapping("/payNotify")
@Slf4j
@Tag(name = "支付异步通知回调")
public class PayNotifyController {

    @Autowired
    @Qualifier("alipayService")
    private PaymentService alipayService;

    @Autowired
    private OmsPortalOrderService omsPortalOrderService;

    /**
     * 支付宝异步通知
     * 支付宝 POST 过来参数，验签通过后处理订单
     * 必须返回 "success"，否则支付宝会持续重试
     */
    @PostMapping("/alipay")
    @Operation(summary = "支付宝异步通知")
    public String alipayNotify(HttpServletRequest request) {
        log.info("收到支付宝异步通知");

        // 1. 获取参数
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> params.put(key, values[0]));

        // 2. 验签
        if (!alipayService.verifyNotify(params)) {
            log.error("支付宝通知验签失败");
            return "failure";
        }
        // 3. 处理订单
        String orderSn = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        log.info("支付成功，订单号: {}, 支付宝交易号: {}", orderSn, tradeNo);

        try {
            omsPortalOrderService.handlePaySuccess(orderSn);
        } catch (Exception e) {
            log.error("处理支付回调异常，订单号: {}", orderSn, e);
            return "failure";
        }
        // 4. 必须返回 success，支付宝收到后停止通知
        return "success";
    }
}
