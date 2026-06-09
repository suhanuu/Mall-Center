package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.PmsProductCategoryService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/productCategory")
@Slf4j
@Tag(name = "商品分类管理")
public class PmsProductCategoryController {
    @Autowired
    private PmsProductCategoryService pmsProductCategoryService;

    /**
     * 分页查询分类
     * @param parentId
     * @param pmsProductCategoryPageDTO
     * @return
     */
    @GetMapping("/list/{parentId}")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="分页查询分类")
    public Result<PageResult> list(@PathVariable Long parentId, PmsProductCategoryPageDTO pmsProductCategoryPageDTO) {
        log.info("分页查询分类{}", parentId);
        PageResult result = pmsProductCategoryService.list(parentId, pmsProductCategoryPageDTO);
        return Result.success(result);
    }

    /**
     * 查询所有一级分类以及子分类
     * @return
     */
    @GetMapping("/list/withChildren")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="获取分类及其子分类")
    public Result<List<PmsProductCategoryVO>> listWithChildren() {
        log.info("获取分类及其子分类");
        List<PmsProductCategoryVO> result = pmsProductCategoryService.listWithChildren();
        return Result.success(result);
    }

    /**
     * 获取分类详情
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="获取分类详情")
    public Result<PmsProductCategoryVO> get(@PathVariable Long id) {
        log.info("获取分类详情{}", id);
        PmsProductCategoryVO result = pmsProductCategoryService.get(id);
        return Result.success(result);
    }

    /**
     * 添加分类
     * @param pmsProductCategoryDTO
     * @return
     */
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="添加分类")
    public Result create(@RequestBody @Valid PmsProductCategoryDTO pmsProductCategoryDTO) {
        log.info("添加分类{}", pmsProductCategoryDTO);
        pmsProductCategoryService.create(pmsProductCategoryDTO);
        return Result.success();
    }

    /**
     * 修改分类
     * @param id
     * @param pmsProductCategoryDTO
     * @return
     */
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="修改分类")
    public Result update(@PathVariable Long id, @RequestBody @Valid PmsProductCategoryDTO pmsProductCategoryDTO) {
        log.info("修改分类{}", pmsProductCategoryDTO);
        pmsProductCategoryService.update(id, pmsProductCategoryDTO);
        return Result.success();
    }

    /**
     * 删除分类
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="删除分类")
    public Result delete(@PathVariable Long id) {
        log.info("删除分类{}", id);
        pmsProductCategoryService.delete(id);
        return Result.success();
    }

    /**
     * 批量修改显示状态
     * @param ids
     * @param showStatus
     * @return
     */

    @PutMapping("/update/showStatus")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="修改显示状态")
    public Result updateShowStatus(@RequestParam("ids") List<Long> ids,
                                   @RequestParam("showStatus") Integer showStatus) {
        log.info("修改显示状态");
        pmsProductCategoryService.updateShowStatus(ids, showStatus);
        return Result.success();
    }

    @PutMapping("/update/navStatus")
    @PreAuthorize("hasAuthority('pms:category:manage')")
    @Operation(summary ="批量修改导航栏显示状态")
    public Result updateNavStatus(@RequestParam("ids") List<Long> ids,
                                  @RequestParam("navStatus") Integer navStatus) {
        log.info("修改导航栏显示状态");
        pmsProductCategoryService.updateNavStatus(ids, navStatus);
        return Result.success();
    }

}
