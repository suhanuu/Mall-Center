package com.wsh.hpu.portal.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import com.wsh.hpu.pojo.vo.user.PmsBrandVO;
import com.wsh.hpu.pojo.vo.user.PmsProductVO;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.mapper.PmsProductCategoryMapper;
import com.wsh.hpu.portal.mapper.PmsSkuStockMapper;
import com.wsh.hpu.portal.mapper.PmsPortalBrandMapper;
import com.wsh.hpu.portal.service.PmsPortalProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PmsPortalProductServiceImpl implements PmsPortalProductService {
    //分类树
    private static final String CACHE_CATEGORY_TREE = "cache:category:tree";
    private static final String LOCK_CATEGORY_TREE = "lock:category:tree";

    private static final String CACHE_PRODUCT_DETAIL = "cache:product:detail:";
    private static final String LOCK_PRODUCT_DETAIL = "lock:product:detail:"; // 互斥锁

    //搜索缓存
    private static final String CACHE_SEARCH = "cache:search:";
    private static final String LOCK_SEARCH = "lock:search:";


    private static final String CACHE_NULL = "NULL";// 缓存空值
    private static final long CACHE_TTL_SECONDS = 1800;                 // 30分钟
    private static final int TTL_RANDOM_RANGE = 300;                    // ±5分钟

    @Autowired
    private PmsPortalProductMapper pmsPortalProductMapper;
    @Autowired
    private PmsPortalBrandMapper pmsPortalBrandMapper;
    @Autowired
    private PmsSkuStockMapper pmsSkuStockMapper;
    @Autowired
    private PmsProductCategoryMapper pmsProductCategoryMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 获取商品详情缓存的TTL
     * @return
     */
    private long getCacheProductDetailTTL() {
        return CACHE_TTL_SECONDS + ThreadLocalRandom.current().nextInt(TTL_RANDOM_RANGE);
    }

    /**
     * 构建商品搜索缓存的key
     * @param dto
     * @return
     */
    private String buildSearchCacheKey(PmsProductPageDTO dto) {
        String keyword = StringUtils.hasText(dto.getKeyword()) ? dto.getKeyword() :
                "_";
        String brandId = dto.getBrandId() != null ?
                String.valueOf(dto.getBrandId()) : "_";
        String catId = dto.getProductCategoryId() != null ?
                String.valueOf(dto.getProductCategoryId()) : "_";
        int pageNum = dto.getPageNum() != null ? dto.getPageNum() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 10;
        return CACHE_SEARCH + keyword + ":" + brandId + ":" + catId + ":" + pageNum
                + ":" + pageSize;
    }

    /**
     *  前台商品搜索
     * @param pmsProductPageDTO
     * @return
     */
    @Override
    public PageResult search(PmsProductPageDTO pmsProductPageDTO) {
        String cacheKey = buildSearchCacheKey(pmsProductPageDTO);
        String lockKey = LOCK_SEARCH + cacheKey;

        String cacheValue = stringRedisTemplate.opsForValue().get(cacheKey);
        //缓存命中
        if(StringUtils.hasText(cacheValue)) {
            if(cacheValue.equals(CACHE_NULL)){
                return new PageResult(List.of(), 0L);
            }
            return JSONUtil.toBean(cacheValue, PageResult.class);
        }
        //缓存未命中
        Boolean lock = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "lock", 10, TimeUnit.SECONDS);
        if(Boolean.TRUE.equals(lock)) {
            try{
                cacheValue = stringRedisTemplate.opsForValue().get(cacheKey);
                if(StringUtils.hasText(cacheValue)) {
                    if(cacheValue.equals(CACHE_NULL)){
                        return new PageResult(List.of(), 0L);
                    }
                    return JSONUtil.toBean(cacheValue, PageResult.class);
                }

                int pageNum = pmsProductPageDTO.getPageNum() != null ? pmsProductPageDTO.getPageNum() : 1;
                int pageSize = pmsProductPageDTO.getPageSize() != null ? pmsProductPageDTO.getPageSize() : 10;

                Page<PmsProduct> page = new Page<>(pageNum, pageSize);
                LambdaQueryWrapper<PmsProduct> queryWrapper = new LambdaQueryWrapper<>();
                //添加搜索条件
                if(StringUtils.hasText(pmsProductPageDTO.getKeyword())){
                    queryWrapper.like(PmsProduct::getName, pmsProductPageDTO.getKeyword());
                }
                if(pmsProductPageDTO.getBrandId() != null) {
                    queryWrapper.eq(PmsProduct::getBrandId, pmsProductPageDTO.getBrandId());
                }
                if(pmsProductPageDTO.getProductCategoryId() != null) {
                    queryWrapper.eq(PmsProduct::getProductCategoryId, pmsProductPageDTO.getProductCategoryId());
                }
                queryWrapper.eq(PmsProduct::getPublishStatus, 1);
                queryWrapper.orderByAsc(PmsProduct::getSort);
                IPage<PmsProduct> pageResult = pmsPortalProductMapper.selectPage(page, queryWrapper);
                //将查询结果转为VO
                List<PmsProductVO> pmsProductVOList = pageResult.getRecords().stream()
                        .map(pmsProduct -> {
                            PmsProductVO vo = new PmsProductVO();
                            BeanUtils.copyProperties(pmsProduct, vo);
                            return vo;
                        })
                        .collect(Collectors.toList());

                //写缓存
                stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(new PageResult(pmsProductVOList, pageResult.getTotal())), getCacheProductDetailTTL(), TimeUnit.SECONDS);

                return new PageResult(pmsProductVOList, pageResult.getTotal());


            }finally {
                stringRedisTemplate.delete(lockKey);

            }
        }else{
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return search(pmsProductPageDTO);
        }

    }

    /**
     * 商品详情
     * @param id
     * @return
     */
    @Override
    public PmsProductVO detail(Long id) {

        //1、查询缓存
        String productDetail = stringRedisTemplate.opsForValue().get(CACHE_PRODUCT_DETAIL + id);
        //2、缓存命中
        if (StringUtils.hasText(productDetail)) {
            if (productDetail.equals(CACHE_NULL)) {
                return null;
            }
            PmsProductVO cachedVO = JSONUtil.toBean(productDetail, PmsProductVO.class);

            // 检查是否是预热的基本数据（brand 或 skuStockList 为 null）
            if (cachedVO.getBrand() == null || cachedVO.getSkuStockList() == null) {
                // 懒加载补充缺失的数据
                fillMissingData(cachedVO);

                // 更新缓存为完整数据
                stringRedisTemplate.opsForValue().set(
                        CACHE_PRODUCT_DETAIL + id,
                        JSONUtil.toJsonStr(cachedVO),
                        getCacheProductDetailTTL(),
                        TimeUnit.SECONDS);

            }

            return cachedVO;
        }
        //3、缓存未命中
        //4、加锁
        Boolean lock = stringRedisTemplate.opsForValue().setIfAbsent(LOCK_PRODUCT_DETAIL + id, "lock", 10, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(lock)) {
            try {
                //双重检查
                productDetail = stringRedisTemplate.opsForValue().get(CACHE_PRODUCT_DETAIL + id);
                if (StringUtils.hasText(productDetail)) {
                    if (productDetail.equals(CACHE_NULL)) {
                        return null;
                    }
                    PmsProductVO cachedVO = JSONUtil.toBean(productDetail, PmsProductVO.class);
                    // 检查是否是预热的基本数据（brand 或 skuStockList 为 null）
                    if (cachedVO.getBrand() == null || cachedVO.getSkuStockList() == null) {
                        // 懒加载补充缺失的数据
                        fillMissingData(cachedVO);
                        // 更新缓存为完整数据
                        stringRedisTemplate.opsForValue().set(
                                CACHE_PRODUCT_DETAIL + id,
                                JSONUtil.toJsonStr(cachedVO),
                                getCacheProductDetailTTL(),
                                TimeUnit.SECONDS);

                    }

                    return cachedVO;
                }
                //查询商品信息
                PmsProduct pmsProduct = pmsPortalProductMapper.selectById(id);
                if (pmsProduct == null) {
                    throw new BaseException(MessageConstant.PRODUCT_NOT_FOUND);
                }
                if(pmsProduct.getPublishStatus() != 1){
                    throw new BaseException(MessageConstant.PRODUCT_PULL_OFFLINE);
                }
                PmsProductVO pmsProductVO = new PmsProductVO();
                BeanUtils.copyProperties(pmsProduct, pmsProductVO);
                //查询商品品牌
                PmsBrand pmsBrand = pmsPortalBrandMapper.selectById(pmsProduct.getBrandId());
                PmsBrandVO pmsBrandVO = new PmsBrandVO();
                BeanUtils.copyProperties(pmsBrand, pmsBrandVO);
                pmsProductVO.setBrand(pmsBrandVO);
                //查询商品sku库存信息
                List<PmsSkuStock> pmsSkuStockList = pmsSkuStockMapper.selectList(new LambdaQueryWrapper<PmsSkuStock>()
                        .eq(PmsSkuStock::getProductId, id));
                pmsProductVO.setSkuStockList(pmsSkuStockList);

                //写入缓存
                stringRedisTemplate.opsForValue().set(CACHE_PRODUCT_DETAIL + id, JSONUtil.toJsonStr(pmsProductVO), getCacheProductDetailTTL(), TimeUnit.SECONDS);
                return pmsProductVO;
            } finally {
                stringRedisTemplate.delete(LOCK_PRODUCT_DETAIL + id);
            }

        } else {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return detail(id);
        }
    }
    /**
     * 补全商品缺失的品牌和 SKU 数据
     * @param vo 需要补全的商品 VO
     */
    private void fillMissingData(PmsProductVO vo) {
        // 补全品牌信息
        if(vo.getBrand() == null && vo.getBrandId() != null) {
            PmsBrand pmsBrand = pmsPortalBrandMapper.selectById(vo.getBrandId());
            if(pmsBrand != null) {
                PmsBrandVO pmsBrandVO = new PmsBrandVO();
                BeanUtils.copyProperties(pmsBrand, pmsBrandVO);
                vo.setBrand(pmsBrandVO);
            }
        }
        // 补全 SKU 列表
        if(vo.getSkuStockList() == null || vo.getSkuStockList().isEmpty()) {
            List<PmsSkuStock> pmsSkuStockList = pmsSkuStockMapper.selectList(
                    new LambdaQueryWrapper<PmsSkuStock>()
                            .eq(PmsSkuStock::getProductId, vo.getId()));
            vo.setSkuStockList(pmsSkuStockList);
        }
    }

    /**
     * 查询所有商品分类
     * @return
     */
    @Override
    public List<PmsProductCategoryVO> listWithChildren() {
        //1、查询缓存
        String cacheValue = stringRedisTemplate.opsForValue().get(CACHE_CATEGORY_TREE);
        //2、缓存命中
        if(StringUtils.hasText(cacheValue)){
            if(CACHE_NULL.equals(cacheValue))
            {
                return null;
            }
            return JSONUtil.toList(cacheValue, PmsProductCategoryVO.class);
        }
        //3、缓存未命中
        //4、加锁
        Boolean lock = stringRedisTemplate.opsForValue().setIfAbsent(LOCK_CATEGORY_TREE, "lock", 10, TimeUnit.SECONDS);
        if(Boolean.TRUE.equals(lock))
        {
            try{
                cacheValue = stringRedisTemplate.opsForValue().get(CACHE_CATEGORY_TREE);
                if(StringUtils.hasText(cacheValue))
                {
                    if(CACHE_NULL.equals(cacheValue))
                    {
                        return null;
                    }
                    return JSONUtil.toList(cacheValue, PmsProductCategoryVO.class);
                }
                //1、查询所有一级分类
                LambdaQueryWrapper<PmsProductCategory> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(PmsProductCategory::getParentId, 0);
                List<PmsProductCategory> pmsProductCategoryList = pmsProductCategoryMapper.selectList(queryWrapper);
                //2、查询所有二级分类
                List<PmsProductCategoryVO> pmsProductCategoryVOList = pmsProductCategoryList.stream()
                        .map(parent -> {
                            //创建vo对象，将上面查询到的父类属性赋值给vo对象
                            PmsProductCategoryVO vo = new PmsProductCategoryVO();
                            BeanUtils.copyProperties(parent, vo);
                            //查询子类
                            LambdaQueryWrapper<PmsProductCategory> childWrapper = new LambdaQueryWrapper<>();
                            childWrapper.eq(PmsProductCategory::getParentId, parent.getId())
                                    .orderByAsc(PmsProductCategory::getSort)
                                    .orderByDesc(PmsProductCategory::getCreateTime);

                            List<PmsProductCategory> children = pmsProductCategoryMapper.selectList(childWrapper);

                            vo.setChildren(children);

                            return vo;
                        })
                        .toList();
                //3、写入缓存
                stringRedisTemplate.opsForValue().set(CACHE_CATEGORY_TREE, JSONUtil.toJsonStr(pmsProductCategoryVOList), getCacheProductDetailTTL(), TimeUnit.SECONDS);

                return pmsProductCategoryVOList;

            }finally{
                //删除锁
                stringRedisTemplate.delete(LOCK_CATEGORY_TREE);
            }
        }else{
            try{
                Thread.sleep(50);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
            return listWithChildren();
        }
    }
}