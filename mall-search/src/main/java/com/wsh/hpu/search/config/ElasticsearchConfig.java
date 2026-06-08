package com.wsh.hpu.search.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wsh.hpu.common.config.JacksonObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Elasticsearch 配置类
 * - 开启 Spring Data Elasticsearch Repository 自动代理
 * - ES 连接由 spring.elasticsearch.uris 自动配置，无需手动创建客户端
 */
@Configuration
@EnableElasticsearchRepositories("com.wsh.hpu.search.repository")
public class ElasticsearchConfig implements WebMvcConfigurer {

    @Bean
    @Primary
    public ObjectMapper jacksonObjectMapper() {
        return new JacksonObjectMapper();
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

}

