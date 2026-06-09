package com.wsh.hpu.admin.controller;


import com.wsh.hpu.admin.service.PmsProductService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.PmsProductDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/product")
@Slf4j
@Tag(name = "商品管理")
public class PmsProductController {

    @Autowired
    private PmsProductService pmsProductService;

    /**
     * 新增商品
     * @param pmsProductDTO
     * @return
     */
    @PostMapping("/create")
    @Operation(summary = "创建商品")
    @PreAuthorize("hasAuthority('pms:product:create')")
    public Result create(@Valid @RequestBody PmsProductDTO pmsProductDTO) {
        log.info("创建商品{}", pmsProductDTO);
        pmsProductService.createProduct(pmsProductDTO);
        return Result.success();
    }

    /**
     * 分页查询商品
     * @param pmsProductPageDTO
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询商品列表")
    @PreAuthorize("hasAuthority('pms:product:list')")
    public Result<PageResult> list(PmsProductPageDTO pmsProductPageDTO){
        log.info("分页查询商品列表{}", pmsProductPageDTO);
        PageResult pageResult = pmsProductService.list(pmsProductPageDTO);
        return Result.success(pageResult);
    }
    /**
     * 查询编辑商品信息
     * @param id
     * @return
     */
    @GetMapping("/updateInfo/{id}")
    @Operation(summary = "查询商品信息")
    @PreAuthorize("hasAuthority('pms:product:list')")
    public Result<PmsProductVO> updateInfo(@PathVariable Long id) {
        log.info("查询商品信息{}", id);
        PmsProductVO pmsProductVO = pmsProductService.getInfo(id);
        return Result.success(pmsProductVO);
    }

    /**
     * 更新商品信息
     * @param id
     * @param pmsProductDTO
     * @return
     */
    @PutMapping("/update/{id}")
    @Operation(summary = "更新商品信息")
    @PreAuthorize("hasAuthority('pms:product:update')")
    public Result update(@PathVariable Long id, @Valid @RequestBody PmsProductDTO pmsProductDTO) {
        log.info("更新商品信息{}", pmsProductDTO);
        pmsProductService.updateProduct(id, pmsProductDTO);
        return Result.success();
    }

    /**
     * 批量修改商品上架状态
     * @param ids
     * @param publishStatus
     * @return
     */
    @PutMapping("/update/publishStatus")
    @Operation(summary = "批量上下架")
    @PreAuthorize("hasAuthority('pms:product:publish')")
    public Result updatePublishStatus(@RequestParam List<Long> ids, @RequestParam Integer publishStatus) {
        log.info("批量上下架商品{},{}", ids, publishStatus);
        pmsProductService.updatePublishStatus(ids, publishStatus);
        return Result.success();
    }

    /**
     * 批量修改商品删除状态
     * @param ids
     * @param deleteStatus
     * @return
     */
    @PutMapping("/update/deleteStatus")
    @Operation(summary = "批量修改删除状态")
    @PreAuthorize("hasAuthority('pms:product:delete')")
    public Result updateDeleteStatus(@RequestParam List<Long> ids, @RequestParam Integer deleteStatus) {
        log.info("批量修改删除状态{},{}", ids, deleteStatus);
        pmsProductService.updateDeleteStatus(ids, deleteStatus);
        return Result.success();
    }

    @PutMapping("/rebuildEs")
    @Operation(summary = "全量重建ES索引")
    @PreAuthorize("hasAuthority('pms:product:update')")
    public Result<Integer> rebuildEs() {
        log.info("重建ES索引");
        int count = pmsProductService.rebuildEs();
        return Result.success(count);
    }



}
