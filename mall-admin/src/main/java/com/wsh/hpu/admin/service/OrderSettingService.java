package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.dto.admin.OrderSettingDTO;
import com.wsh.hpu.pojo.vo.admin.OrderSettingVO;

public interface OrderSettingService {
    /**
     * 获取订单设置
     * @param id
     * @return
     */
    OrderSettingVO getOrderSetting(Long id);

    /**
     * 修改订单设置
     * @param id
     * @param orderSettingDTO
     */
    void updateOrderSetting(Long id, OrderSettingDTO orderSettingDTO);
}
