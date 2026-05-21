package com.wsh.hpu.admin.mapper;

import com.wsh.hpu.pojo.entity.PmsProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PmsBrandMapper {
    /**
     * 查询所有品牌
     */
    @Select("select * from pms_product")
    List<PmsProduct> selectList();
}
