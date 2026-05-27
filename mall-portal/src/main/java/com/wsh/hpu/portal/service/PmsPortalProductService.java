package com.wsh.hpu.portal.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import com.wsh.hpu.pojo.vo.user.PmsProductVO;

import java.util.List;

public interface PmsPortalProductService {
    /**
     * 商品搜索
     * @param pmsProductPageDTO
     * @return
     */
    PageResult search(PmsProductPageDTO pmsProductPageDTO);

    /**
     * 商品详情
     * @param id
     * @return
     */
    PmsProductVO detail(Long id);

    /**
     * 获取分类及其子分类
     * @return
     */
    List<PmsProductCategoryVO> listWithChildren();
}
