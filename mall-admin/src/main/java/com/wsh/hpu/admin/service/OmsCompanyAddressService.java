package com.wsh.hpu.admin.service;

import com.wsh.hpu.pojo.vo.admin.OmsCompanyAddressVO;

import java.util.List;

public interface OmsCompanyAddressService {
    /**
     * 获取公司收发货地址列表
     * @return
     */
    List<OmsCompanyAddressVO> getCompanyAddressList();
}
