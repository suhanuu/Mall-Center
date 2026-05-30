package com.wsh.hpu.portal.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;

import com.wsh.hpu.pojo.dto.user.PmsRecommendBrandPageDTO;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.portal.mapper.PmsPortalBrandMapper;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.service.PmsPortalBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PmsPortalBrandServiceImpl implements PmsPortalBrandService {

    @Autowired
    private PmsPortalBrandMapper pmsPortalBrandMapper;
    @Autowired
    private PmsPortalProductMapper pmsPortalProductMapper;
    /**
     * 推荐品牌列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    @Override
    public PageResult recommendList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO) {
        // 分页参数
        int pageNum = pmsRecommendBrandPageDTO.getPageNum() != null ? pmsRecommendBrandPageDTO.getPageNum() : 1;
        int pageSize = pmsRecommendBrandPageDTO.getPageSize() != null ? pmsRecommendBrandPageDTO.getPageSize() : 10;
        Page<PmsBrand> page = new Page<>(pageNum, pageSize);
        // 查询推荐品牌列表
        IPage<PmsBrand> pageResult = pmsPortalBrandMapper.selectPage(page, new LambdaQueryWrapper<PmsBrand>()
                .eq(PmsBrand::getShowStatus, 1)
                .orderByAsc(PmsBrand::getSort));
        return new PageResult(pageResult.getRecords(), pageResult.getTotal());
    }

    /**
     * 获取品牌详情
     * @param brandId
     * @return
     */
    @Override
    public PmsBrand detail(Long brandId) {
        PmsBrand pmsBrand = pmsPortalBrandMapper.selectById(brandId);
        if(pmsBrand == null)
        {
            throw new BaseException(MessageConstant.BRAND_NOT_FOUND);
        }
        return pmsBrand;
    }

    /**
     * 商品列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    @Override
    public PageResult productList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO) {
        // 分页参数
        int pageNum = pmsRecommendBrandPageDTO.getPageNum() != null ? pmsRecommendBrandPageDTO.getPageNum() : 1;
        int pageSize = pmsRecommendBrandPageDTO.getPageSize() != null ? pmsRecommendBrandPageDTO.getPageSize() : 10;
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        // 获取商品列表
        LambdaQueryWrapper<PmsProduct> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PmsProduct::getBrandId, pmsRecommendBrandPageDTO.getBrandId());
        IPage<PmsProduct> pageResult = pmsPortalProductMapper.selectPage(page, queryWrapper);

        return new PageResult(pageResult.getRecords(), pageResult.getTotal());
    }


}
