package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.OmsOrderService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.OmsOrderDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderPageDTO;
import com.wsh.hpu.pojo.dto.admin.OmsOrderUpdateAdressDTO;
import com.wsh.hpu.pojo.vo.admin.OmsOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/order")
@Slf4j
@Tag(name = "订单管理")
public class OmsOrderController {
    @Autowired
    private OmsOrderService omsOrderService;

    /**
     * 分页查询订单
     * @param omsOrderPageDTO
     * @return
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="分页查询订单")
    public Result<PageResult> list(OmsOrderPageDTO omsOrderPageDTO) {
        log.info("分页查询订单{}", omsOrderPageDTO);
        PageResult pageResult = omsOrderService.list(omsOrderPageDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取订单详情
     * @param id
     * @return omsOrderVO
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="获取订单详情")
    public Result<OmsOrderVO> getOrder(@PathVariable Long id) {
        log.info("获取订单{}详情", id);
        OmsOrderVO omsOrderVO = omsOrderService.getOrder(id);
        return Result.success(omsOrderVO);
    }


    /**
     * 批量发货
     * @param omsOrderDTO
     * @return
     */
    @PostMapping("/update/delivery")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="批量发货")
    public Result updateDelivery(@RequestBody OmsOrderDTO omsOrderDTO) {
        log.info("修改订单发货信息{}", omsOrderDTO);
        omsOrderService.updateDelivery(omsOrderDTO);
        return Result.success();
    }

    /**
     * 批量关闭订单
     * @param ids
     * @return
     */

    @PostMapping("/update/close")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="批量关闭订单")
    public Result updateClose(@RequestParam List<Long> ids){
        log.info("批量关闭订单{}", ids);
        omsOrderService.updateClose(ids);
        return Result.success();
    }

    /**
     * 批量删除订单
     * @param ids
     * @return
     */
    @DeleteMapping("/delete")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="批量删除订单")
    public Result delete(@RequestParam List<Long> ids){
        log.info("批量删除订单{}", ids);
        omsOrderService.delete(ids);
        return Result.success();
    }

    /**
     * 修改订单收货人信息
     * @param omsOrderUpdateAdressDTO
     * @return
     */
    @PutMapping("/update/receiverInfo")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="修改订单收货人信息")
    public Result updateReceiverInfo(@RequestBody OmsOrderUpdateAdressDTO omsOrderUpdateAdressDTO){
        log.info("修改订单收货人信息{}", omsOrderUpdateAdressDTO);
        omsOrderService.updateReceiverInfo(omsOrderUpdateAdressDTO);
        return Result.success();
    }

    /**
     * 修改订单备注
     * @param orderId
     * @param note
     * @return
     */
    @PutMapping("/update/note")
    @PreAuthorize("hasAuthority('oms:order:view')")
    @Operation(summary ="修改备注")
    public Result updateNote(@RequestParam Long orderId, @RequestParam String note){
        log.info("修改订单备注{}", orderId);
        omsOrderService.updateNote(orderId, note);
        return Result.success();
    }







}
