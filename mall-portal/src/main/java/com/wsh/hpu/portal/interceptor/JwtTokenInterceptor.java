package com.wsh.hpu.portal.interceptor;

import com.alibaba.druid.util.StringUtils;
import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String TOKEN_PREFIX = "Authorization:token:";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头中获取 token
        String token = request.getHeader(jwtProperties.getAdminTokenName());

        // 2. 如果自定义 token 头不存在
        if (StringUtils.isEmpty(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        try {
            log.info("jwt校验:{}", token);
            token = token.substring(7); // 去掉 "Bearer " 前缀，提取真正的 token
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long userId = Long.valueOf(claims.get("id").toString());

            //redis缓存验证token是否存在
            String redisKey = TOKEN_PREFIX + userId;
            String cacheToken = stringRedisTemplate.opsForValue().get(redisKey);
            if(cacheToken == null || !cacheToken.equals(token))
            {
                log.info("token已过期或不存在");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
            BaseContext.setCurrentId(userId); //设置当前登录用户id
            log.info("验证通过");
            //3、通过，放行
            return true;
        } catch (Exception ex) {
            //4、不通过，响应401状态码
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

    }

}
