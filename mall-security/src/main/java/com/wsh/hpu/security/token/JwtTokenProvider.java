package com.wsh.hpu.security.token;

import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.utils.JwtUtil;
import com.wsh.hpu.security.user.AdminUserDetailsLoader;
import com.wsh.hpu.security.user.JwtUserDetails;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class JwtTokenProvider {
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired(required = false)
    private AdminUserDetailsLoader adminUserDetailsLoader;

    /**
     * Redis 中存储 token 的 key 前缀。
     * admin 模块设为 "admin:token:"，portal 模块设为 "Authorization:token:"
     * 如果不设置，默认使用 "token:user:"
     */
    @Setter
    private String redisKeyPrefix = "token:user:";

    //Token创建
    public String createToken(Long userId, String username) {
        return createToken(userId, username, Collections.emptyList());
    }
    public String createToken(Long userId, String username, Collection<? extends GrantedAuthority> authorities) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userId);
        claims.put("username", username);
        String token = JwtUtil.createJWT(jwtProperties.getAdminSecretKey(), jwtProperties.getAdminTtl(), claims);
        //保存到Redis中
        stringRedisTemplate.opsForValue().set(redisKeyPrefix + userId, token, jwtProperties.getAdminTtl(), TimeUnit.MILLISECONDS);
        log.info("Jwt create for user: {}", username);
        return token;
    }
    //Token解析->Authentication
    public Authentication getAuthentication(String token) {
        Claims claims = JwtUtil.parseJWT(
                jwtProperties.getAdminSecretKey(),
                token
        );
        Long  userId = Long.valueOf(claims.get("id").toString());
        String username = claims.get("username").toString();

        // 加载用户权限：Admin 端有 RBAC，Portal 端无（可选注入）
        JwtUserDetails userDetails;
        if (adminUserDetailsLoader != null) {
            userDetails = (JwtUserDetails) adminUserDetailsLoader.loadUserByUserId(userId);
        } else {
            userDetails = new JwtUserDetails(userId, username);
        }
        // UsernamePasswordAuthenticationToken 的三个参数：
        //   principal   — 用户身份（UserDetails）
        //   credentials — 凭证（JWT 场景下不需要，填 null）
        //   authorities — 权限列表
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }
    //Token验证
    public boolean validateToken(String token) {
        try {
            Claims claims = JwtUtil.parseJWT(
                    jwtProperties.getAdminSecretKey(),
                    token
            );
            Long userId = Long.valueOf(claims.get("id").toString());
            //redis缓存验证token是否存在
            String redisKey = redisKeyPrefix + userId;
            String cachedToken = stringRedisTemplate.opsForValue().get(redisKey);
            return cachedToken != null && cachedToken.equals(token);
        } catch (Exception e) {
            log.info("Token validate error: {}", e.getMessage());
            return false;
        }
    }

    //token失效删除缓存
    public void invalidateToken(Long userId) {
        String redisKey = redisKeyPrefix + userId;
        stringRedisTemplate.delete(redisKey);
        log.info("Token invalidate for userId: {}", userId);
    }

    //从请求头中获取token
    public String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(jwtProperties.getAdminTokenName());
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
    }
        return null;
    }

}
