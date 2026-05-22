package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.PmsBrand;
import com.wsh.hpu.pojo.entity.PmsProduct;
import com.wsh.hpu.pojo.vo.PmsBrandVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PmsBrandMapper extends BaseMapper<PmsBrand> {
    /**
     * 查询所有品牌
     */
    @Select("select * from pms_brand order by sort")
    List<PmsBrandVO> selectList();

    /**
     * 根据品牌详情
     */
    @Select("select * from pms_brand where id = #{id}")
    PmsBrandVO getBrandById(Long id);

    /**
     * 修改品牌显示状态
     */
    void updateShowStatus(List<Long> ids, Integer showStatus);
}
