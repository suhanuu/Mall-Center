package com.wsh.hpu.security.user;

import lombok.Getter;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Collections;

// 用户身份封装
@Getter
public class JwtUserDetails implements UserDetails {


    private final Long userId;
    private final String username;
    // 权限列表
    private final Collection<? extends GrantedAuthority> authorities;
    public JwtUserDetails(Long userId, String username,
                          Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.username = username;
        this.authorities = authorities != null ? authorities : Collections.emptyList();
    }
    public JwtUserDetails(Long userId, String username){
        this(userId, username, Collections.emptyList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // 账号是否未过期，过期无法验证
    public boolean isAccountNonExpired() {
        return true;
    }

    // 账号是否未锁定，锁定无法验证
    public boolean isAccountNonLocked() {
        return true;
    }

    // 凭证是否未过期，过期无法验证
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // 账号是否启用
    public boolean isEnabled() {
        return true;
    }
}
