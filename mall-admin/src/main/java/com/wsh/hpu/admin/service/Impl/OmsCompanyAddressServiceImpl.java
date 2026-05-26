package com.wsh.hpu.admin.service.Impl;

import com.wsh.hpu.admin.mapper.OmsCompanyAddressMapper;
import com.wsh.hpu.admin.service.OmsCompanyAddressService;
import com.wsh.hpu.pojo.vo.admin.OmsCompanyAddressVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OmsCompanyAddressServiceImpl implements OmsCompanyAddressService {

    @Autowired
    private OmsCompanyAddressMapper omsCompanyAddressMapper;

    /**
     * 获取所有公司发货地址
     * @return
     */
    @Override
    public List<OmsCompanyAddressVO> getCompanyAddressList() {

        return omsCompanyAddressMapper.getCompanyAddressList();
    }
}
