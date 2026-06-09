
  package com.wsh.hpu.portal.config;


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

  /**
   * Portal 模块 Spring Security 配置。
   * 与 AdminSecurityConfig 的区别：
   *   -
  放行路径不同：/sso/login、/sso/register、/payNotify/**
   *   - Redis key 前缀不同:"Authorization:token:"
   */
  @Configuration
  @EnableWebSecurity
  @EnableMethodSecurity
  public class PortalSecurityConfig {

      @Autowired
      private JwtTokenProvider jwtTokenProvider;

      /**
       * 设置 portal 模块专用的 Redis key 前缀。
       * 与现有逻辑保持一致：Authorization:token:
       */
      @PostConstruct
      public void initRedisKeyPrefix() {
          jwtTokenProvider.setRedisKeyPrefix("Authorization:token:");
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
      public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
  {
          http
                  .csrf(csrf -> csrf.disable())
                  .sessionManagement(sm ->
                          sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                  .authorizeHttpRequests(auth -> auth
                          // 排除 favicon 请求
                          .requestMatchers("/favicon.ico").denyAll()
                          // 认证接口 — 允许匿名
                          .requestMatchers(
                                  "/sso/login",
                                  "/sso/register",
                                  "/sso/sendAuthCode"
                          ).permitAll()
                          // 支付异步回调 —允许匿名（支付宝调用）
                          .requestMatchers("/payNotify/**").permitAll()
                          // 商品浏览 — 允许匿名访问
                          .requestMatchers(
                                  "/product/**",
                                  "/brand/**"
                          ).permitAll()
                          // Knife4j / Swagger 文档 —允许匿名
                          .requestMatchers(
                                  "/doc.html",
                                  "/webjars/**",
                                  "/v3/api-docs/**",
                                  "/swagger-resources/**"
                          ).permitAll()
                          // 其他所有请求（购物车、订单、地址等）— 需要认证
                          .anyRequest().authenticated()
                  )

  .addFilterBefore(jwtTokenInterceptor(), UsernamePasswordAuthenticationFilter.class)
                  .exceptionHandling(ex -> ex
                          .authenticationEntryPoint(new
                                  JsonAuthenticationEntryPoint())
                          .accessDeniedHandler(new
                                  JsonAccessDeniedHandler())
                  );

          return http.build();
      }
  }