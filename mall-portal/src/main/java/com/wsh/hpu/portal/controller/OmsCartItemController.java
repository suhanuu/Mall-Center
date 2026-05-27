package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.portal.service.OmsCartItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@Tag(name = "购物车")
@Slf4j
public class OmsCartItemController {

    @Autowired
    private OmsCartItemService omsCartItemService;

    /**
     * 添加购物车
     * @param omsCartItemDTO
     * @return
     */
    @PostMapping("add")
    @Operation(summary = "添加购物车")
    public Result addCart(@RequestBody OmsCartItemDTO omsCartItemDTO) {
        log.info("添加购物车");
        omsCartItemService.addCart(omsCartItemDTO);
        return Result.success();
    }

    /**
     * 获取购物车列表
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "购物车列表")
    public Result<List<OmsCartItem>> cartList() {
        log.info("购物车列表");
        List<OmsCartItem> omsCartItemList = omsCartItemService.list();
        return Result.success(omsCartItemList);
    }

}
