package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.OmsOrderService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.OmsOrderPageDTO;
import com.wsh.hpu.pojo.vo.OmsOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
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
    @Operation(summary = "分页查询订单")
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
    @Operation(summary = "获取订单详情")
    public Result<OmsOrderVO> getOrder(@PathVariable Long id) {
        log.info("获取订单{}详情", id);
        OmsOrderVO omsOrderVO = omsOrderService.getOrder(id);
        return Result.success(omsOrderVO);
    }


}
