package com.wsh.hpu.portal.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OrderSetting;
import com.wsh.hpu.portal.mapper.OmsPortalOrderMapper;
import com.wsh.hpu.portal.mapper.PortalOrderSettingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时任务：自动取消超时未支付订单
 */
@Component
@Slf4j
public class OrderTimeOutCancelTask {

    @Autowired
    private OmsPortalOrderMapper omsPortalOrderMapper;
    @Autowired
    private PortalOrderSettingMapper portalOrderSettingMapper;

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

        log.info("扫描到 {} 个超时未支付订单，自动取消", timeoutOrders.size());

        // 3. 批量改为已关闭
        for (OmsOrder order : timeoutOrders) {
            order.setStatus(OmsOrder.Already_Close);
            order.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(order);
            log.info("订单超时自动取消: orderSn={}", order.getOrderSn());
        }
    }
}
