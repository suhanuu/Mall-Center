package com.wsh.hpu.portal.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wsh.hpu.common.config.JacksonObjectMapper;
import com.wsh.hpu.portal.interceptor.JwtTokenInterceptor;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Slf4j
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private JwtTokenInterceptor jwtTokenInterceptor;
    @Bean
    @Primary
    public ObjectMapper jacksonObjectMapper() {
        return new JacksonObjectMapper();
    }

    @Bean
    public GroupedOpenApi portalApi() {
        return GroupedOpenApi.builder()
                .group("用户端接口")
                .displayName("用户端接口")
                .packagesToScan("com.wsh.hpu.portal.controller")
                .build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("商城用户端接口文档")
                        .version("2.0")
                        .description("商城用户端接口文档")
                        .contact(new Contact()
                                .name("wsh")
                                .email("suhano@126.com")));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
    // 添加拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("开始自定义注册拦截器");
        registry.addInterceptor(jwtTokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/sso/login", "/sso/register", "/sso/sendAuthCode")
                .excludePathPatterns("/payNotify/**")
                .excludePathPatterns("/doc.html", "/webjars/**", "/v3/api-docs/**", "/swagger-resources/**");
    }
}
