package com.wsh.hpu.portal.controller;


import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import com.wsh.hpu.pojo.vo.user.PmsProductVO;
import com.wsh.hpu.portal.service.PmsPortalProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("product")
@Slf4j
@Tag(name = "前台商品浏览")
public class PmsPortalProductController {

    @Autowired
    private PmsPortalProductService pmsPortalProductService;

    /**
     * 商品搜索
     * @param pmsProductPageDTO
     * @return
     */
    @GetMapping("/search")
    @Operation(summary = "商品搜索")
    public Result<PageResult> search(PmsProductPageDTO pmsProductPageDTO) {
        log.info("前台商品搜索{}", pmsProductPageDTO);
        PageResult pageResult = pmsPortalProductService.search(pmsProductPageDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取商品详情
     * @param id
     * @return
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "获取商品详情")
    public Result<PmsProductVO> detail(@PathVariable Long id) {
        log.info("获取商品详情{}", id);
        PmsProductVO pmsProductVO = pmsPortalProductService.detail(id);
        return Result.success(pmsProductVO);
    }

    /**
     * 获取商品分类树
     * @return
     */
    @GetMapping("/categoryTreeList")
    @Operation(summary = "获取商品分类树")
    public Result<List<PmsProductCategoryVO>> listWithChildren() {
        log.info("获取分类及其子分类");
        List<PmsProductCategoryVO> result = pmsPortalProductService.listWithChildren();
        return Result.success(result);
    }

}
