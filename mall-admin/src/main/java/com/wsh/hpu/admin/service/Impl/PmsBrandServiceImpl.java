package com.wsh.hpu.admin.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.PmsBrandMapper;
import com.wsh.hpu.admin.service.PmsBrandService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.PmsBrandDTO;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;
import com.wsh.hpu.pojo.dto.admin.PmsBrandPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsBrandVO;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class PmsBrandServiceImpl implements PmsBrandService {

    private static final String CACHE_BRAND_ALL="cache:brand:all"; // 缓存品牌列表
    private static final String LOCK_BRAND_ALL="lock:brand:all";//互斥锁（放击穿）
    private static final String CACHE_NULL = "NULL";//缓存空值(防穿透)
    private static final Long CACHE_TTL_SECONDS = 3600L; // 缓存有效期秒
    private static final int TTL_RANDOM_RANGE = 300;//随机数

    @Autowired
    private PmsBrandMapper pmsBrandMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    /**
     * 获取随机TTL
     */
    private long getRandomTTL() {
        return CACHE_TTL_SECONDS + ThreadLocalRandom.current().nextInt(TTL_RANDOM_RANGE);
    }

    /**
     * 删除品牌缓存
     */

    private void deleteBrandCache() {
        stringRedisTemplate.delete(CACHE_BRAND_ALL);
    }



    /**
     * 获取所有品牌
     */
    @Override
    public List<PmsBrandVO> listAll() {
        //1、查redis缓存
        String cacheBrandAll = stringRedisTemplate.opsForValue().get(CACHE_BRAND_ALL);
        //2、缓存命中
        if (StringUtils.hasText(cacheBrandAll)) {
            if(CACHE_NULL.equals(cacheBrandAll)){
                return null;
            }
            return JSONUtil.toList(cacheBrandAll, PmsBrandVO.class);
        }
        //3、缓存未命中（加互斥锁，放击穿） 只有key存在时返回成功
        Boolean getLock = stringRedisTemplate.opsForValue().setIfAbsent(LOCK_BRAND_ALL, "1", 10, TimeUnit.SECONDS);
        if(Boolean.TRUE.equals(getLock)){
            try {
                //4、双重检查
                cacheBrandAll = stringRedisTemplate.opsForValue().get(CACHE_BRAND_ALL);
                if (StringUtils.hasText(cacheBrandAll)) {
                    if (CACHE_NULL.equals(cacheBrandAll)) {
                        return null;
                    }
                    return JSONUtil.toList(cacheBrandAll, PmsBrandVO.class);
                }
                List<PmsBrandVO> pmsBrandVOList = pmsBrandMapper.selectList();
                if (pmsBrandVOList == null) {
                    stringRedisTemplate.opsForValue().set(CACHE_BRAND_ALL, CACHE_NULL, getRandomTTL(), TimeUnit.SECONDS);
                } else {
                    //写入缓存，加入随机时间，防止缓存雪崩
                    stringRedisTemplate.opsForValue().set(CACHE_BRAND_ALL, JSONUtil.toJsonStr(pmsBrandVOList), getRandomTTL(), TimeUnit.SECONDS);

                }
                return pmsBrandVOList;
            }finally {
                stringRedisTemplate.delete(LOCK_BRAND_ALL);
            }

        }else{
            //没拿到锁，重试
            try{
                Thread.sleep(50);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
        return listAll();//递归重试
    }

    /**
     * 分页查询品牌
     */
    @Override
    public PageResult brandPage(PmsBrandPageDTO pmsBrandPageDTO) {
        // 1. 创建分页对象
        Page<PmsBrand> page = new Page<>(pmsBrandPageDTO.getPageNum(), pmsBrandPageDTO.getPageSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<PmsBrand> wrapper = new LambdaQueryWrapper<>();

        String keyword = pmsBrandPageDTO.getKeyword();
        // 关键字搜索：品牌名称模糊查询
        if (StringUtils.hasText(keyword)) {
            wrapper.like(PmsBrand::getName, keyword);
        }

        // 按 sort 升序排列
        wrapper.orderByDesc(PmsBrand::getSort);

        // 3. 执行分页查询
        IPage<PmsBrand> result = pmsBrandMapper.selectPage(page, wrapper);

        // 4. 返回分页结果
        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 获取品牌详情
     * @param id
     * @return
     */
    @Override
    public PmsBrandVO getBrandById(Long id) {
        //解决缓存击穿

        return pmsBrandMapper.getBrandById(id);
    }

    /**
     * 创建品牌
     * @param pmsBrandDTO
     */
    @Override
    public void createBrand(PmsBrandDTO pmsBrandDTO) {
        PmsBrand pmsBrand = new PmsBrand();
        BeanUtils.copyProperties(pmsBrandDTO, pmsBrand);
        // mybatis-plus插入数据库
        pmsBrandMapper.insert(pmsBrand);
        // 删除缓存
        deleteBrandCache();
    }

    /**
     * 修改品牌
     * @param id
     * @param pmsBrandDTO
     */
    @Override
    public void updateBrand(Long id, PmsBrandDTO pmsBrandDTO) {
        PmsBrand pmsBrand = new PmsBrand();
        BeanUtils.copyProperties(pmsBrandDTO, pmsBrand);
        pmsBrand.setId(id);
        pmsBrandMapper.updateById(pmsBrand); // mybatis-plus更新数据库
        // 删除缓存
        deleteBrandCache();
    }

    /**
     * 删除品牌
     * @param id
     */
    @Override
    public void deleteBrand(Long id) {
        // mybatis-plus删除数据库
        pmsBrandMapper.deleteById(id);
        // 删除缓存
        deleteBrandCache();
    }

    /**
     * 批量修改品牌显示状态
     * @param ids
     * @param showStatus
     */
    @Override
    public void updateShowStatus(List<Long> ids, Integer showStatus) {
        pmsBrandMapper.updateShowStatus(ids, showStatus);
        // 删除缓存
        deleteBrandCache();
    }


}
