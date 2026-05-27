package com.wsh.hpu.portal.service.Impl;

import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.portal.mapper.OmsCartItemMapper;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.service.OmsCartItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OmsCartItemServiceImpl implements OmsCartItemService {


    @Autowired
    private OmsCartItemMapper omsCartItemMapper;
    @Autowired
    private PmsPortalProductMapper pmsPortalProductMapper;
    /**
     * 添加购物车
     * @param omsCartItemDTO
     */
    @Override
    public void addCart(OmsCartItemDTO omsCartItemDTO) {
        int quantity = omsCartItemDTO.getQuantity() == null ? 1 : omsCartItemDTO.getQuantity();

        PmsProduct pmsProduct = pmsPortalProductMapper.selectById(omsCartItemDTO.getProductId());
        if(pmsProduct == null) {
            throw new RuntimeException("商品不存在");
        }
        OmsCartItem omsCartItem = new OmsCartItem();
        omsCartItem.setProductId(pmsProduct.getId());
        omsCartItem.setMemberId(BaseContext.getCurrentId());
        omsCartItem.setProductName(pmsProduct.getName());
        omsCartItem.setProductPic(pmsProduct.getPic());
        omsCartItem.setPrice(pmsProduct.getPrice());
        omsCartItem.setQuantity(quantity);

        omsCartItemMapper.insert(omsCartItem);
    }
}
