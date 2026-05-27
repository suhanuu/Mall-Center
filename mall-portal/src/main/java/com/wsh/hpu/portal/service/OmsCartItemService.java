package com.wsh.hpu.portal.service;

import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;

import java.util.List;

public interface OmsCartItemService {
    /**
     * 添加购物车
     * @param omsCartItemDTO
     */
    void addCart(OmsCartItemDTO omsCartItemDTO);

    /**
     * 获取购物车列表
     * @return
     */
    List<OmsCartItem> list();

    /**
     * 修改购物车数量
     * @param id
     * @param quantity
     */
    void updateQuantity(Long id, Integer quantity);

    /**
     * 批量删除购物车
     * @param ids
     */
    void delete(List<Long> ids);

    /**
     * 清空购物车
     */
    void deleteAll();
}
