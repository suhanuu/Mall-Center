package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.PmsBrandService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.PmsBrandDTO;
import com.wsh.hpu.pojo.dto.admin.PmsBrandPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsBrandVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/admin/brand")
@Tag(name = "商品品牌管理")
public class PmsBrandController {

    @Autowired
    private PmsBrandService pmsBrandService;

    /**
     * 获取所有品牌
     */
    @GetMapping("/listAll")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="获取所有品牌")
    public Result<List<PmsBrandVO>> listAll() {
        log.info("获取所有品牌");
        List<PmsBrandVO> result = pmsBrandService.listAll();
        return Result.success(result);
    }

    /**
     * 获取品牌分页列表
     * @param pmsBrandPageDTO
     * @return
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="获取品牌分页列表")
    public Result<PageResult> brandPage(PmsBrandPageDTO pmsBrandPageDTO){
        log.info("获取品牌分页列表{}", pmsBrandPageDTO);
        PageResult result = pmsBrandService.brandPage(pmsBrandPageDTO);
        return Result.success(result);
    }
    /**
     * 获取品牌详情
     * @param id
     * @return
     */

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="获取品牌详情")
    public Result<PmsBrandVO> getBrand(@PathVariable Long id) {
        log.info("获取品牌详情{}", id);
        PmsBrandVO result = pmsBrandService.getBrandById(id);
        return Result.success(result);
    }

    /**
     * 添加品牌
     * @param pmsBrandDTO
     * @return
     */
    @PostMapping("create")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="添加品牌")
    public Result createBrand(@Valid @RequestBody PmsBrandDTO pmsBrandDTO) {
        log.info("添加品牌{}", pmsBrandDTO);
        pmsBrandService.createBrand(pmsBrandDTO);
        return Result.success();
    }

    /**
     * 更新品牌
     * @param id
     * @param pmsBrandDTO
     * @return
     */
    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="修改品牌")
    public Result updateBrand(@PathVariable Long id, @Valid @RequestBody PmsBrandDTO pmsBrandDTO) {
        log.info("更新品牌{}", pmsBrandDTO);
        pmsBrandService.updateBrand(id, pmsBrandDTO);
        return Result.success();
    }
    /**
     * 删除品牌
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="删除品牌")
    public Result deleteBrand(@PathVariable Long id) {
        log.info("删除品牌{}", id);
        pmsBrandService.deleteBrand(id);
        return Result.success();
    }

    @PostMapping("/update/showStatus")
    @PreAuthorize("hasAuthority('pms:brand:manage')")
    @Operation(summary ="批量修改品牌显示状态")
    public Result updateShowStatus(@RequestParam("ids") List<Long> ids,
                                   @RequestParam("showStatus") Integer showStatus) {
        log.info("批量修改品牌显示状态{}", ids);
        pmsBrandService.updateShowStatus(ids, showStatus);
        return Result.success();
    }






}
