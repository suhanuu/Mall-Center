package com.wsh.hpu.admin.service.Impl;

import com.wsh.hpu.admin.mapper.OrderSettingMapper;
import com.wsh.hpu.admin.service.OrderSettingService;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.OrderSettingDTO;
import com.wsh.hpu.pojo.entity.admin.OrderSetting;
import com.wsh.hpu.pojo.vo.admin.OrderSettingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderSettingServiceImpl implements OrderSettingService {


    @Autowired
    private OrderSettingMapper orderSettingMapper;

    /**
     * 获取订单设置
     * @param id
     * @return
     */
    @Override
    public OrderSettingVO getOrderSetting(Long id) {
        OrderSetting orderSetting = orderSettingMapper.selectById( id);
        if (orderSetting == null) {
            throw new BaseException(MessageConstant.ORDER_SETTING_NOT_FOUND);
        }
        return new OrderSettingVO().builder()
                .id(orderSetting.getId())
                .normalOrderOvertime(orderSetting.getNormalOrderOvertime())
                .confirmOvertime(orderSetting.getConfirmOvertime())
                .build();
    }

    /**
     * 修改订单设置
     * @param id
     * @param orderSettingDTO
     */
    @Override
    public void updateOrderSetting(Long id, OrderSettingDTO orderSettingDTO) {
        OrderSetting orderSetting = new OrderSetting();
        orderSetting.setId(id);
        orderSetting.setNormalOrderOvertime(orderSettingDTO.getNormalOrderOvertime());
        orderSetting.setConfirmOvertime(orderSettingDTO.getConfirmOvertime());
        orderSettingMapper.updateById(orderSetting);
    }
}
