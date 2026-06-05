package com.wsh.hpu.portal.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.common.utils.RedisBloomFilter;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 初始化布隆过滤器（应用启动时加载所有有库存的 SKU ID）
 * <p>
 * 修复说明：原代码加载的是 PmsProduct.id（商品ID），但秒杀接口 /seckill/place
 * 传入的是 skuId → 布隆过滤器查询的 key 永远匹配不上，所有请求都被第 1 层拦截为"商品不存在"。
 * 改为加载 PmsSkuStock.id（SKU ID），与秒杀接口入参对齐。
 */
@Slf4j
@Configuration
public class BloomFilterConfig {

    private static final String BLOOM_SKU_KEY = "bloom:sku";
    private static final String BLOOM_INIT_FLAG = "bloom:sku:initialized";
    // 预计 10 万个 SKU，bitmap 100 万位 ≈ 125KB
    private static final long BITMAP_SIZE = 1_000_000L;
    private static final int HASH_COUNT = 5;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private PmsSkuStockMapper skuStockMapper;

    @Bean
    public RedisBloomFilter productBloomFilter() {
        RedisBloomFilter filter = new RedisBloomFilter(
                stringRedisTemplate, BLOOM_SKU_KEY, BITMAP_SIZE, HASH_COUNT);

        // 异步初始化（首次启动或 Redis 中没有标记时）
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(2000); // 等 DB 连接池 ready
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            // 检查是否已初始化
            Boolean initialized = stringRedisTemplate.hasKey(BLOOM_INIT_FLAG);
            if (Boolean.TRUE.equals(initialized)) {
                log.info("布隆过滤器已初始化，跳过");
                return;
            }

            try {
                // 加载所有有库存的 SKU ID（与秒杀接口的 skuId 匹配）
                List<PmsSkuStock> skus = skuStockMapper.selectList(
                        new LambdaQueryWrapper<PmsSkuStock>()
                                .gt(PmsSkuStock::getStock, 0));
                if (skus != null && !skus.isEmpty()) {
                    for (PmsSkuStock sku : skus) {
                        filter.add(String.valueOf(sku.getId()));
                    }
                    // 标记已初始化
                    stringRedisTemplate.opsForValue().set(BLOOM_INIT_FLAG, "1");
                    log.info("布隆过滤器初始化完成，加载 {} 个 SKU ID", skus.size());
                }

            } catch (Exception e) {
                log.error("布隆过滤器初始化失败（不影响业务）: {}", e.getMessage());
            }
        });

        return filter;
    }
}