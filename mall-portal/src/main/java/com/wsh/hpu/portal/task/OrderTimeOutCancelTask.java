package com.wsh.hpu.portal.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.common.payment.PaymentService;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OrderSetting;
import com.wsh.hpu.portal.mapper.OmsPortalOrderMapper;
import com.wsh.hpu.portal.mapper.PortalOrderSettingMapper;
import com.wsh.hpu.portal.service.OmsPortalOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 定时任务：自动取消超时未支付订单
 * 取消前会向支付宝/微信查询真实支付状态，防止误关已付款订单
 */
@Component
@Slf4j
public class OrderTimeOutCancelTask {

    @Autowired
    private OmsPortalOrderMapper omsPortalOrderMapper;
    @Autowired
    private PortalOrderSettingMapper portalOrderSettingMapper;

    @Autowired
    private Map<String, PaymentService> paymentServiceMap;

    @Autowired
    private OmsPortalOrderService omsPortalOrderService;

    /**
     * 每分钟扫描一次
     */
    @Scheduled(cron = "0 * * * * ?")
    public void cancelTimeoutOrder() {
        // 1. 读取超时分钟数，默认 30 分钟
        OrderSetting setting = portalOrderSettingMapper.selectById(1);
        int overtimeMinutes = setting != null && setting.getNormalOrderOvertime() != null
                ? setting.getNormalOrderOvertime() : 30;
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(overtimeMinutes);

        // 2. 查询待付款且超时的订单
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getStatus, OmsOrder.Wait_Pay)
               .lt(OmsOrder::getCreateTime, deadline);
        List<OmsOrder> timeoutOrders = omsPortalOrderMapper.selectList(wrapper);

        if (timeoutOrders.isEmpty()) {
            return;
        }

        log.info("扫描到 {} 个超时未支付订单，先查支付平台确认状态", timeoutOrders.size());

        // 3. 逐个查询支付平台真实状态后再决定是否关闭
        for (OmsOrder order : timeoutOrders) {
            // 3.1 根据 payType 找到支付服务
            PaymentService paymentService = getPaymentService(order.getPayType());

            // 3.2 调支付平台查询真实状态
            if (paymentService != null) {
                String tradeStatus = paymentService.queryPayStatus(order.getOrderSn());
                log.info("订单 {} 支付宝状态: {}", order.getOrderSn(), tradeStatus);

                // TRADE_SUCCESS → 用户已付款，异步通知延迟了 → 主动完成支付
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    log.warn("订单 {} 在支付宝已支付但状态未更新，补处理", order.getOrderSn());
                    try {
                        omsPortalOrderService.handlePaySuccess(order.getOrderSn());
                    } catch (Exception e) {
                        log.error("补处理支付回调失败，订单号: {}", order.getOrderSn(), e);
                    }
                    continue; // 跳过关闭
                }

                // WAIT_BUYER_PAY → 确实没付款 → 可以关
                // TRADE_CLOSED → 支付宝那边已关 → 我们也关
            }

            // 3.3 确认未付款，安全关闭
            order.setStatus(OmsOrder.Already_Close);
            order.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(order);
            log.info("订单超时自动取消: orderSn={}", order.getOrderSn());
        }
    }

    /**
     * 根据支付类型获取对应的支付服务
     */
    private PaymentService getPaymentService(Integer payType) {
        return paymentServiceMap.values().stream()
                .filter(s -> s.getPayType().equals(payType))
                .findFirst()
                .orElse(null);
    }
}
