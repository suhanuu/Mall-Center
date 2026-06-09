package com.wsh.hpu.admin.service.Impl;


import com.wsh.hpu.admin.mapper.UmsAdminMapper;
import com.wsh.hpu.admin.mapper.UmsPermissionMapper;
import com.wsh.hpu.admin.mapper.UmsRoleMapper;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.entity.admin.UmsAdmin;
import com.wsh.hpu.pojo.entity.admin.UmsPermission;
import com.wsh.hpu.pojo.entity.admin.UmsRole;
import com.wsh.hpu.security.user.AdminUserDetailsLoader;
import com.wsh.hpu.security.user.JwtUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 从数据库加载用户、角色、权限，构建 Spring Security 的 UserDetails。
 */
@Service
public class AdminUserDetailsService implements AdminUserDetailsLoader {

    @Autowired
    private UmsAdminMapper umsAdminMapper;
    @Autowired
    private UmsRoleMapper umsRoleMapper;
    @Autowired
    private UmsPermissionMapper umsPermissionMapper;

    /**
     * 根据用户ID查询用户完整权限信息
     * @param userId
     * @return
     */
    @Transactional(readOnly = true)
    public JwtUserDetails loadUserByUserId(Long userId){
        //1、查用户
        UmsAdmin admin = umsAdminMapper.searchById(userId);
        if(admin == null){
            throw new BaseException(MessageConstant.USER_NOT_FOUND);
        }
        if(admin.getStatus() == 0){
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);//账号已被禁用
        }
        //2、查角色
        List<UmsRole> roles = umsRoleMapper.selectRolesByAdminId(userId);

        //3、根据角色ID查权限
        List<String> permissionCodes;
        if(roles == null ||roles.isEmpty()){
            permissionCodes = Collections.emptyList();
        }else{
            List<Long> roleIds = roles.stream().map(UmsRole::getId).toList();

            List<UmsPermission> permissions = umsPermissionMapper.selectPermissionsByRoleIds(roleIds);

            permissionCodes = permissions.stream().map(UmsPermission::getCode).distinct().toList();
        }
        //4、权限码-> GrantedAuthority列表
        List<GrantedAuthority> authorities = permissionCodes.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());

        //5、构建 JwtUserDetails(带权限）
        return new JwtUserDetails(userId, admin.getUsername(), authorities);
    }


}
