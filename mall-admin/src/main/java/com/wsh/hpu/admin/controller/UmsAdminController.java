package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.UmsAdminService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.admin.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.admin.AdminPageDTO;
import com.wsh.hpu.pojo.dto.admin.UmsAdminDTO;
import com.wsh.hpu.pojo.vo.admin.AdminLoginVO;
import com.wsh.hpu.pojo.vo.admin.UmsAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@Slf4j
@Tag(name = "用户管理")
public class UmsAdminController {

    @Autowired
    private UmsAdminService umsAdminService;

    /**
     * 用户注册
     * @param umsAdminDTO
     * @return
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<UmsAdminVO> userRegister(@Valid @RequestBody UmsAdminDTO umsAdminDTO){
        log.info("用户注册{}", umsAdminDTO);
        UmsAdminVO umsAdminVO = umsAdminService.register(umsAdminDTO);
        return Result.success(umsAdminVO);
    }

    /**
     * 用户登录
     * @param adminLoginDTO
     * @return
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<AdminLoginVO> userLogin(@Valid @RequestBody AdminLoginDTO adminLoginDTO) {
        log.info("用户登录{}", adminLoginDTO);
        AdminLoginVO adminLoginVO = umsAdminService.login(adminLoginDTO);
        return Result.success(adminLoginVO);
    }

    @GetMapping("/info")
    @Operation(summary = "用户信息")
    public Result<UmsAdminVO> userInfo()
    {
        log.info("用户信息");
        return Result.success(umsAdminService.userInfo());
    }

    /**
     *  用户登出
     * @return
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public Result logout() {
        log.info("用户登出");
        umsAdminService.logout();
        return Result.success();
    }

    /**
     * 用户列表
     * @param adminPageDTO
     * @return
     */
    @GetMapping("/list")
    @Operation(summary = "用户列表")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    public Result<PageResult> userList(AdminPageDTO adminPageDTO)
    {
        log.info("用户分页{}", adminPageDTO);
        PageResult pageResult = umsAdminService.userList(adminPageDTO);
        return Result.success(pageResult);
    }
    @GetMapping("/{id}")
    @Operation(summary = "获取单个用户")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    public Result<UmsAdminVO> getUser(@PathVariable("id") Long id)
    {
        log.info("获取用户{}", id);
        return Result.success(umsAdminService.getUserById(id));
    }

    /**
     * 更新用户
     * @param id
     * @param umsAdminDTO
     * @return
     */
    @PostMapping("/update/{id}")
    @Operation(summary = "更新用户")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    public Result updateUser(@PathVariable Long id, @Valid @RequestBody UmsAdminDTO umsAdminDTO) {
        log.info("用户id:{},更新用户{}", id,umsAdminDTO);
        umsAdminService.updateUser(id, umsAdminDTO);
        return Result.success();
    }

    /**
     * 删除用户
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除用户")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    public Result deleteUser(@PathVariable Long id) {
        log.info("用户id:{},删除用户", id);
        umsAdminService.deleteUser(id);
        return Result.success();
    }

    @PostMapping("/updateStatus/{id}")
    @Operation(summary = "更新用户状态")
    @PreAuthorize("hasAuthority('ums:admin:manage')")
    public Result updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("用户id:{},更新用户状态{}", id, status);
        umsAdminService.updateStatus(id, status);
        return Result.success();
    }


}
