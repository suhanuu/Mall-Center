package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.UmsMemberReceiveAddressDTO;
import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;
import com.wsh.hpu.portal.service.UmsMemberReceiveAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/member/address")
@Slf4j
@Tag(name = "收货地址管理")
public class UmsMemberReceiveAddressController {

    @Autowired
    private UmsMemberReceiveAddressService addressService;

    /**
     * 添加收货地址
     * @param addressDTO
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "添加收货地址")
    public Result add(@Valid @RequestBody UmsMemberReceiveAddressDTO addressDTO) {
        log.info("添加收货地址{}", addressDTO);
        addressService.add(addressDTO);
        return Result.success();
    }

    /**
     * 获取当前会员的所有收货地址列表
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "收货地址列表")
    public Result<List<UmsMemberReceiveAddress>> list() {
        log.info("获取收货地址列表");
        List<UmsMemberReceiveAddress> addressList = addressService.list();
        return Result.success(addressList);
    }

    /**
     * 获取地址详情
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取地址详情")
    public Result<UmsMemberReceiveAddress> getAddress(@PathVariable Long id) {
        log.info("获取地址详情，ID: {}", id);
        UmsMemberReceiveAddress address = addressService.getAddress(id);
        return Result.success(address);
    }

    /**
     * 修改地址
     * @param id
     * @param addressDTO
     * @return
     */
    @PutMapping("/update/{id}")
    @Operation(summary = "修改收货地址")
    public Result update(@PathVariable Long id, @Valid @RequestBody UmsMemberReceiveAddressDTO addressDTO) {
        log.info("修改收货地址，ID: {}, 内容: {}", id, addressDTO);
        addressService.update(id, addressDTO);
        return Result.success();
    }

    /**
     * 删除地址
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除收货地址")
    public Result delete(@PathVariable Long id) {
        log.info("删除收货地址，ID: {}", id);
        addressService.delete(id);
        return Result.success();
    }

    /**
     * 设置为默认地址
     * @param id
     * @return
     */
    @PutMapping("/setDefault/{id}")
    @Operation(summary = "设置为默认地址")
    public Result setDefault(@PathVariable Long id) {
        log.info("设置默认地址，ID: {}", id);
        addressService.setDefault(id);
        return Result.success();
    }
}
