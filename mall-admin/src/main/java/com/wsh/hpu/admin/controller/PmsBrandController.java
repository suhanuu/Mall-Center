package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.PmsBrandService;
import com.wsh.hpu.common.Api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.wsh.hpu.pojo.entity.PmsProduct;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/brand")
@Tag(name = "商品管理")
public class PmsBrandController {

    @Autowired
    private PmsBrandService pmsBrandService;

    /**
     * 获取所有品牌
     */
    @GetMapping("/listAll")
    @Operation(summary = "获取所有品牌")
    public Result<List<PmsProduct>> listAll() {
        log.info("获取所有品牌");
        List<PmsProduct> result = pmsBrandService.listAll();
        return Result.success(result);
    }


}
