package com.wsh.hpu.portal.service;

import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;

public interface OmsCartItemService {
    /**
     * 添加购物车
     * @param omsCartItemDTO
     */
    void addCart(OmsCartItemDTO omsCartItemDTO);
}
