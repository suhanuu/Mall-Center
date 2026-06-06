package com.wsh.hpu.portal.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.security.util.SecurityUtils;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.pojo.dto.user.OmsCartItemDTO;
import com.wsh.hpu.pojo.entity.admin.PmsProduct;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.portal.mapper.OmsCartItemMapper;
import com.wsh.hpu.portal.mapper.PmsPortalProductMapper;
import com.wsh.hpu.portal.service.OmsCartItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OmsCartItemServiceImpl implements OmsCartItemService {

    private static final String CART_KEY_PREFIX = "cart:user:";  // Redis key前缀


    @Autowired
    private OmsCartItemMapper omsCartItemMapper;
    @Autowired
    private PmsPortalProductMapper pmsPortalProductMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 获取当前用户的购物车 Redis key
    private String cartKey() {
        return CART_KEY_PREFIX + SecurityUtils.getCurrentUserId();
    }

    /**
     * 添加购物车
     * @param omsCartItemDTO
     */
    @Override
    public void addCart(OmsCartItemDTO omsCartItemDTO) {
        int quantity = omsCartItemDTO.getQuantity() == null ? 1 : omsCartItemDTO.getQuantity();

        Long productId = omsCartItemDTO.getProductId();
        Long skuId = omsCartItemDTO.getProductSkuId();

        // 查询商品是否存在
        PmsProduct pmsProduct = pmsPortalProductMapper.selectById(omsCartItemDTO.getProductId());
        if(pmsProduct == null) {
            throw new BaseException(MessageConstant.CART_ITEM_NOT_FOUND);
        }

        String cartKey = cartKey();
        String field = productId + ":" +(skuId != null ? skuId : "0");
        // 判断Redis中是否有该商品，有则更新数量，无则新增
        Object cachedObj = stringRedisTemplate.opsForHash().get(cartKey, field);
        if(cachedObj != null){
            String cached = cachedObj.toString();
            OmsCartItem existItem = JSONUtil.toBean(cached, OmsCartItem.class);
            existItem.setQuantity(existItem.getQuantity() + quantity);
            // 更新Redis
            stringRedisTemplate.opsForHash().put(cartKey, field, JSONUtil.toJsonStr(existItem));
            //同步数据库
            omsCartItemMapper.updateById(existItem);
        }else {
            //不存在，新增
            OmsCartItem omsCartItem = new OmsCartItem();
            omsCartItem.setProductId(pmsProduct.getId());
            omsCartItem.setProductSkuId(omsCartItemDTO.getProductSkuId());
            omsCartItem.setMemberId(SecurityUtils.getCurrentUserId());
            omsCartItem.setProductName(pmsProduct.getName());
            omsCartItem.setProductPic(pmsProduct.getPic());
            omsCartItem.setPrice(pmsProduct.getPrice());
            omsCartItem.setQuantity(quantity);
            //// 先写 MySQL（获取自增 ID）
            omsCartItemMapper.insert(omsCartItem);
            //写入Redis
            stringRedisTemplate.opsForHash().put(cartKey, field, JSONUtil.toJsonStr(omsCartItem));
        }
    }

    /**
     * 获取购物车列表
     * @return
     */

    @Override
    public List<OmsCartItem> list() {
        String cartKey = cartKey();

        //1、从redis中取回数据
        Map<Object, Object> cartMap = stringRedisTemplate.opsForHash().entries(cartKey);
        //2、是否命中
        if(cartMap != null && !cartMap.isEmpty()){
            return cartMap.values().stream()
                    .map(v -> JSONUtil.toBean(v.toString(), OmsCartItem.class))
                    .collect(Collectors.toList());

        }
        //3、没有命中 获取数据库数据
        Long userid = SecurityUtils.getCurrentUserId();
        List<OmsCartItem> omsCartItems = omsCartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
        if(omsCartItems == null || omsCartItems.isEmpty())
        {
            throw new BaseException(MessageConstant.CART_IS_EMPTY_FRIENDLY);
        }
        //4、写入Redis
        for (OmsCartItem omsCartItem : omsCartItems) {
            //写入Redis
            stringRedisTemplate.opsForHash().put(cartKey, omsCartItem.getProductId() + ":" +
                    (omsCartItem.getProductSkuId() != null ? omsCartItem.getProductSkuId() : "0"), JSONUtil.toJsonStr(omsCartItem));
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
        String cartKey = cartKey();
        String field = omsCartItem.getProductId() + ":" + (omsCartItem.getProductSkuId() != null ? omsCartItem.getProductSkuId() : "0");
        stringRedisTemplate.opsForHash().put(cartKey, field, JSONUtil.toJsonStr(omsCartItem));
    }

    /**
     * 批量删除购物车
     * @param ids
     */
    @Override
    public void delete(List<Long> ids) {
      //  从 MySQL 查出要删的商品信息（需要 productId 和 skuId 来构fieldKey
        List<OmsCartItem> items = omsCartItemMapper.selectBatchIds(ids);

        // 批量删除购物车
        omsCartItemMapper.deleteBatchIds(ids);

        // 批量删除 Redis
        String cartKey = cartKey();
        for (OmsCartItem item : items) {
            stringRedisTemplate.opsForHash().delete(cartKey, item.getProductId() + ":" +
                    (item.getProductSkuId() != null ? item.getProductSkuId() : "0"));
        }
    }

    /**
     * 清空购物车
     */
    @Override
    public void deleteAll() {
        Long userid = SecurityUtils.getCurrentUserId();
        List<OmsCartItem> omsCartItems = omsCartItemMapper.selectList(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
        if(omsCartItems == null || omsCartItems.isEmpty())
        {
            throw new BaseException(MessageConstant.CART_IS_EMPTY);
        }
        omsCartItemMapper.delete(new LambdaQueryWrapper<OmsCartItem>().eq(OmsCartItem::getMemberId, userid));
        // 清空 Redis
        stringRedisTemplate.delete(cartKey());
    }
}
