package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.OrderSettingService;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.OrderSettingDTO;
import com.wsh.hpu.pojo.vo.admin.OrderSettingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/orderSetting")
@Tag(name = "订单设置管理")
@Slf4j
public class OrderSettingController {

    @Autowired
    private OrderSettingService orderSettingService;

    /**
     * 获取订单设置
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="获取订单设置")
    public Result getOrderSetting(@PathVariable Long id) {
        log.info("获取订单设置{}", id);
        OrderSettingVO orderSettingVO = orderSettingService.getOrderSetting(id);
        return Result.success(orderSettingVO);
    }

    /**
     * 修改订单设置
     * @param id
     * @param orderSettingDTO
     * @return
     */
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="修改订单设置")
    public Result updateOrderSetting(@PathVariable Long id, @RequestBody OrderSettingDTO orderSettingDTO) {
        log.info("修改订单设置{}", id);
        orderSettingService.updateOrderSetting(id, orderSettingDTO);
        return Result.success();
    }
}
