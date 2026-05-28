package com.wsh.hpu.portal.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.pojo.dto.user.GenerateOrderDTO;
import com.wsh.hpu.pojo.dto.user.OrderPageDTO;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import com.wsh.hpu.pojo.entity.admin.PmsSkuStock;
import com.wsh.hpu.pojo.entity.user.OmsCartItem;
import com.wsh.hpu.pojo.entity.user.Order;
import com.wsh.hpu.pojo.entity.user.UmsMemberReceiveAddress;
import com.wsh.hpu.pojo.entity.user.UserOrderDetail;
import com.wsh.hpu.pojo.vo.user.GenerOrderVO;
import com.wsh.hpu.pojo.vo.user.GetUserOrderDetainVO;
import com.wsh.hpu.pojo.vo.user.UserOrderDetailVO;
import com.wsh.hpu.portal.mapper.*;
import com.wsh.hpu.portal.service.OmsPortalOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OmsPortalOrderServiceImpl implements OmsPortalOrderService {

    @Autowired
    private OmsCartItemMapper omsCartItemMapper;
    @Autowired
    private UmsMemberReceiveAddressMapper umsMemberReceiveAddressMapper;
    @Autowired
    private OmsPortalOrderMapper omsPortalOrderMapper;
    @Autowired
    private OmsOrderItemMapper omsOrderItemMapper;
    @Autowired
    private PmsSkuStockMapper pmsSkuStockMapper;


    /**
     * 生成确认订单信息
     * @return
     */
    @Override
    public UserOrderDetailVO generateConfirmOrder(List<Long> cartIds ) {
        //获取购物车信息
        List<OmsCartItem> cartItemList = omsCartItemMapper.selectBatchIds(cartIds);
        if(cartItemList == null || cartItemList.isEmpty())
        {
            throw new RuntimeException("购物车没有商品");
        }
        Integer totalAmount = 0;
        Integer payAmount = 0;
        List<UserOrderDetail> cartPromotionList = new ArrayList<>();
        for (OmsCartItem omsCartItem : cartItemList) {
            totalAmount += omsCartItem.getPrice().multiply(new BigDecimal(omsCartItem.getQuantity())).intValue();
            payAmount += omsCartItem.getPrice().multiply(new BigDecimal(omsCartItem.getQuantity())).intValue();
            UserOrderDetail userOrderDetail = new UserOrderDetail();
            BeanUtils.copyProperties(omsCartItem, userOrderDetail);
            cartPromotionList.add(userOrderDetail);
        }
       //获取收货地址
        Long memberId = BaseContext.getCurrentId();
        LambdaQueryWrapper<UmsMemberReceiveAddress> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        lambdaQueryWrapper.eq(UmsMemberReceiveAddress::getDefaultStatus, 1);
        UmsMemberReceiveAddress umsMemberReceiveAddress = umsMemberReceiveAddressMapper.selectOne(lambdaQueryWrapper);

        //封装返回
        UserOrderDetailVO userOrderDetailVO = UserOrderDetailVO.builder()
                .cartPromotionList(cartPromotionList)
                .umsMemberReceiveAddress(umsMemberReceiveAddress)
                .totalAmount(totalAmount)
                .payAmount(payAmount)
                .build();

        return userOrderDetailVO;
    }

    /**
     * 生成订单
     * @param generateOrderDTO
     * @return
     */
    //todo 添加订单
    @Override
    public GenerOrderVO generateOrder(GenerateOrderDTO generateOrderDTO) {
        //获取订单详情
        UserOrderDetailVO userOrderDetailVO = generateConfirmOrder(generateOrderDTO.getCartIds());
        //向订单表插入数据
        Long memberId = BaseContext.getCurrentId();
        OmsOrder omsOrder = new OmsOrder();
        omsOrder.setMemberId(memberId);
        String orderSn = String.valueOf(System.currentTimeMillis());
        omsOrder.setOrderSn(orderSn);//订单号
        omsOrder.setPayAmount(BigDecimal.valueOf(userOrderDetailVO.getPayAmount()));
        omsOrder.setTotalAmount(BigDecimal.valueOf(userOrderDetailVO.getTotalAmount()));
        omsOrder.setReceiverName(userOrderDetailVO.getUmsMemberReceiveAddress().getName());//收货人
        omsOrder.setReceiverPhone(userOrderDetailVO.getUmsMemberReceiveAddress().getPhoneNumber());//收货人电话
        omsOrder.setReceiverDetailAddress(userOrderDetailVO.getUmsMemberReceiveAddress().getDetailAddress());//收货地址
        omsOrder.setStatus(OmsOrder.Wait_Pay);//待付款
        omsOrder.setPayType(generateOrderDTO.getPayType());//支付方式
        omsPortalOrderMapper.insert(omsOrder);

        // 保存订单明细
        saveOrderItems(omsOrder.getId(), orderSn, generateOrderDTO.getCartIds());

        //返回数据
        Order order = new Order();
        order.setPayAmount(userOrderDetailVO.getPayAmount());
        order.setTotalAmount(userOrderDetailVO.getTotalAmount());
        order.setOrderSn(orderSn);
        order.setId(omsOrder.getId());
        order.setStatus(omsOrder.getStatus());
        order.setCreateTime(omsOrder.getCreateTime());

        return GenerOrderVO.builder()
                .Order(order)
                .build();
    }

    /**
     * 支付成功回调
     * @param id
     * @param payType
     */
    @Transactional
    @Override
    public void paySucess(Long id, Integer payType) {
        //1、查询订单
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(id);

        //2、todo 根据支付方式调用接口
        //3、更改订单状态
        if(omsOrder == null){
            throw new RuntimeException("订单不存在");
        }
        // 检查订单状态，防止重复支付
        if(!omsOrder.getStatus().equals(OmsOrder.Wait_Pay)){
            throw new RuntimeException("订单状态错误，不是待支付状态");
        }
        omsOrder.setStatus(OmsOrder.Wait_Delivery);//待发货
        omsOrder.setPaymentTime(LocalDateTime.now());//支付时间
        omsOrder.setModifyTime(LocalDateTime.now());//修改时间
        omsPortalOrderMapper.updateById(omsOrder);
        //4、删除购物车
        omsCartItemMapper.delete(new LambdaQueryWrapper<OmsCartItem>() .eq(OmsCartItem::getMemberId, BaseContext.getCurrentId()));
        //5、发送消息给WMS，进行库存扣减
        reduceStock(id);

    }

    /**
     * 获取订单详情
     * @param orderPageDTO
     * @return
     */
    @Override
    public PageResult list(OrderPageDTO orderPageDTO) {
        int pageNum = orderPageDTO.getPageNum() == null ? 1 : orderPageDTO.getPageNum();
        int pageSize = orderPageDTO.getPageSize() == null ? 10 : orderPageDTO.getPageSize();
        Page<OmsOrder> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<OmsOrder> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OmsOrder::getMemberId, BaseContext.getCurrentId());
        lambdaQueryWrapper.eq(OmsOrder::getStatus, orderPageDTO.getStatus());

        IPage<OmsOrder> omsOrderIPage = omsPortalOrderMapper.selectPage(page, lambdaQueryWrapper);
        return new PageResult(omsOrderIPage.getRecords(), omsOrderIPage.getTotal());
    }

    /**
     * 获取订单详情
     * @param orderId
     * @return
     */
    @Override
    public GetUserOrderDetainVO detail(Long orderId) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new RuntimeException("订单不存在");
        }
        LambdaQueryWrapper<OmsOrderItem> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OmsOrderItem::getOrderId, orderId);

        List<OmsOrderItem> omsOrderItemList = omsOrderItemMapper.selectList(lambdaQueryWrapper);
        GetUserOrderDetainVO getUserOrderDetainVO = GetUserOrderDetainVO.builder()
                .omsOrder(omsOrder)
                .orderItemList(omsOrderItemList)
                .build();
        return getUserOrderDetainVO;
    }

    /**
     * 取消订单
     * @param orderId
     */
    @Override
    public void cancelUserOrder(Long orderId) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new RuntimeException("订单不存在");
        }
        Long memberId = BaseContext.getCurrentId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new RuntimeException("无权操作此订单");
        }

        Integer status = omsOrder.getStatus();
        //待付款状态
        if(status.equals(OmsOrder.Wait_Pay)){
            omsOrder.setStatus(OmsOrder.Already_Close);
            omsOrder.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(omsOrder);
        }
        //待发货状态
        else if(status.equals(OmsOrder.Wait_Delivery)){
            restoreStock(orderId);

            omsOrder.setStatus(OmsOrder.Already_Close);
            omsOrder.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(omsOrder);

            // TODO: 调用退款接口，根据支付方式原路退回
        }
        else{
            throw new RuntimeException("订单状态不允许取消");
        }
    }

    /**
     * 确认收货
     * @param orderId
     */
    @Override
    public void confirmReceiveOrder(Long orderId) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new RuntimeException("订单不存在");
        }
        Long memberId = BaseContext.getCurrentId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new RuntimeException("无权操作此订单");
        }
        if(!omsOrder.getStatus().equals(OmsOrder.Already_Delivery)){
            throw new RuntimeException("订单状态错误，不是已送达状态");
        }
        omsOrder.setStatus(OmsOrder.Already_Finish);
        omsOrder.setModifyTime(LocalDateTime.now());
        omsPortalOrderMapper.updateById(omsOrder);

    }

    /**
     * 删除订单
     * @param orderId
     */
    @Override
    public void deleteOrder(Long orderId) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new RuntimeException("订单不存在");
        }
        Long memberId = BaseContext.getCurrentId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new RuntimeException("无权操作此订单");
        }
        omsOrder.setDeleteStatus(1);
        omsPortalOrderMapper.updateById(omsOrder);
    }


    /**
     * 保存订单明细
     * @param orderId
     * @param orderSn
     * @param cartIds
     */
    private void saveOrderItems(Long orderId, String orderSn, List<Long> cartIds) {
        List<OmsCartItem> cartItemList = omsCartItemMapper.selectBatchIds(cartIds);

        if(cartItemList == null || cartItemList.isEmpty()){
            throw new RuntimeException("购物车没有商品");
        }

        List<OmsOrderItem> orderItemList = new ArrayList<>();
        for (OmsCartItem cartItem : cartItemList) {
            OmsOrderItem orderItem = new OmsOrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setOrderSn(orderSn);
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductSkuId(cartItem.getProductSkuId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductPic(cartItem.getProductPic());
            orderItem.setProductPrice(cartItem.getPrice());
            orderItem.setProductQuantity(cartItem.getQuantity());
            orderItemList.add(orderItem);
        }

        // 批量插入订单明细
        for (OmsOrderItem orderItem : orderItemList) {
            omsOrderItemMapper.insert(orderItem);
        }
    }
    /**
     * 扣减订单商品库存
     * @param orderId 订单ID
     */
    private void reduceStock(Long orderId) {
        // 查询订单明细
        LambdaQueryWrapper<OmsOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderItem::getOrderId, orderId);
        List<OmsOrderItem> orderItemList = omsOrderItemMapper.selectList(queryWrapper);

        if(orderItemList == null || orderItemList.isEmpty()){
            throw new RuntimeException("订单明细不存在");
        }
        // 遍历订单明细，扣减对应SKU库存
        for (OmsOrderItem orderItem : orderItemList) {
            // 查询SKU库存信息
            LambdaQueryWrapper<PmsSkuStock> skuQueryWrapper = new LambdaQueryWrapper<>();
            skuQueryWrapper.eq(PmsSkuStock::getId, orderItem.getProductSkuId());
            PmsSkuStock skuStock = pmsSkuStockMapper.selectOne(skuQueryWrapper);

            if(skuStock == null){
                throw new RuntimeException(STR."商品SKU不存在，SKU ID：\{orderItem.getProductSkuId()}");
            }

            // 检查库存是否充足
            if(skuStock.getStock() < orderItem.getProductQuantity()){
                throw new RuntimeException(STR."商品库存不足，商品：\{orderItem.getProductName()}，剩余库存：\{skuStock.getStock()}，需求数量：\{orderItem.getProductQuantity()}");
            }

            // 扣减库存
            skuStock.setStock(skuStock.getStock() - orderItem.getProductQuantity());
            pmsSkuStockMapper.updateById(skuStock);
        }
    }

    private void restoreStock(Long orderId) {
        LambdaQueryWrapper<OmsOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderItem::getOrderId, orderId);
        List<OmsOrderItem> orderItemList = omsOrderItemMapper.selectList(queryWrapper);

        if(orderItemList == null || orderItemList.isEmpty()){
            throw new RuntimeException("订单明细不存在");
        }

        for (OmsOrderItem orderItem : orderItemList) {
            LambdaQueryWrapper<PmsSkuStock> skuQueryWrapper = new LambdaQueryWrapper<>();
            skuQueryWrapper.eq(PmsSkuStock::getId, orderItem.getProductSkuId());
            PmsSkuStock skuStock = pmsSkuStockMapper.selectOne(skuQueryWrapper);

            if(skuStock == null){
                throw new RuntimeException(STR."商品SKU不存在，SKU ID：\{orderItem.getProductSkuId()}");
            }

            skuStock.setStock(skuStock.getStock() + orderItem.getProductQuantity());
            pmsSkuStockMapper.updateById(skuStock);
        }
    }
}
