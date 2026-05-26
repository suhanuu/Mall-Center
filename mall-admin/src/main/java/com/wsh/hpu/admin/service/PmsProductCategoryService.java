package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductCategoryPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductCategoryVO;
import jakarta.validation.Valid;

import java.util.List;

public interface PmsProductCategoryService {
    /**
     * 获取商品分类列表
     * @param parentId
     * @param pmsProductCategoryPageDTO
     * @return
     */
    PageResult list(Long parentId, PmsProductCategoryPageDTO pmsProductCategoryPageDTO);

    /**
     * 获取商品分类列表包含子分类
     * @return
     */
    List<PmsProductCategoryVO> listWithChildren();

    /**
     * 获取分类详情
     * @param id
     * @return
     */
    PmsProductCategoryVO get(Long id);

    /**
     * 添加分类
     * @param pmsProductCategoryDTO
     */
    void create(PmsProductCategoryDTO pmsProductCategoryDTO);

    /**
     * 修改分类
     * @param id
     * @param pmsProductCategoryDTO
     */
    void update(Long id, @Valid PmsProductCategoryDTO pmsProductCategoryDTO);

    /**
     * 删除分类
     * @param id
     */
    void delete(Long id);

    /**
     * 修改显示状态
     * @param ids
     * @param showStatus
     */
    void updateShowStatus(List<Long> ids, Integer showStatus);

    /**
     * 批量修改导航栏显示状态
     * @param ids
     * @param navStatus
     */
    void updateNavStatus(List<Long> ids, Integer navStatus);
}
