package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.UmsAdminDTO;
import com.wsh.hpu.pojo.vo.AdminLoginVO;
import com.wsh.hpu.pojo.vo.UmsAdminVO;

public interface UmsAdminService {
    /**
     * 用户注册
     * @param umsAdminDTO
     * @return
     */
    UmsAdminVO register(UmsAdminDTO umsAdminDTO);

    /**
     * 用户登录
     * @param adminLoginDTO
     * @return
     */
    AdminLoginVO login(AdminLoginDTO adminLoginDTO);

    /**
     * 获取用户信息
     * @return
     */
    UmsAdminVO userInfo();

    /**
     * 登出
     */
    void logout();
}
