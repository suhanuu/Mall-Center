 package com.wsh.hpu.portal.task;

  import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
  import lombok.extern.slf4j.Slf4j;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.data.redis.core.Cursor;
  import org.springframework.data.redis.core.ScanOptions;
  import org.springframework.data.redis.core.StringRedisTemplate;
  import org.springframework.data.redis.core.RedisCallback;
  import org.springframework.scheduling.annotation.Scheduled;
  import org.springframework.stereotype.Component;

  /**
   * 定时将 Redis 库存同步到 MySQL
   * 每 5 分钟执行一次
   */
  @Slf4j
  @Component
  public class StockSyncTask {

      private static final String SECKILL_STOCK_KEY = "seckill:stock:";
      private static final String SYNC_LOCK_KEY = "lock:stock:sync";

      @Autowired
      private StringRedisTemplate stringRedisTemplate;
      @Autowired
      private PmsSkuStockMapper skuStockMapper;

      @Scheduled(cron = "0 */5 * * * ?")  // 每 5 分钟
      public void syncStockToMySQL() {
          // 分布式锁，防止多实例同时执行
          Boolean lock = stringRedisTemplate.opsForValue()
                  .setIfAbsent(SYNC_LOCK_KEY, "1", 240,
  java.util.concurrent.TimeUnit.SECONDS);
          if (!Boolean.TRUE.equals(lock)) {
              return;
          }

          try {
              // 用 SCAN 代替 KEYS，避免 O(N) 阻塞整个 Redis
              Integer synced = stringRedisTemplate.execute((RedisCallback<Integer>) connection -> {
                  int count = 0;
                  Cursor<byte[]> scanCursor = connection.scan(
                          ScanOptions.scanOptions()
                                  .match(SECKILL_STOCK_KEY + "*")
                                  .count(100)
                                  .build());
                  try {
                      while (scanCursor.hasNext()) {
                          String key = new String(scanCursor.next());
                          try {
                              String stockStr = stringRedisTemplate.opsForValue().get(key);
                              if (stockStr == null) continue;

                              Long skuId = Long.valueOf(key.substring(SECKILL_STOCK_KEY.length()));
                              int stock = Integer.parseInt(stockStr);

                              // 更新 MySQL（只减不加，防止把已售出的库存加回去）
                              skuStockMapper.syncStock(skuId, stock);
                              count++;
                          } catch (Exception e) {
                              log.warn("同步库存失败 key={}: {}", key, e.getMessage());
                          }
                      }
                  } finally {
                      scanCursor.close();
                  }
                  return count;
              });
              if (synced != null && synced > 0) {
                  log.info("库存同步完成: {} 个 SKU", synced);
              }
          } finally {
              stringRedisTemplate.delete(SYNC_LOCK_KEY);
          }
      }
  }