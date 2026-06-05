package com.wsh.hpu.portal.runner;

  import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
  import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
  import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
  import lombok.extern.slf4j.Slf4j;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.boot.ApplicationArguments;
  import org.springframework.boot.ApplicationRunner;
  import org.springframework.data.redis.core.StringRedisTemplate;
  import org.springframework.stereotype.Component;

  import java.util.List;
  import java.util.concurrent.TimeUnit;

  /**
   * 应用启动时将所有 SKU 库存预热到 Redis
   */
  @Slf4j
  @Component
  public class StockPreheatRunner implements ApplicationRunner {

      private static final String SECKILL_STOCK_KEY = "seckill:stock:";
      private static final long STOCK_TTL_DAYS = 7;  // Redis 中的库存 7 天过期（会被定时任务续期）

      @Autowired
      private PmsSkuStockMapper skuStockMapper;
      @Autowired
      private StringRedisTemplate stringRedisTemplate;

      @Override
      public void run(ApplicationArguments args) {
          log.info("---------- 库存预热开始 -----------");
          try {
              List<PmsSkuStock> allSku = skuStockMapper.selectList(
                      new LambdaQueryWrapper<PmsSkuStock>().gt(PmsSkuStock::getStock, 0));

              if (allSku == null || allSku.isEmpty()) {
                  log.info("无需要预热的库存");
                  return;
              }

              int count = 0;
              for (PmsSkuStock sku : allSku) {
                  String key = SECKILL_STOCK_KEY + sku.getId();
                  // 只在 key 不存在时才设置（避免覆盖 Redis 中已被秒杀扣除的库存）
                  Boolean absent = stringRedisTemplate.opsForValue()
                          .setIfAbsent(key, String.valueOf(sku.getStock()),
                                  STOCK_TTL_DAYS, TimeUnit.DAYS);
                  if (Boolean.TRUE.equals(absent)) {
                      count++;
                  }
              }
              log.info("------------ 库存预热完成: {}/{} 个 SKU -----------", count, allSku.size());
          } catch (Exception e) {
              log.error("库存预热失败（不影响业务）: {}", e.getMessage());
          }
      }
  }