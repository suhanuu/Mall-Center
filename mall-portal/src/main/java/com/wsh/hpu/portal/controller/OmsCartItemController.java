package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.portal.service.OmsCartItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
    public Result addCart(@Valid @RequestBody OmsCartItemDTO omsCartItemDTO) {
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

    /**
     * 更新购物车数量
     * @param id 购物车项id
     * @param quantity 新数量
     * @return
     */

    @PutMapping("/update/quantity")
    @Operation(summary = "更新购物车数量")
    public Result updateQuantity(@RequestParam Long id, @RequestParam Integer quantity) {
        log.info("更新购物车数量");
        omsCartItemService.updateQuantity(id, quantity);
        return Result.success();
    }

    /**
     * 批量删除购物车
     * @param ids
     * @return
     */
    @DeleteMapping("/delete")
    @Operation(summary = "批量删除购物车")
    private Result delete(@RequestParam List<Long> ids) {
        log.info("批量删除购物车");
        omsCartItemService.delete(ids);
        return Result.success();
    }

    /**
     * 清空购物车
     * @return
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result clear() {
        log.info("清空购物车");
        omsCartItemService.deleteAll();
        return Result.success();
    }

}
