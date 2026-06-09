package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.UmsMemberLevelService;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.UmsMemberLevelDTO;
import com.wsh.hpu.pojo.entity.admin.UmsMemberLevel;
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
@RequestMapping("/admin/memberLevel")
@Tag(name = "会员等级管理")
public class UmsMemberLevelController {

    @Autowired
    private UmsMemberLevelService umsMemberLevelService;

    @GetMapping("/listAll")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    @Operation(summary ="获取所有会员等级")
    public Result<List<UmsMemberLevel>> listAll() {
        log.info("获取所有会员等级");
        List<UmsMemberLevel> result = umsMemberLevelService.listAll();
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    @Operation(summary ="获取会员等级详情")
    public Result<UmsMemberLevel> getById(@PathVariable Long id) {
        log.info("获取会员等级详情: {}", id);
        UmsMemberLevel result = umsMemberLevelService.getById(id);
        return Result.success(result);
    }

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    @Operation(summary ="创建会员等级")
    public Result create(@Valid @RequestBody UmsMemberLevelDTO dto) {
        log.info("创建会员等级: {}", dto);
        umsMemberLevelService.create(dto);
        return Result.success();
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    @Operation(summary ="修改会员等级")
    public Result update(@PathVariable Long id, @Valid @RequestBody UmsMemberLevelDTO dto) {
        log.info("修改会员等级: id={}, {}", id, dto);
        umsMemberLevelService.update(id, dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    @Operation(summary ="删除会员等级")
    public Result delete(@PathVariable Long id) {
        log.info("删除会员等级: {}", id);
        umsMemberLevelService.delete(id);
        return Result.success();
    }
}
