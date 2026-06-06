package com.wsh.hpu.portal.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.security.util.SecurityUtils;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.user.UmsMemberReceiveAddressDTO;
import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;
import com.wsh.hpu.portal.mapper.UmsMemberReceiveAddressMapper;
import com.wsh.hpu.portal.service.UmsMemberReceiveAddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UmsMemberReceiveAddressServiceImpl implements UmsMemberReceiveAddressService {


    private static final String ADDRESS_KEY_PREFIX = "cache:address:user:";
    @Autowired
    private UmsMemberReceiveAddressMapper addressMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 获取地址缓存的key
    private String addressKey() {
        return ADDRESS_KEY_PREFIX + SecurityUtils.getCurrentUserId();
    }

    /** 删除用户地址缓存 */
    private void evictCache() {
        stringRedisTemplate.delete(addressKey());
    }

    /** 删除缓存中的单个地址 */
    private void evictCacheField(Long addressId) {
        stringRedisTemplate.opsForHash().delete(addressKey(),
                String.valueOf(addressId));
    }

    /**
     * 添加收货地址
     * @param addressDTO
     */
    @Override
    public void add(UmsMemberReceiveAddressDTO addressDTO) {
        Long memberId = SecurityUtils.getCurrentUserId();
        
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
        //添加缓存
        stringRedisTemplate.opsForHash().put(addressKey(),
                String.valueOf(address.getId()), JSONUtil.toJsonStr(address));
    }


    /**
     * 获取当前会员的所有收货地址列表
     * @return
     */
    @Override
    public List<UmsMemberReceiveAddress> list() {
        String key = addressKey();
        //查redis
        Map<Object, Object> cached = stringRedisTemplate.opsForHash().entries(key);
        if(cached != null && !cached.isEmpty()){
            return cached.values().stream().map(item -> JSONUtil.toBean(item.toString(),
                    UmsMemberReceiveAddress.class)).sorted(
                            Comparator.comparing(UmsMemberReceiveAddress::getDefaultStatus).reversed()
            ).collect(Collectors.toList());
        }

        Long memberId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<UmsMemberReceiveAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        queryWrapper.orderByDesc(UmsMemberReceiveAddress::getDefaultStatus);

        List<UmsMemberReceiveAddress> addressList = addressMapper.selectList(queryWrapper);

        //写入redis缓存
        if (addressList != null && !addressList.isEmpty()) {
            for (UmsMemberReceiveAddress addr : addressList) {
                stringRedisTemplate.opsForHash().put(key,
                        String.valueOf(addr.getId()), JSONUtil.toJsonStr(addr));
            }
        }
        return addressList;

    }

    /**
     * 获取地址详情
     * @param id
     * @return
     */
    @Override
    public UmsMemberReceiveAddress getAddress(Long id) {
        Long memberId = SecurityUtils.getCurrentUserId();
        //查redis
        Object cached = stringRedisTemplate.opsForHash().get(addressKey(),
                String.valueOf(id));
        //缓存命中
        if (cached != null){
            UmsMemberReceiveAddress address = JSONUtil.toBean(cached.toString(), UmsMemberReceiveAddress.class);
            if(!address.getMemberId().equals(memberId))
            {
                throw new BaseException(MessageConstant.ADDRESS_NO_VIEW_PERMISSION);
            }
            return address;
        }
        //缓存未命中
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
        Long memberId = SecurityUtils.getCurrentUserId();
        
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
        // 更新 Redis（覆盖该 field）
        stringRedisTemplate.opsForHash().put(addressKey(),
                String.valueOf(id), JSONUtil.toJsonStr(updateAddress));
    }

    /**
     * 删除地址
     * @param id
     */
    @Override
    public void delete(Long id) {
        Long memberId = SecurityUtils.getCurrentUserId();
        
        UmsMemberReceiveAddress address = addressMapper.selectById(id);
        if(address == null){
            throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
        }
        
        if(!address.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ADDRESS_NO_DELETE_PERMISSION);
        }
        
        addressMapper.deleteById(id);
        // 删除 Redis 中的单个 field
        evictCacheField(id);
    }

    /**
     * 设置为默认地址
     * @param id
     */
    @Transactional
    @Override
    public void setDefault(Long id) {
        Long memberId = SecurityUtils.getCurrentUserId();
        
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

        // 直接删缓存 → 重新加载（避免更新所有 field 的 defaultStatus）
        evictCache();
    }
}
