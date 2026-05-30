package com.wsh.hpu.portal.service.Impl;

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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PmsPortalProductServiceImpl implements PmsPortalProductService {

    @Autowired
    private PmsPortalProductMapper pmsPortalProductMapper;
    @Autowired
    private PmsPortalBrandMapper pmsPortalBrandMapper;
    @Autowired
    private PmsSkuStockMapper pmsSkuStockMapper;
    @Autowired
    private PmsProductCategoryMapper pmsProductCategoryMapper;

    /**
     *  前台商品搜索
     * @param pmsProductPageDTO
     * @return
     */
    @Override
    public PageResult search(PmsProductPageDTO pmsProductPageDTO) {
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

        return new PageResult(pmsProductVOList, pageResult.getTotal());
    }

    /**
     * 商品详情
     * @param id
     * @return
     */
    @Override
    public PmsProductVO detail(Long id) {
        //查询商品信息
        PmsProduct pmsProduct = pmsPortalProductMapper.selectById(id);
        if(pmsProduct == null) {
            throw new BaseException(MessageConstant.PRODUCT_NOT_FOUND);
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
        return pmsProductVO;
    }

    /**
     * 查询所有商品分类
     * @return
     */
    @Override
    public List<PmsProductCategoryVO> listWithChildren() {
        //1、查询所有一级分类
        LambdaQueryWrapper<PmsProductCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PmsProductCategory::getParentId, 0);
        List<PmsProductCategory> pmsProductCategoryList = pmsProductCategoryMapper.selectList(queryWrapper);
        //2、查询所有二级分类
        return pmsProductCategoryList.stream()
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
    }
}