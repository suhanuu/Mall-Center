package com.wsh.hpu.admin.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.PmsProductCategoryMapper;
import com.wsh.hpu.admin.service.PmsProductCategoryService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryPageDTO;
import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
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
public class PmsProductCategoryServiceImpl implements PmsProductCategoryService {

    private static final String CACHE_CATEGORY_TREE = "cache:category:tree";// 缓存key
    private static final String LOCK_CATEGORY_TREE = "lock:category:tree";// 锁key
    private static final String CACHE_NULL = "NULL";// 缓存空值
    private static final long CACHE_TTL_SECONDS = 3600;// 缓存时间
    private static final int TTL_RANDOM_RANGE = 300;// 随机范围
    @Autowired
    private PmsProductCategoryMapper pmsProductCategoryMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 获取随机时间
     */
    private long randomTtl() {
        return CACHE_TTL_SECONDS + ThreadLocalRandom.current().nextInt(TTL_RANDOM_RANGE);
    }
    /**
     * 删除分类缓存
     */
    private void deleteCategoryTreeCache() {
        stringRedisTemplate.delete(CACHE_CATEGORY_TREE);
    }



    /**
     * 获取商品分类列表
     * @param parentId
     * @param pmsProductCategoryPageDTO
     * @return
     */
    @Override
    public PageResult list(Long parentId, PmsProductCategoryPageDTO pmsProductCategoryPageDTO) {

        // 1. 创建分页对象
        Page<PmsProductCategory> page = new Page<>(pmsProductCategoryPageDTO.getPageNum(), pmsProductCategoryPageDTO.getPageSize());

        // 2. 构建查询条件
        LambdaQueryWrapper<PmsProductCategory> wrapper = new LambdaQueryWrapper<>();

        // 根据 parentId 查询子分类
        wrapper.eq(PmsProductCategory::getParentId, parentId);

        // 按 sort 升序，createTime 降序
        wrapper.orderByDesc(PmsProductCategory::getSort);
//                .orderByDesc(PmsProductCategory::getCreateTime);

        // 3. 执行分页查询
        IPage<PmsProductCategory> result = pmsProductCategoryMapper.selectPage(page, wrapper);

        // 4. 返回分页结果
        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 获取商品分类及其子分类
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
        Boolean lock = stringRedisTemplate.opsForValue().setIfAbsent(LOCK_CATEGORY_TREE, "1",100, TimeUnit.SECONDS);
        if(Boolean.TRUE.equals(lock)){
            try{
                //双重检查
                if(StringUtils.hasText(cacheValue)){
                    if(CACHE_NULL.equals(cacheValue))
                    {
                        return null;
                    }
                    return JSONUtil.toList(cacheValue, PmsProductCategoryVO.class);
                }
                LambdaQueryWrapper<PmsProductCategory> wrapper = new LambdaQueryWrapper<>();

                wrapper.eq(PmsProductCategory::getParentId, 0)
                        .orderByAsc(PmsProductCategory::getSort)
                        .orderByDesc(PmsProductCategory::getCreateTime);

                List<PmsProductCategory> parentCategories = pmsProductCategoryMapper.selectList(wrapper);
                List<PmsProductCategoryVO> result = parentCategories.stream()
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
                        .collect(Collectors.toList());

                //5、缓存数据
                stringRedisTemplate.opsForValue()
                        .set(CACHE_CATEGORY_TREE, JSONUtil.toJsonStr(result),
                                randomTtl(), TimeUnit.SECONDS);

                return result;

            }finally {
                //释放锁
                stringRedisTemplate.delete(LOCK_CATEGORY_TREE);
            }
        }else {
            try {
                Thread.sleep(50);
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
            return listWithChildren();
        }




    }

    /**
     * 根据id获取分类详情
     * @param id
     * @return
     */
    @Override
    public PmsProductCategoryVO get(Long id) {
        // 1. 根据id查询分类
        LambdaQueryWrapper<PmsProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductCategory::getId, id);
        PmsProductCategory parent = pmsProductCategoryMapper.selectOne(wrapper);
        // 2. 创建vo对象
        PmsProductCategoryVO vo = new PmsProductCategoryVO();
        // 3. 将查询结果复制给vo对象
        BeanUtils.copyProperties(parent, vo);
        // 4. 查询子类
        LambdaQueryWrapper<PmsProductCategory> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(PmsProductCategory::getParentId, parent.getId());
        List<PmsProductCategory> children = pmsProductCategoryMapper.selectList(childWrapper);
        vo.setChildren(children);
        // 5. 返回vo对象
        return vo;
    }

    /**
     * 添加分类
     * @param pmsProductCategoryDTO
     */
    @Override
    public void create(PmsProductCategoryDTO pmsProductCategoryDTO) {
        //1、创建实体类
        PmsProductCategory pmsProductCategory = new PmsProductCategory();
        BeanUtils.copyProperties(pmsProductCategoryDTO, pmsProductCategory);
        //2、添加分类
        pmsProductCategoryMapper.insert(pmsProductCategory);
        //3、清除缓存
        deleteCategoryTreeCache();
    }

    /**
     * 修改分类
     * @param id
     * @param pmsProductCategoryDTO
     */
    @Override
    public void update(Long id, PmsProductCategoryDTO pmsProductCategoryDTO) {
        PmsProductCategory pmsProductCategory = new PmsProductCategory();
        BeanUtils.copyProperties(pmsProductCategoryDTO, pmsProductCategory);
        pmsProductCategory.setId(id);
        pmsProductCategoryMapper.updateById(pmsProductCategory);
        //清除缓存
        deleteCategoryTreeCache();
    }

    /**
     * 删除分类
     * @param id
     */
    @Override
    public void delete(Long id) {
        // 1. 根据id查询分类
        LambdaQueryWrapper<PmsProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProductCategory::getId, id);
        PmsProductCategory parent = pmsProductCategoryMapper.selectOne(wrapper);
        // 2. 创建vo对象
        PmsProductCategoryVO vo = new PmsProductCategoryVO();
        // 3. 将查询结果复制给vo对象
        BeanUtils.copyProperties(parent, vo);
        // 4. 查询子类
        LambdaQueryWrapper<PmsProductCategory> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(PmsProductCategory::getParentId, parent.getId());
        List<PmsProductCategory> children = pmsProductCategoryMapper.selectList(childWrapper);
        //5、判断是否有子类
        if (children != null && !children.isEmpty()) {
            throw new BaseException(MessageConstant.CATEGORY_HAS_CHILDREN);
        }
        //6、删除
        pmsProductCategoryMapper.deleteById(id);
        //7、清除缓存
        deleteCategoryTreeCache();
    }

    /**
     * 修改显示状态
     * @param ids
     * @param showStatus
     */
    @Override
    public void updateShowStatus(List<Long> ids, Integer showStatus) {
        pmsProductCategoryMapper.updateShowStatus(ids, showStatus);
        //清除缓存
        deleteCategoryTreeCache();
    }

    /**
     * 修改导航栏显示状态
     * @param ids
     * @param navStatus
     */
    @Override
    public void updateNavStatus(List<Long> ids, Integer navStatus) {
        pmsProductCategoryMapper.updateNavStatus(ids, navStatus);
        //清除缓存
        deleteCategoryTreeCache();
    }
}
