package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.GenerateOrderDTO;
import com.wsh.hpu.pojo.dto.user.OrderPageDTO;
import com.wsh.hpu.pojo.vo.user.GenerOrderVO;
import com.wsh.hpu.pojo.vo.user.GetUserOrderDetainVO;
import com.wsh.hpu.pojo.vo.user.UserOrderDetailVO;
import com.wsh.hpu.portal.service.OmsPortalOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("order")
@Slf4j
@Tag(name = "前台订单管理")
public class OmsPortalOrderController {

    @Autowired
    private OmsPortalOrderService omsPortalOrderService;


    @GetMapping("/idempotentToken")
    @Operation(summary = "获取幂等健")
    public Result<String> generateIdempotentToken() {
        log.info("获取幂等健");
        String idempotentToken = omsPortalOrderService.generateIdempotentToken();
        return Result.success(idempotentToken);
    }

    /**
     * 生成确认订单
     * @return
     */
    @PostMapping("generateConfirmOrder")
    @Operation(summary = "生成确认订单")
    public Result<UserOrderDetailVO> generateConfirmOrder(@RequestBody List<Long> cartIds ) {
        log.info("生成确认订单");
        UserOrderDetailVO userOrderDetailVO = omsPortalOrderService.generateConfirmOrder(cartIds);
        return Result.success(userOrderDetailVO);
    }

    /**
     * 生成订单
     * @param generateOrderDTO
     * @return
     */
    @PostMapping("generateOrder")
    @Operation(summary = "生成订单")
    public Result<GenerOrderVO> generateOrder(@Valid @RequestBody GenerateOrderDTO generateOrderDTO) {
        log.info("生成订单");
        GenerOrderVO generOrderVO = omsPortalOrderService.generateOrder(generateOrderDTO);
        return Result.success(generOrderVO);
    }

    /**
     * 创建支付 → 返回支付宝HTML表单 / 微信JSAPI参数
     */
    @PostMapping("/pay/{orderId}")
    @Operation(summary = "发起支付")
    public Result<String> pay(@PathVariable Long orderId) {
        log.info("发起支付，订单ID: {}", orderId);
        String payForm = omsPortalOrderService.createPay(orderId);
        return Result.success(payForm);
    }

    /**
     * 支付成功回调（保留兼容，建议用异步通知）
     */
    @PostMapping("/paySucess")
    @Operation(summary = "支付成功回调(旧的，以实现支付功能，可删除)")
    public Result paySucess(@RequestParam Long id, @RequestParam Integer payType) {
        log.info("支付成功回调");
        omsPortalOrderService.paySucess(id, payType);
        return Result.success();
    }
    /**
     * 获取订单列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取订单列表")
    public Result<PageResult> list(OrderPageDTO orderPageDTO){
        log.info("获取订单详情");
        PageResult pageResult = omsPortalOrderService.list(orderPageDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{orderId}")
    @Operation(summary = "获取订单详情")
    public Result<GetUserOrderDetainVO> detail(@PathVariable Long orderId){
        log.info("获取订单详情");
        GetUserOrderDetainVO getUserOrderDetainVO = omsPortalOrderService.detail(orderId);
        return Result.success(getUserOrderDetainVO);
    }

    /**
     * 取消订单
     * @param orderId
     * @return
     */
    @PutMapping("/cancelUserOrder/{orderId}")
    @Operation(summary = "取消订单")
    public Result cancelUserOrder(@PathVariable Long orderId){
        log.info("取消订单");
        omsPortalOrderService.cancelUserOrder(orderId);
        return Result.success();
    }

    /**
     * 确认收货
     * @param orderId
     * @return
     */
    @PutMapping("/confirmReceiveOrder/{orderId}")
    @Operation(summary = "确认收货")
    public Result confirmReceiveOrder(@PathVariable Long orderId){
        log.info("确认收货");
        omsPortalOrderService.confirmReceiveOrder(orderId);
        return Result.success();
    }

    /**
     * 删除订单
     * @param orderId
     * @return
     */
    @DeleteMapping("/deleteOrder/{orderId}")
    @Operation(summary = "删除订单")
    public Result deleteOrder(@PathVariable Long orderId){
        log.info("删除订单");
        omsPortalOrderService.deleteOrder(orderId);
        return Result.success();
    }




}
