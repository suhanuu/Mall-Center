package com.wsh.hpu.admin.config;


import com.wsh.hpu.security.filter.JwtTokenInterceptor;
import com.wsh.hpu.security.handle.JsonAccessDeniedHandler;
import com.wsh.hpu.security.handle.JsonAuthenticationEntryPoint;
import com.wsh.hpu.security.token.JwtTokenProvider;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class AdminSecurityConfig {
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // 设置 Redis admin存储 token 的 key 前缀
    @PostConstruct
    public void initRedisKeyPrefix() {
        jwtTokenProvider.setRedisKeyPrefix("admin:token:");
    }

    /**
     * 手动创建 JwtAuthenticationFilter bean，不标注 @Component，
     * 防止被 Spring Boot 自动注册为全局 Servlet Filter。
     */
    @Bean
    public JwtTokenInterceptor jwtTokenInterceptor() {
        return new JwtTokenInterceptor(jwtTokenProvider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


        http     //1、关闭csrf
                .csrf(csrf->csrf.disable())
                //2、不通过Session获取SecurityContext
                .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //3、路径权限规则
                .authorizeHttpRequests(auth->
                        auth
                                // 排除 favicon 请求
                                .requestMatchers("/favicon.ico").denyAll()
                                .requestMatchers("/admin/login","/admin/register").permitAll()
                                .requestMatchers( "/doc.html",
                                        "/webjars/**",
                                        "/v3/api-docs/**",
                                        "/swagger-resources/**").permitAll()
                                .requestMatchers("/admin/**").authenticated()
                                .anyRequest().denyAll())
                //4、添加自定义过滤器
                .addFilterBefore(jwtTokenInterceptor(), UsernamePasswordAuthenticationFilter.class)
                //5、异常处理
                .exceptionHandling(ex->ex.authenticationEntryPoint(new JsonAuthenticationEntryPoint())
                        .accessDeniedHandler(new JsonAccessDeniedHandler())
                );
        return http.build();

    }
}
