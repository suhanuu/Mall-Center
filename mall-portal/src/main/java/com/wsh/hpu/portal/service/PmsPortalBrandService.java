package com.wsh.hpu.portal.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.user.PmsRecommendBrandPageDTO;

public interface PmsPortalBrandService {
    /**
     * 推荐品牌列表
     * @param pmsRecommendBrandPageDTO
     * @return
     */
    PageResult recommendList(PmsRecommendBrandPageDTO pmsRecommendBrandPageDTO);
}
