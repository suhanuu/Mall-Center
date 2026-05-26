package com.wsh.hpu.admin.service;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.pojo.dto.admin.PmsBrandDTO;
import com.wsh.hpu.pojo.dto.admin.PmsBrandPageDTO;
import com.wsh.hpu.pojo.vo.admin.PmsBrandVO;

import java.util.List;

public interface PmsBrandService {
    /**
     * 获取所有品牌列表
     */
    List<PmsBrandVO> listAll();

    /**
     * 分页获取品牌列表
     * @param pmsBrandPageDTO
     * @return
     */
    PageResult brandPage(PmsBrandPageDTO pmsBrandPageDTO);

    /**
     * 获取品牌详情
     * @param id
     * @return
     */
    PmsBrandVO getBrandById(Long id);

    /**
     * 创建品牌
     * @param pmsBrandDTO
     */
    void createBrand(PmsBrandDTO pmsBrandDTO);

    /**
     * 修改品牌
     * @param id
     * @param pmsBrandDTO
     */
    void updateBrand(Long id, PmsBrandDTO pmsBrandDTO);

    /**
     * 删除品牌
     * @param id
     */
    void deleteBrand(Long id);

    /**
     * 批量修改品牌显示状态
     * @param ids
     * @param showStatus
     */
    void updateShowStatus(List<Long> ids, Integer showStatus);
}
