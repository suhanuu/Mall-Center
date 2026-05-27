package com.wsh.hpu.portal.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.user.PmsRecommendBrandPageDTO;
import com.wsh.hpu.pojo.entity.admin.PmsBrand;

public interface PmsPortalBrandService {
    /**
     * 推荐品牌列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    PageResult recommendList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO);

    /**
     * 品牌详情
     * @param brandId
     * @return
     */
    PmsBrand detail(Long brandId);

    /**
     * 品牌商品列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    PageResult productList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO);
}
