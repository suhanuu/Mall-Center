package com.wsh.hpu.admin.service.Impl;

import com.wsh.hpu.admin.mapper.PmsBrandMapper;
import com.wsh.hpu.admin.service.PmsBrandService;
import com.wsh.hpu.pojo.entity.PmsProduct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PmsBrandServiceImpl implements PmsBrandService {

    @Autowired
    private PmsBrandMapper pmsBrandMapper;
    /**
     * 获取所有品牌
     */
    @Override
    public List<PmsProduct> listAll() {
        return pmsBrandMapper.selectList();
    }
}
