package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.entity.PmsProduct;

import java.util.List;

public interface PmsBrandService {
    /**
     * 获取所有品牌列表
     */
    List<PmsProduct> listAll();
}
