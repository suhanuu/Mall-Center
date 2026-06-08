package com.wsh.hpu.search.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;


/**
 * Elasticsearch 配置类
 * - 开启 Spring Data Elasticsearch Repository 自动代理
 * - ES 连接由 spring.elasticsearch.uris 自动配置，无需手动创建客户端
 */

@Configuration
@EnableElasticsearchRepositories("com.wsh.hpu.search.repository")
public class ElasticSearchConfig {
}
