package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.admin.mapper.PmsProductCategoryMapper;
import com.wsh.hpu.admin.mapper.PmsProductMapper;
import com.wsh.hpu.admin.mapper.PmsSkuStockMapper;
import com.wsh.hpu.admin.service.PmsProductService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.admin.PmsProductDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.dto.admin.PmsSkuStockDTO;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.pojo.vo.admin.PmsProductVO;
import com.wsh.hpu.pojo.vo.admin.PmsSkuStockVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PmsProductServiceImpl implements PmsProductService {

    private static final String CACHE_PRODUCT_DETAIL = "cache:product:detail:";

    @Autowired
    private PmsProductMapper pmsProductMapper;
    @Autowired
    private PmsSkuStockMapper pmsSkuStockMapper;
    @Autowired
    private PmsProductCategoryMapper pmsProductCategoryMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 删除缓存
     */
    private void deleteBrandCache(Long id) {
        stringRedisTemplate.delete(CACHE_PRODUCT_DETAIL + "id");
    }
    /**
     * 创建商品
     * @param pmsProductDTO
     */
    @Override
    public void createProduct(PmsProductDTO pmsProductDTO) {
        PmsProduct pmsProduct = new PmsProduct();
        BeanUtils.copyProperties(pmsProductDTO, pmsProduct);
        pmsProductMapper.insert(pmsProduct);
        //获取商品SKU
        List<PmsSkuStockDTO> pmsSkuStockList = pmsProductDTO.getSkuStockList();
        for (PmsSkuStockDTO pmsSkuStockDTO : pmsSkuStockList) {
            PmsSkuStock pmsSkuStock = new PmsSkuStock();
            BeanUtils.copyProperties(pmsSkuStockDTO, pmsSkuStock);
            pmsSkuStock.setProductId(pmsProduct.getId());
            //插入SKU
            pmsSkuStockMapper.insert(pmsSkuStock);
        }

    }

    /**
     *  分页查询商品
     * @param pmsProductPageDTO
     * @return
     */
    @Override
    public PageResult list(PmsProductPageDTO pmsProductPageDTO) {
        //创建分页
        Page<PmsProduct> page = new Page<>(pmsProductPageDTO.getPageNum(), pmsProductPageDTO.getPageSize());
        //构建查询条件
        LambdaQueryWrapper<PmsProduct> queryWrapper = new LambdaQueryWrapper<>();
        // 关键字模糊查询（不为空时才添加条件）
        if (pmsProductPageDTO.getKeyword() != null && !pmsProductPageDTO.getKeyword().isEmpty()) {
            queryWrapper.like(PmsProduct::getName, pmsProductPageDTO.getKeyword());
        }

        // 品牌ID精确查询（不为空时才添加条件）
        if (pmsProductPageDTO.getBrandId() != null) {
            queryWrapper.eq(PmsProduct::getBrandId, pmsProductPageDTO.getBrandId());
        }

        // 商品分类ID精确查询（不为空时才添加条件）
        if (pmsProductPageDTO.getProductCategoryId() != null) {
            queryWrapper.eq(PmsProduct::getProductCategoryId, pmsProductPageDTO.getProductCategoryId());
        }
        // 升序
        queryWrapper.orderByAsc(PmsProduct::getSort);
        //分页查询
        IPage<PmsProduct> result = pmsProductMapper.selectPage(page, queryWrapper);
        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 获取商品编辑信息
     * @param id
     * @return
     */
    @Override
    public PmsProductVO getInfo(Long id) {
        PmsProductVO pmsProductVO = new PmsProductVO();
        PmsProduct pmsProduct = pmsProductMapper.selectById(id);
        //判断商品是否存在
        if(pmsProduct == null)
        {
            throw new BaseException(MessageConstant.PRODUCT_NOT_FOUND);
        }
        BeanUtils.copyProperties(pmsProduct, pmsProductVO);
        //获取商品分类
        PmsProductCategory pmsProductCategory = pmsProductCategoryMapper.selectById(pmsProduct.getProductCategoryId());
        pmsProductVO.setCateParentId(pmsProductCategory.getParentId());
        List<PmsSkuStock> pmsSkuStockList = pmsSkuStockMapper.selectList(new LambdaQueryWrapper<PmsSkuStock>().eq(PmsSkuStock::getProductId, pmsProduct.getId()));
        //转换为VO列表
        List<PmsSkuStockVO> pmsSkuStockVOList = pmsSkuStockList.stream().map(pmsSkuStock -> {
            PmsSkuStockVO pmsSkuStockVO = new PmsSkuStockVO();
            BeanUtils.copyProperties(pmsSkuStock, pmsSkuStockVO);
            return pmsSkuStockVO;
        }).toList();
        pmsProductVO.setSkuStatusList(pmsSkuStockVOList);
        return pmsProductVO;
    }

    /**
     * 修改商品
     * @param id
     * @param pmsProductDTO
     */
    @Override
    public void updateProduct(Long id, PmsProductDTO pmsProductDTO) {
        //1、获取商品属性
        PmsProduct pmsProduct = new PmsProduct();
        BeanUtils.copyProperties(pmsProductDTO, pmsProduct);
        pmsProduct.setId(id);
        pmsProductMapper.updateById(pmsProduct);
        //2、获取商品SKU
        List<PmsSkuStockDTO> pmsSkuStockList = pmsProductDTO.getSkuStockList();
        if(pmsSkuStockList != null && !pmsSkuStockList.isEmpty())
        {
            // 删除该商品下所有旧的SKU
            pmsSkuStockMapper.delete(
                    new LambdaQueryWrapper<PmsSkuStock>().eq(PmsSkuStock::getProductId, id)
            );

            for (PmsSkuStockDTO pmsSkuStockDTO : pmsSkuStockList) {
                PmsSkuStock pmsSkuStock = new PmsSkuStock();
                BeanUtils.copyProperties(pmsSkuStockDTO, pmsSkuStock);
                pmsSkuStock.setProductId(id);
                //插入
                pmsSkuStockMapper.insert(pmsSkuStock);

            }
        } else {
            // 如果前端没有传SKU列表，则删除所有旧SKU
            pmsSkuStockMapper.delete(
                    new LambdaQueryWrapper<PmsSkuStock>().eq(PmsSkuStock::getProductId, id)
            );
        }
        //删除缓存
        deleteBrandCache(id);
    }

    /**
     * 更新商品上架状态
     * @param ids
     * @param publishStatus
     */
    @Override
    public void updatePublishStatus(List<Long> ids, Integer publishStatus) {
        pmsProductMapper.updatePublishStatus(ids,publishStatus);
        //删除缓存
        ids.forEach(this::deleteBrandCache);
    }

    /**
     * 批量修改商品删除状态
     * @param ids
     * @param deleteStatus
     */
    @Override
    public void updateDeleteStatus(List<Long> ids, Integer deleteStatus) {
        pmsProductMapper.updateDeleteStatus(ids,deleteStatus);
        //删除缓存
        ids.forEach(this::deleteBrandCache);
    }
}
