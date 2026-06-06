package com.wsh.hpu.security.filter;

import com.wsh.hpu.security.token.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器。
 */
@Slf4j
public class JwtTokenInterceptor extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public JwtTokenInterceptor(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //1、从请求头中获取token
        String token = jwtTokenProvider.getTokenFromRequest(request);
        //2、验证token
        if (token != null && jwtTokenProvider.validateToken(token)) {
            Authentication authentication = jwtTokenProvider.getAuthentication(token);
            //3、将认证信息保存到SecurityContextHolder中
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        // 5. 必须调用 doFilter，让请求继续走后续的 Filter Chain
        //    （即使 token 无效也继续 — 由后续的 FilterSecurityInterceptor
        //     根据路径规则决定放行还是拒绝）
        filterChain.doFilter(request, response);

        // 6. 请求结束后清理 SecurityContext，防止内存泄漏
        //    （Spring Security 的 SecurityContextPersistenceFilter 会在
        //     请求结束时自动清理，这里显式清理是双保险）
        SecurityContextHolder.clearContext();

    }
}
