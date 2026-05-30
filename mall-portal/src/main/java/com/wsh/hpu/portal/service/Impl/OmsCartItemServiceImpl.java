package com.wsh.hpu.portal.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.portal.mapper.OmsCartItemMapper;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.service.OmsCartItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
            throw new BaseException(MessageConstant.CART_ITEM_NOT_FOUND);
        }
        //查询购物车商品（按productId和productSkuId匹配）
        OmsCartItem existOmsCartItem = omsCartItemMapper.selectOne(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getProductId, omsCartItemDTO.getProductId())
                .eq(OmsCartItem::getProductSkuId, omsCartItemDTO.getProductSkuId()));
        //存在，则是数量加一
        if(existOmsCartItem != null){
            existOmsCartItem.setQuantity(existOmsCartItem.getQuantity() + quantity);
            omsCartItemMapper.updateById(existOmsCartItem);
        }else {
            //不存在，则添加
            OmsCartItem omsCartItem = new OmsCartItem();
            omsCartItem.setProductId(pmsProduct.getId());
            omsCartItem.setProductSkuId(omsCartItemDTO.getProductSkuId());
            omsCartItem.setMemberId(BaseContext.getCurrentId());
            omsCartItem.setProductName(pmsProduct.getName());
            omsCartItem.setProductPic(pmsProduct.getPic());
            omsCartItem.setPrice(pmsProduct.getPrice());
            omsCartItem.setQuantity(quantity);
            omsCartItemMapper.insert(omsCartItem);
        }
    }

    /**
     * 获取购物车列表
     * @return
     */

    @Override
    public List<OmsCartItem> list() {
        Long userid = BaseContext.getCurrentId();
        List<OmsCartItem> omsCartItems = omsCartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
        if(omsCartItems == null && omsCartItems.isEmpty())
        {
            throw new BaseException(MessageConstant.CART_IS_EMPTY_FRIENDLY);
        }
        return omsCartItems;
    }

    /**
     * 修改购物车数量
     * @param id
     * @param quantity
     */
    @Override
    public void updateQuantity(Long id, Integer quantity) {
        OmsCartItem omsCartItem = omsCartItemMapper.selectById(id);
        if (omsCartItem == null)
        {
            throw new BaseException(MessageConstant.CART_ITEM_NOT_FOUND);
        }
        omsCartItem.setQuantity(quantity);
        omsCartItemMapper.updateById(omsCartItem);
    }

    /**
     * 批量删除购物车
     * @param ids
     */
    @Override
    public void delete(List<Long> ids) {
        // 批量删除购物车
        omsCartItemMapper.deleteBatchIds(ids);
    }

    /**
     * 清空购物车
     */
    @Override
    public void deleteAll() {
        Long userid = BaseContext.getCurrentId();
        List<OmsCartItem> omsCartItems = omsCartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
        if(omsCartItems == null || omsCartItems.isEmpty())
        {
            throw new BaseException(MessageConstant.CART_IS_EMPTY);
        }
        omsCartItemMapper.delete(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
    }
}
