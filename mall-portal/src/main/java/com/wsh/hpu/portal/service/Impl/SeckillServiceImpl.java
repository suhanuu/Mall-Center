package com.wsh.hpu.portal.service.Impl;

import cn.hutool.core.util.IdUtil;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.security.util.SecurityUtils;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.common.utils.RedisBloomFilter;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.pojo.entity.user.Order;
import com.wsh.hpu.pojo.vo.user.GenerOrderVO;
import com.wsh.hpu.portal.mapper.OmsOrderItemMapper;
import com.wsh.hpu.portal.mapper.OmsPortalOrderMapper;
import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
import com.wsh.hpu.portal.service.SeckillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class SeckillServiceImpl implements SeckillService {
    private static final String SECKILL_STOCK_KEY = "seckill:stock:";     // 库存缓存 key
    private static final String SECKILL_IDEMPOTENT = "seckill:idempotent:"; // 幂等键
    private static final long IDEMPOTENT_TTL_MINUTES = 5;
    private static final String SECKILL_SOLD_OUT = "seckill:soldout:";    // 售罄标记

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedisBloomFilter productBloomFilter;
    @Autowired
    private RedisScript<Long> stockDeductScript;
    @Autowired
    private PmsSkuStockMapper skuStockMapper;
    @Autowired
    private OmsPortalOrderMapper orderMapper;
    @Autowired
    private OmsOrderItemMapper orderItemMapper;

    @Override
    public GenerOrderVO placeSeckillOrder(Long skuId, Integer quantity, String idempotentKey) {
        String productIdStr = String.valueOf(skuId);
        Long memberId = SecurityUtils.getCurrentUserId();

        // ── 第 1 层：布隆过滤器（防缓存穿透） ──
        if (!productBloomFilter.mightContain(productIdStr)) {
            throw new BaseException(MessageConstant.PRODUCT_NOT_FOUND);
        }

        // ── 第 2 层：幂等键校验（防重复提交） ──
        // 修复说明：原代码用 setIfPresent（Redis SET ... XX：key 存在才写入），
        //   第一次请求 key 不存在 → 写入失败 → 被当作"重复下单"拦截；
        //   第二次请求 key 已存在 → 写入成功 → 反而放行。行为完全相反。
        //   改为 setIfAbsent（Redis SET ... NX：key 不存在才写入），首次写入成功放行、重复写入失败拦截。
        String idempotentRedisKey = SECKILL_IDEMPOTENT + idempotentKey;
        Boolean consumed = stringRedisTemplate.opsForValue()
                .setIfAbsent(idempotentRedisKey, "0", IDEMPOTENT_TTL_MINUTES, TimeUnit.MINUTES);
        if (!Boolean.TRUE.equals(consumed)) {
            throw new BaseException(MessageConstant.ORDER_DUPLICATE);
        }

        // ── 第 3 层：售罄标记（快速拒绝） ──
        String soldOutKey = SECKILL_SOLD_OUT + skuId;
        if (stringRedisTemplate.hasKey(soldOutKey)) {
            throw new BaseException(MessageConstant.SECKILL_STOCK_EMPTY);
        }

        // ── 第 4 层：Lua 原子扣库存 ──
        String stockKey = SECKILL_STOCK_KEY + skuId;
        Long result = stringRedisTemplate.execute(
                stockDeductScript,
                Collections.singletonList(stockKey),
                String.valueOf(quantity));

        if (result == null || result == -1) {
            // Redis 中无库存缓存 → 回源 DB 检查
            PmsSkuStock sku = skuStockMapper.selectById(skuId);
            if (sku == null) {
                throw new BaseException(MessageConstant.SKU_STOCK_NOT_FOUND);
            }
            // 懒加载到 Redis，设置 7 天 TTL，与 StockPreheatRunner 保持一致
            stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(sku.getStock()), 7, TimeUnit.DAYS);
            // 重试一次
            result = stringRedisTemplate.execute(
                    stockDeductScript,
                    Collections.singletonList(stockKey),
                    String.valueOf(quantity));
        }

        if (result == null || result == 0) {
            // 售罄 → 打标记（60 秒过期，之后可能有人取消订单回退库存）
            stringRedisTemplate.opsForValue().set(soldOutKey, "1", 60, TimeUnit.SECONDS);
            throw new BaseException(MessageConstant.SKU_STOCK_INSUFFICIENT);
        }

        // ── 第 5 层：创建订单 ──
        try {
            PmsSkuStock sku = skuStockMapper.selectById(skuId);
            String orderSn = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                    + IdUtil.getSnowflake(1, 2).nextIdStr();

            OmsOrder order = new OmsOrder();
            order.setMemberId(memberId);
            order.setOrderSn(orderSn);
            order.setTotalAmount(sku.getPrice().multiply(BigDecimal.valueOf(quantity)));
            order.setPayAmount(sku.getPrice().multiply(BigDecimal.valueOf(quantity)));
            order.setStatus(OmsOrder.Wait_Pay);
            order.setPayType(1);
            orderMapper.insert(order);

            OmsOrderItem item = new OmsOrderItem();
            item.setOrderId(order.getId());
            item.setOrderSn(orderSn);
            item.setProductId(sku.getProductId());
            item.setProductSkuId(skuId);
            item.setProductPrice(sku.getPrice());
            item.setProductQuantity(quantity);
            orderItemMapper.insert(item);

            Order vo = new Order();
            vo.setId(order.getId());
            vo.setOrderSn(orderSn);
            vo.setPayAmount(order.getPayAmount());
            vo.setTotalAmount(order.getTotalAmount());
            vo.setStatus(order.getStatus());
            vo.setCreateTime(order.getCreateTime());

            log.info("秒杀订单创建成功: orderSn={}, skuId={}, qty={}", orderSn, skuId, quantity);
            return GenerOrderVO.builder().Order(vo).build();

        } catch (Exception e) {
            // 回滚 Redis 库存
            stringRedisTemplate.opsForValue().increment(stockKey, quantity);
            stringRedisTemplate.delete(soldOutKey);
            throw new BaseException(MessageConstant.SECKILL_ORDER_FAILED);
        }
    }

    @Override
    public void preheatStock(Long skuId) {
        PmsSkuStock sku = skuStockMapper.selectById(skuId);
        if (sku == null) {
            throw new BaseException(MessageConstant.SKU_STOCK_NOT_FOUND);
        }
        String stockKey = SECKILL_STOCK_KEY + skuId;
        stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(sku.getStock()));
        log.info("秒杀库存预热: skuId={}, stock={}", skuId, sku.getStock());
    }
}
