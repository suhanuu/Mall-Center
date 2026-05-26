package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.entity.admin.OmsCompanyAddress;
import com.wsh.hpu.pojo.vo.admin.OmsCompanyAddressVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OmsCompanyAddressMapper extends BaseMapper<OmsCompanyAddress>{
    /**
     * 获取公司收发货地址列表
     * @return
     */
    @Select("select * from oms_company_address")
    List<OmsCompanyAddressVO> getCompanyAddressList();
}
