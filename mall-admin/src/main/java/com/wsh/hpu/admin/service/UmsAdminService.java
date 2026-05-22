package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.AdminPageDTO;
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

    /**
     * 用户列表
     * @param adminPageDTO
     * @return
     */
    PageResult userList(AdminPageDTO adminPageDTO);

    /**
     * 根据id查询用户信息
     * @param id
     * @return
     */
    UmsAdminVO getUserById(Long id);

    /**
     * 修改用户信息
     * @param id
     * @param umsAdminDTO
     */
    void updateUser(Long id, UmsAdminDTO umsAdminDTO);

    /**
     * 删除用户
     * @param id
     */
    void deleteUser(Long id);

    /**
     * 修改用户状态
     * @param id
     * @param status
     */
    void updateStatus(Long id, Integer status);
}
