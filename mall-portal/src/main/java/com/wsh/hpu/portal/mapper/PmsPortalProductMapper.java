package com.wsh.hpu.portal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PmsPortalProductMapper extends BaseMapper<PmsProduct> {
    @Select("SELECT id FROM pms_product WHERE delete_status = 0")
    List<Long> selectAllIds();
}
