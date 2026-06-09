package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.PmsSkuStockService;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.PmsSkuStockDTO;
import com.wsh.hpu.pojo.vo.admin.PmsSkuStockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/sku")
@Slf4j
@Tag(name = "库存管理")
public class PmsSkuStockController {

    @Autowired
    private PmsSkuStockService pmsSkuStockService;

    /**
     * 根据商品ID查询SKU列表
     * @param pid
     * @param keyword
     * @return
     */
    @GetMapping("/{pid}")
    @Operation(summary = "根据商品ID查询SKU列表")
    @PreAuthorize("hasAuthority('pms:product:list')")
    public Result<List<PmsSkuStockVO>> getSkuStock(@PathVariable Long pid, @RequestParam String keyword) {
        log.info("根据{}查询商品{}的SKU列表", keyword ,pid);
        List<PmsSkuStockVO> pmsSkuStockVOList = pmsSkuStockService.getSkuStock(pid, keyword);
        return Result.success(pmsSkuStockVOList);
    }

    /**
     * 批量更新Sku库存
     * @param pid
     * @param pmsSkuStockDTOList
     * @return
     */
    @PutMapping("/update/{pid}")
    @Operation(summary = "更新商品SKU库存")
    @PreAuthorize("hasAuthority('pms:product:update')")
    public Result updateSkuStock(@PathVariable Long pid, @RequestBody List<PmsSkuStockDTO> pmsSkuStockDTOList) {
        log.info("更新商品{}的SKU库存", pid);
        pmsSkuStockService.updateSkuStock(pid, pmsSkuStockDTOList);
        return Result.success();
    }

}
