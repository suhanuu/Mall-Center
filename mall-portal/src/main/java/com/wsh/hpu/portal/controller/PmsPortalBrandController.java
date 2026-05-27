package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.PmsRecommendBrandPageDTO;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;
import com.wsh.hpu.portal.service.PmsPortalBrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/brand")
@Slf4j
@Tag(name = "前台品牌")
public class PmsPortalBrandController {

    @Autowired
    private PmsPortalBrandService pmsPortalBrandService;

    /**
     * 推荐品牌列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    @GetMapping("recommendList")
    @Operation(summary = "推荐品牌列表")
    public Result<PageResult> recommendList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO) {
        log.info("前台品牌推荐列表");
        PageResult result = pmsPortalBrandService.recommendList(pmsRecommendBrandPageDTO);
        return Result.success(result);
    }

    /**
     * 获取品牌详情
     */
    @GetMapping("detail/{brandId}")
    @Operation(summary = "获取品牌详情")
    public Result<PmsBrand> detail(@PathVariable Long brandId) {
        log.info("获取品牌详情{}", brandId);
        PmsBrand pmsBrand = pmsPortalBrandService.detail(brandId);
        return Result.success(pmsBrand);
    }

    /**
     * 品牌商品列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    @GetMapping("/productList")
    @Operation(summary = "品牌商品列表")
    public Result<PageResult> productList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO) {
        log.info("前台品牌商品列表");
        PageResult result = pmsPortalBrandService.productList(pmsRecommendBrandPageDTO);
        return Result.success(result);
    }
}
