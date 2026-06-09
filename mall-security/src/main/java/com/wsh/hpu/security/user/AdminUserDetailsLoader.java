package com.wsh.hpu.security.user;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * 加载用户权限的接口（定义在 security 模块，实现在 admin 模块）
 */
public interface AdminUserDetailsLoader {

    UserDetails loadUserByUserId(Long userId);

}
