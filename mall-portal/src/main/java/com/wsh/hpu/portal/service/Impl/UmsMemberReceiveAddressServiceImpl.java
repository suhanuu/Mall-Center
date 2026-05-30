package com.wsh.hpu.portal.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.user.UmsMemberReceiveAddressDTO;
import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;
import com.wsh.hpu.portal.mapper.UmsMemberReceiveAddressMapper;
import com.wsh.hpu.portal.service.UmsMemberReceiveAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UmsMemberReceiveAddressServiceImpl implements UmsMemberReceiveAddressService {

    @Autowired
    private UmsMemberReceiveAddressMapper addressMapper;

    /**
     * 添加收货地址
     * @param addressDTO
     */
    @Override
    public void add(UmsMemberReceiveAddressDTO addressDTO) {
        Long memberId = BaseContext.getCurrentId();
        
        LambdaQueryWrapper<UmsMemberReceiveAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        Long count = addressMapper.selectCount(queryWrapper);
        
        UmsMemberReceiveAddress address = new UmsMemberReceiveAddress();
        BeanUtils.copyProperties(addressDTO, address);
        address.setMemberId(memberId);
        
        if(count == 0){
            address.setDefaultStatus(1);
        } else {
            address.setDefaultStatus(0);
        }
        
        addressMapper.insert(address);
    }

    /**
     * 获取当前会员的所有收货地址列表
     * @return
     */
    @Override
    public List<UmsMemberReceiveAddress> list() {
        Long memberId = BaseContext.getCurrentId();
        
        LambdaQueryWrapper<UmsMemberReceiveAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        queryWrapper.orderByDesc(UmsMemberReceiveAddress::getDefaultStatus);
        
        return addressMapper.selectList(queryWrapper);
    }

    /**
     * 获取地址详情
     * @param id
     * @return
     */
    @Override
    public UmsMemberReceiveAddress getAddress(Long id) {
        Long memberId = BaseContext.getCurrentId();
        
        UmsMemberReceiveAddress address = addressMapper.selectById(id);
        if(address == null){
            throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
        }
        
        if(!address.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ADDRESS_NO_VIEW_PERMISSION);
        }
        
        return address;
    }

    /**
     * 修改地址
     * @param id
     * @param addressDTO
     */
    @Override
    public void update(Long id, UmsMemberReceiveAddressDTO addressDTO) {
        Long memberId = BaseContext.getCurrentId();
        
        UmsMemberReceiveAddress address = addressMapper.selectById(id);
        if(address == null){
            throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
        }
        
        if(!address.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ADDRESS_NO_EDIT_PERMISSION);
        }
        
        UmsMemberReceiveAddress updateAddress = new UmsMemberReceiveAddress();
        BeanUtils.copyProperties(addressDTO, updateAddress);
        updateAddress.setId(id);
        
        addressMapper.updateById(updateAddress);
    }

    /**
     * 删除地址
     * @param id
     */
    @Override
    public void delete(Long id) {
        Long memberId = BaseContext.getCurrentId();
        
        UmsMemberReceiveAddress address = addressMapper.selectById(id);
        if(address == null){
            throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
        }
        
        if(!address.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ADDRESS_NO_DELETE_PERMISSION);
        }
        
        addressMapper.deleteById(id);
    }

    /**
     * 设置为默认地址
     * @param id
     */
    @Transactional
    @Override
    public void setDefault(Long id) {
        Long memberId = BaseContext.getCurrentId();
        
        UmsMemberReceiveAddress address = addressMapper.selectById(id);
        if(address == null){
            throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
        }
        
        if(!address.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ADDRESS_NO_PERMISSION);
        }
        
        LambdaUpdateWrapper<UmsMemberReceiveAddress> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        updateWrapper.set(UmsMemberReceiveAddress::getDefaultStatus, 0);
        addressMapper.update(null, updateWrapper);
        
        address.setDefaultStatus(1);
        addressMapper.updateById(address);
    }
}
