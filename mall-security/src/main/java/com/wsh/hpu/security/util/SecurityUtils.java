package com.wsh.hpu.security.util;


import com.wsh.hpu.security.token.JwtTokenProvider;
import com.wsh.hpu.security.user.JwtUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

//获取当前登录用户信息
public class SecurityUtils {


    private SecurityUtils() {
    }

    //获取当前登录用户id
    public static Long getCurrentUserId() {
        JwtUserDetails userDetails = getCurrentUserDetails();
        return userDetails != null ? userDetails.getUserId() : null;
    }

    //获取当前登录用户名
    public static String getCurrentUsername() {
        JwtUserDetails userDetails = getCurrentUserDetails();
        return userDetails != null ? userDetails.getUsername() : null;
    }
    //判断当前请求是否已认证
    public static boolean isAuthenticated() {
        Authentication authentication = getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof JwtUserDetails;
    }
    //获取当前登录用户信息
    public static JwtUserDetails getCurrentUserDetails() {
        Authentication authentication = getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof JwtUserDetails
                ? (JwtUserDetails) authentication.getPrincipal()
                : null;
    }
    //从SecurityContext获取Authentication
    public static Authentication getAuthentication() {
        SecurityContext context = SecurityContextHolder.getContext();
        return context != null ? context.getAuthentication() : null;
    }

}
