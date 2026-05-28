package com.wsh.hpu.portal.service;

import com.wsh.hpu.pojo.dto.user.UmsMemberReceiveAddressDTO;
import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;

import java.util.List;

public interface UmsMemberReceiveAddressService {

    /**
     * 添加收货地址
     * @param addressDTO
     */
    void add(UmsMemberReceiveAddressDTO addressDTO);

    /**
     * 获取当前会员的所有收货地址列表
     * @return
     */
    List<UmsMemberReceiveAddress> list();

    /**
     * 获取地址详情
     * @param id
     * @return
     */
    UmsMemberReceiveAddress getAddress(Long id);

    /**
     * 修改地址
     * @param id
     * @param addressDTO
     */
    void update(Long id, UmsMemberReceiveAddressDTO addressDTO);

    /**
     * 删除地址
     * @param id
     */
    void delete(Long id);

    /**
     * 设置为默认地址
     * @param id
     */
    void setDefault(Long id);
}
