package com.wsh.hpu.portal.runner;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import com.wsh.hpu.pojo.vo.user.PmsProductVO;
import com.wsh.hpu.portal.mapper.PmsPortalBrandMapper;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.mapper.PmsProductCategoryMapper;
import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 缓存预热
 */
@Component
@Slf4j
public class CachePreheatRunner implements ApplicationRunner {

    private static final String CACHE_PRODUCT_DETAIL = "cache:product:detail:";
    private static final String CACHE_CATEGORY_TREE = "cache:category:tree";
    private static final String CACHE_BRAND_ALL = "cache:brand:all";
    private static final long CACHE_TTL = 1800;

    @Autowired
    private PmsPortalProductMapper productMapper;
    @Autowired
    private PmsProductCategoryMapper categoryMapper;
    @Autowired
    private PmsPortalBrandMapper brandMapper;
    @Autowired
    private PmsSkuStockMapper skuStockMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(ApplicationArguments args) {
        log.info("----------- 缓存预热开始 ------------");

        // 异步预热，不阻塞应用启动
        CompletableFuture.runAsync(() -> {
            try {
                // 给点时间让数据库连接池初始化（尤其是 Docker Compose 冷启动）
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            try {
                preheatBrandList();
                preheatCategoryTree();
                preheatHotProducts();
            } catch (Exception e) {
                log.error("缓存预热异常（不影响业务）: {}", e.getMessage(), e);
            }

            log.info("-------------- 缓存预热完成 -------------");
        });
    }

    // 预热热门商品(销量前100）
    private void preheatHotProducts() {
        log.info("开始预热热门商品");
        try{
            List<PmsProduct> hotProducts = productMapper.selectList(
                    new LambdaQueryWrapper<PmsProduct>()
                            .eq(PmsProduct::getPublishStatus, 1)
                            .orderByDesc(PmsProduct::getSale)
                            .last("LIMIT 100"));
            if (hotProducts == null || hotProducts.isEmpty()) return;

            int count = 0;
            for (PmsProduct p : hotProducts) {
                String key = CACHE_PRODUCT_DETAIL + p.getId();
                if (stringRedisTemplate.hasKey(key)) continue;
                // 简单预热商品详情（只存基本信息，品牌和 SKU 后续懒加载）
                PmsProductVO vo = new PmsProductVO();
                BeanUtils.copyProperties(p, vo);
                stringRedisTemplate.opsForValue().set(key,
                        JSONUtil.toJsonStr(vo), CACHE_TTL, TimeUnit.SECONDS);
                count++;
            }
            log.info("预热热门商品详情: {} 个", count);

        }catch(Exception e){
            log.error("预热热门商品失败: {}", e.getMessage());
        }
    }

    // 预热商品分类树
    private void preheatCategoryTree() {
        try {
            // 如果已经有缓存就跳过
            if
            (Boolean.TRUE.equals(stringRedisTemplate.hasKey(CACHE_CATEGORY_TREE))) {
                log.info("分类树缓存已存在，跳过预热");
                return;
            }
            List<PmsProductCategory> parents = categoryMapper.selectList(
                    new LambdaQueryWrapper<PmsProductCategory>().eq(PmsProductCategory::getParentId, 0));
            List<PmsProductCategoryVO> tree = parents.stream().map(parent -> {
                PmsProductCategoryVO vo = new PmsProductCategoryVO();
                BeanUtils.copyProperties(parent, vo);
                List<PmsProductCategory> children = categoryMapper.selectList(
                        new LambdaQueryWrapper<PmsProductCategory>()
                                .eq(PmsProductCategory::getParentId,
                                        parent.getId())
                                .orderByAsc(PmsProductCategory::getSort));
                vo.setChildren(children);
                return vo;
            }).collect(Collectors.toList());

            stringRedisTemplate.opsForValue().set(CACHE_CATEGORY_TREE,
                    JSONUtil.toJsonStr(tree), CACHE_TTL, TimeUnit.SECONDS);
            log.info("预热分类树: {} 个一级分类", tree.size());
        } catch (Exception e) {
            log.warn("预热分类树失败: {}", e.getMessage());
        }
    }

    // 预热品牌列表
    private void preheatBrandList() {
        log.info("开始预热品牌列表");
        try{
            List<PmsBrand> brands = brandMapper.selectList( null);
            if(brands != null){
                stringRedisTemplate.opsForValue().set(CACHE_BRAND_ALL, JSONUtil.toJsonStr( brands), 3600, TimeUnit.SECONDS);
            }
        }catch (Exception e){
            log.error("预热品牌列表失败: {}", e.getMessage());
        }
    }
}
