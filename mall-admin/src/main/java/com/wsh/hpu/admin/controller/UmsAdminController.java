package com.wsh.hpu.admin.controller;

import com.wsh.hpu.admin.service.UmsAdminService;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.UmsAdminDTO;
import com.wsh.hpu.pojo.vo.AdminLoginVO;
import com.wsh.hpu.pojo.vo.UmsAdminVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
    public Result<UmsAdminVO> userRegister(@RequestBody UmsAdminDTO umsAdminDTO){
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
    public Result<AdminLoginVO> userLogin(@RequestBody AdminLoginDTO adminLoginDTO) {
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
}
