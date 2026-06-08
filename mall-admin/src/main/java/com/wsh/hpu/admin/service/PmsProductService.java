package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.PmsProductDTO;
import com.wsh.hpu.pojo.dto.admin.PmsProductPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsProductVO;

import java.util.List;

public interface PmsProductService {
    /**
     * 创建商品
     * @param pmsProductDTO
     */
    void createProduct(PmsProductDTO pmsProductDTO);

    /**
     * 分页查询商品
     * @param pmsProductPageDTO
     * @return
     */
    PageResult list(PmsProductPageDTO pmsProductPageDTO);

    /**
     * 获取商品编辑信息
     * @param id
     * @return
     */
    PmsProductVO getInfo(Long id);

    /**
     * 修改商品
     * @param id
     * @param pmsProductDTO
     */
    void updateProduct(Long id, PmsProductDTO pmsProductDTO);

    /**
     * 修改商品上架状态
     * @param ids
     * @param publishStatus
     */
    void updatePublishStatus(List<Long> ids, Integer publishStatus);

    /**
     * 修改商品删除状态
     * @param ids
     * @param deleteStatus
     */
    void updateDeleteStatus(List<Long> ids, Integer deleteStatus);

    /**
     * 重建ES索引
     * @return
     */
    int rebuildEs();
}
