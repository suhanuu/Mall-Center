package com.wsh.hpu.common.utils;

import cn.hutool.core.util.HashUtil;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

public class RedisBloomFilter {

    private final StringRedisTemplate redis;
    private final String redisKey;      // Redis bitmap key
    private final long bitmapSize;      // bitmap 总位数
    private final int hashCount;        // 哈希函数个数

    /**
     * @param redis       StringRedisTemplate
     * @param redisKey    Redis key 名
     * @param bitmapSize  bitmap 大小（位数），建议：预计元素数 × 10
     * @param hashCount   哈希函数个数，建议 3~7
     */
    public RedisBloomFilter(StringRedisTemplate redis, String redisKey,
                            long bitmapSize, int hashCount) {
        this.redis = redis;
        this.redisKey = redisKey;
        this.bitmapSize = bitmapSize;
        this.hashCount = hashCount;
    }
    /** 添加元素 */
    public void add(String element) {
        long[] offsets = hashOffsets(element);
        for (long offset : offsets) {
            redis.opsForValue().setBit(redisKey, offset, true);
        }
    }

    /** 批量添加 */
    public void addAll(List<String> elements) {
        for (String e : elements) {
            add(e);
        }
    }

    /** 判断元素可能存在（可能误判，但不会漏判） */
    public boolean mightContain(String element) {
        long[] offsets = hashOffsets(element);
        for (long offset : offsets) {
            Boolean bit = redis.opsForValue().getBit(redisKey, offset);
            if (Boolean.FALSE.equals(bit)) {
                return false;  // 只要有一个位是 0，一定不存在
            }
        }
        return true;  // 所有位都是 1，可能存在
    }

    /** 计算多个哈希偏移量 */
    private long[] hashOffsets(String element) {
        long[] offsets = new long[hashCount];
        // 使用不同的种子生成多个哈希值
        for (int i = 0; i < hashCount; i++) {
            // 修复说明：
            // 1. Hutool 5.x 的 mixHash 返回 long，原代码用 Math.toIntExact 强转 int，
            //    当 hash 值超出 int 范围时抛出 ArithmeticException: "integer overflow"
            //    → 改为直接用 long 运算，不缩小类型
            // 2. Math.abs(Long.MIN_VALUE) 在 Java 中返回自身（负数），这是经典坑
            //    → 改为 ((hash % size) + size) % size，保证结果始终在 [0, size) 范围内
            long hash = HashUtil.mixHash(element + ":" + i);
            offsets[i] = ((hash % bitmapSize) + bitmapSize) % bitmapSize;
        }
        return offsets;
    }

    /** 删除整个 bloom filter（重建时用） */
    public void delete() {
        redis.delete(redisKey);
    }
}
