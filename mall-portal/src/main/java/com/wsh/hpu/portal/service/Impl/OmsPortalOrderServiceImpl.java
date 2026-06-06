package com.wsh.hpu.portal.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.security.util.SecurityUtils;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.common.payment.PaymentService;
import com.wsh.hpu.pojo.dto.user.GenerateOrderDTO;
import com.wsh.hpu.pojo.dto.user.OrderPageDTO;
import com.wsh.hpu.pojo.entity.admin.OmsOrder;
import com.wsh.hpu.pojo.entity.admin.OmsOrderItem;
import cn.hutool.core.util.IdUtil;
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
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class OmsPortalOrderServiceImpl implements OmsPortalOrderService {

    private static final String IDEMPOTENT_KEY_PREXIX = "idempotent:key:prefix"; // 幂等键
    private static final String USER_ORDER_LOCK_PREFIX = "lock:order:user:";   // 用户下单锁
    private static final long IDEMPOTENT_TTL_MINUTES = 5;  // 幂等键有效期
    private static final long USER_LOCK_TTL_SECONDS = 10;  //用户锁超时

    // Lua 脚本：检查并消费幂等令牌
    private static final String CONSUME_IDEMPOTENT_SCRIPT =
            "local key = KEYS[1]\n" +                          //获取键名
                    "local value = redis.call('GET', key)\n" +  //获取键值
                    "if value == false then\n" +
                    "    return -1\n" +  // key 不存在，令牌已过期
                    "end\n" +
                    "if value == '0' then\n" +
                    "    return 0\n" +   // 已被消费过
                    "end\n" +
                    "redis.call('SET', key, '0', 'EX', ARGV[1])\n" +
                    "return 1\n";        // 消费成功

    //订单缓存
    private static final String CACHE_ORDER_LIST = "cache:order:list:";
    private static final String CACHE_ORDER_DETAIL = "cache:order:detail:";
    private static final long ORDER_LIST_CACHE_TTL = 300;    // 5 分钟
    private static final long ORDER_DETAIL_CACHE_TTL = 1800; // 30 分钟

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

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * Spring 自动注入所有 PaymentService 实现：{"alipayService": AlipayServiceImpl}
     * 根据 payType(1=支付宝, 2=微信) 匹配对应实现
     */
    @Autowired
    private Map<String, PaymentService> paymentServiceMap;

    /**
     * 删除订单缓存
     * @param orderId
     * @param memberId
     */
    private void evictOrderCache(Long orderId, Long memberId) {
        // 删详情缓存
        stringRedisTemplate.delete(CACHE_ORDER_DETAIL + orderId);
        // 删列表缓存（模糊匹配，用 scan 或直接删所有 status 的 key）
        for (int status = 0; status <= 4; status++) {
            stringRedisTemplate.delete(CACHE_ORDER_LIST + memberId + ":" + status +
                    ":*");
        }
    }

    /**
     * 生成幂等性令牌
     * @return
     */
    @Override
    public String generateIdempotentToken() {
        Long memberId = SecurityUtils.getCurrentUserId();
        //使用UUID生成唯一token，当上用户id前缀方便排查
        String token = memberId + ":" + IdUtil.simpleUUID();
        String key = IDEMPOTENT_KEY_PREXIX + token;
        stringRedisTemplate.opsForValue().set(key,"1", IDEMPOTENT_TTL_MINUTES, TimeUnit.MINUTES);
        return token;
    }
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
            throw new BaseException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal payAmount = BigDecimal.ZERO;
        List<UserOrderDetail> cartPromotionList = new ArrayList<>();
        for (OmsCartItem omsCartItem : cartItemList) {
            totalAmount = totalAmount.add(omsCartItem.getPrice().multiply(new BigDecimal(omsCartItem.getQuantity())));
            payAmount = payAmount.add(omsCartItem.getPrice().multiply(new BigDecimal(omsCartItem.getQuantity())));
            UserOrderDetail userOrderDetail = new UserOrderDetail();
            BeanUtils.copyProperties(omsCartItem, userOrderDetail);
            cartPromotionList.add(userOrderDetail);
        }
       //获取收货地址
        Long memberId = SecurityUtils.getCurrentUserId();
        LambdaQueryWrapper<UmsMemberReceiveAddress> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
        lambdaQueryWrapper.eq(UmsMemberReceiveAddress::getDefaultStatus, 1);
        UmsMemberReceiveAddress umsMemberReceiveAddress = umsMemberReceiveAddressMapper.selectOne(lambdaQueryWrapper);

        //如果没有默认收货地址，则为最后一个收货地址
        if(umsMemberReceiveAddress == null){
            lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(UmsMemberReceiveAddress::getMemberId, memberId);
            lambdaQueryWrapper.orderByDesc(UmsMemberReceiveAddress::getId);
            lambdaQueryWrapper.last("LIMIT 1");
            umsMemberReceiveAddress = umsMemberReceiveAddressMapper.selectOne(lambdaQueryWrapper);

            if(umsMemberReceiveAddress == null){
                throw new BaseException(MessageConstant.ADDRESS_NOT_FOUND);
            }
        }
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
    @Override
    public GenerOrderVO generateOrder(GenerateOrderDTO generateOrderDTO) {

        Long memberId = SecurityUtils.getCurrentUserId();
        String idempotentKey = generateOrderDTO.getIdempotentKey();
        String idempotentRedisKey= IDEMPOTENT_KEY_PREXIX + idempotentKey;
        // 使用 Lua 脚本原子性地检查并消费幂等令牌
        Long result = stringRedisTemplate.execute(
                (RedisCallback<Long>) connection -> {
                    byte[] scriptBytes = CONSUME_IDEMPOTENT_SCRIPT.getBytes();
                    byte[] keyBytes = idempotentRedisKey.getBytes();
                    byte[] ttlBytes = String.valueOf(IDEMPOTENT_TTL_MINUTES * 60).getBytes();

                    return connection.eval(
                            scriptBytes,  // 脚本
                            org.springframework.data.redis.connection.ReturnType.INTEGER, // 返回类型
                            1,  // 键数量
                            keyBytes,
                            ttlBytes
                    );
                }
        );

        if (result == null || result == -1) {
            // key 不存在，说明令牌已过期
            throw new BaseException(MessageConstant.ORDER_DUPLICATE);
        }
        if (result == 0) {
            // 已被消费过，重复提交
            throw new BaseException(MessageConstant.ORDER_DUPLICATE);
        }

        //生成锁
        String userLockKey = USER_ORDER_LOCK_PREFIX + memberId;
        Boolean lock = stringRedisTemplate.opsForValue().setIfAbsent(userLockKey, "1", USER_LOCK_TTL_SECONDS, TimeUnit.SECONDS);
        if(!Boolean.TRUE.equals(lock)){
            throw new BaseException(MessageConstant.ORDER_SUBMIT_TO_FAST);
        }
        try{
            //获取订单详情
            UserOrderDetailVO userOrderDetailVO = generateConfirmOrder(generateOrderDTO.getCartIds());
            //向订单表插入数据
            OmsOrder omsOrder = new OmsOrder();
            omsOrder.setMemberId(memberId);
            //订单号 雪花算法
            String orderSn = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                    + IdUtil.getSnowflake(1, 1).nextIdStr();
            omsOrder.setOrderSn(orderSn);//订单号
            omsOrder.setPayAmount(userOrderDetailVO.getPayAmount());
            omsOrder.setTotalAmount(userOrderDetailVO.getTotalAmount());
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
        }finally {
            //释放锁
            stringRedisTemplate.delete(userLockKey);
        }


    }

    /**
     * 创建支付 → 根据订单的 payType 选择支付渠道，返回支付参数给前端
     * @param orderId
     * @return 支付宝返回HTML表单，微信返回JSAPI参数
     */
    @Override
    public String createPay(Long orderId) {
        OmsOrder order = omsPortalOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!order.getStatus().equals(OmsOrder.Wait_Pay)) {
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_PAY);
        }

        // 根据 payType 找到对应的支付服务
        PaymentService paymentService = getPaymentService(order.getPayType());
        if (paymentService == null) {
            throw new BaseException("不支持的支付方式");
        }

        return paymentService.createPay(order.getOrderSn(), order.getPayAmount(), "mall商城订单");
    }

    /**
     * 处理支付成功回调（由支付平台异步通知触发，不走用户 session）
     * @param orderSn 订单号
     */
    @Transactional
    @Override
    public void handlePaySuccess(String orderSn) {
        OmsOrder order = omsPortalOrderMapper.selectOne(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getOrderSn, orderSn));
        if (order == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 幂等性：已处理过直接返回
        if (!order.getStatus().equals(OmsOrder.Wait_Pay)) {
            return;
        }
        order.setStatus(OmsOrder.Wait_Delivery);
        order.setPaymentTime(LocalDateTime.now());
        order.setModifyTime(LocalDateTime.now());
        omsPortalOrderMapper.updateById(order);

        // 支付成功后删除购物车
        omsCartItemMapper.delete(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getMemberId, order.getMemberId()));
        // 扣减库存
        reduceStock(order.getId());
    }

    /**
     * 支付成功回调（旧接口，前端同步调用，保留兼容）
     * 建议前端改用 POST /order/pay/{orderId} + 支付平台异步回调
     */
    @Transactional
    @Override
    public void paySucess(Long id, Integer payType) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(id);

        if (omsOrder == null) {
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!omsOrder.getStatus().equals(OmsOrder.Wait_Pay)) {
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_PAY);
        }
        // 直接完成支付（不走真实支付渠道，适合线下转账等场景）
        handlePaySuccess(omsOrder.getOrderSn());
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
        Long memberId = SecurityUtils.getCurrentUserId();

        // 缓存 key：只对第 1 页做缓存
        if(pageNum == 1) {
            String cacheKey = CACHE_ORDER_LIST + memberId + ":" + orderPageDTO.getStatus() + ":" + pageNum + ":" + pageSize;
            String cacheValue = stringRedisTemplate.opsForValue().get(cacheKey);
            if (cacheValue != null) {
                return JSONUtil.toBean(cacheValue, PageResult.class);
            }
            Page<OmsOrder> page = new Page<>(pageNum, pageSize);

            LambdaQueryWrapper<OmsOrder> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(OmsOrder::getMemberId, SecurityUtils.getCurrentUserId());
            lambdaQueryWrapper.eq(orderPageDTO.getStatus() != null, OmsOrder::getStatus, orderPageDTO.getStatus());

            IPage<OmsOrder> omsOrderIPage = omsPortalOrderMapper.selectPage(page, lambdaQueryWrapper);
            PageResult result = new PageResult(omsOrderIPage.getRecords(), omsOrderIPage.getTotal());
            stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(result));
            return result;
        }
        // 第 2 页及以后继续查DB
        Page<OmsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getMemberId, memberId);
        // 订单状态：0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭（可选）
        wrapper.eq(orderPageDTO.getStatus() != null, OmsOrder::getStatus, orderPageDTO.getStatus());
        wrapper.eq(OmsOrder::getDeleteStatus, 0);
        wrapper.orderByDesc(OmsOrder::getCreateTime);
        IPage<OmsOrder> omsOrderIPage = omsPortalOrderMapper.selectPage(page, wrapper);
        return new PageResult(omsOrderIPage.getRecords(), omsOrderIPage.getTotal());
    }

    /**
     * 获取订单详情
     * @param orderId
     * @return
     */
    @Override
    public GetUserOrderDetainVO detail(Long orderId) {
        // 1. 查缓存
        String cacheKey = CACHE_ORDER_DETAIL + orderId;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return JSONUtil.toBean(cached, GetUserOrderDetainVO.class);
        }
        // 2. 查DB
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        LambdaQueryWrapper<OmsOrderItem> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OmsOrderItem::getOrderId, orderId);

        List<OmsOrderItem> omsOrderItemList = omsOrderItemMapper.selectList(lambdaQueryWrapper);
        GetUserOrderDetainVO getUserOrderDetainVO = GetUserOrderDetainVO.builder()
                .omsOrder(omsOrder)
                .orderItemList(omsOrderItemList)
                .build();
        //3. 缓存
        stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(getUserOrderDetainVO));
        return getUserOrderDetainVO;
    }

    /**
     * 取消订单（含真实退款）
     */
    @Override
    public void cancelUserOrder(Long orderId) {
        OmsOrder omsOrder = omsPortalOrderMapper.selectById(orderId);
        if(omsOrder == null){
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        Long memberId = SecurityUtils.getCurrentUserId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ORDER_NO_PERMISSION);
        }

        Integer status = omsOrder.getStatus();
        //待付款状态 → 直接关闭
        if(status.equals(OmsOrder.Wait_Pay)){
            omsOrder.setStatus(OmsOrder.Already_Close);
            omsOrder.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(omsOrder);
        }
        //待发货状态 → 先退款，再恢复库存，再关闭
        else if(status.equals(OmsOrder.Wait_Delivery)){
            // 调用真实退款接口
            PaymentService paymentService = getPaymentService(omsOrder.getPayType());
            if (paymentService != null) {
                boolean refunded = paymentService.refund(
                        omsOrder.getOrderSn(),
                        omsOrder.getPayAmount(),
                        omsOrder.getTotalAmount());
                if (!refunded) {
                    throw new BaseException("退款失败，请稍后重试");
                }
            }
            // 恢复库存
            restoreStock(orderId);

            omsOrder.setStatus(OmsOrder.Already_Close);
            omsOrder.setModifyTime(LocalDateTime.now());
            omsPortalOrderMapper.updateById(omsOrder);
        }
        else{
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_CANCEL);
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
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        Long memberId = SecurityUtils.getCurrentUserId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ORDER_NO_PERMISSION);
        }
        if(!omsOrder.getStatus().equals(OmsOrder.Already_Delivery)){
            throw new BaseException(MessageConstant.ORDER_STATUS_NOT_RECEIVED);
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
            throw new BaseException(MessageConstant.ORDER_NOT_FOUND);
        }
        Long memberId = SecurityUtils.getCurrentUserId();
        if(!omsOrder.getMemberId().equals(memberId)){
            throw new BaseException(MessageConstant.ORDER_NO_PERMISSION);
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
            throw new BaseException(MessageConstant.SHOPPING_CART_IS_NULL);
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
    /**
     * 扣减订单商品库存（原子 SQL，防止超卖）
     */
    private void reduceStock(Long orderId) {
        LambdaQueryWrapper<OmsOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderItem::getOrderId, orderId);
        List<OmsOrderItem> orderItemList = omsOrderItemMapper.selectList(queryWrapper);

        if (orderItemList == null || orderItemList.isEmpty()) {
            throw new BaseException(MessageConstant.ORDER_ITEM_NOT_FOUND);
        }

        for (OmsOrderItem orderItem : orderItemList) {
            // 一条 SQL 完成"判断 + 扣减"，数据库行锁保证并发安全
            int rows = pmsSkuStockMapper.reduceStock(orderItem.getProductSkuId(), orderItem.getProductQuantity());
            if (rows == 0) {
                throw new BaseException(MessageConstant.SKU_STOCK_INSUFFICIENT + "，商品：" + orderItem.getProductName());
            }
        }
    }

    /**
     * 根据支付类型获取对应的支付服务
     * @param payType 1=支付宝, 2=微信
     */
    private PaymentService getPaymentService(Integer payType) {
        return paymentServiceMap.values().stream()
                .filter(s -> s.getPayType().equals(payType))
                .findFirst()
                .orElse(null);
    }
    /**
     * 恢复库存（取消订单/退款时用）
     * 修复说明：原代码只恢复 MySQL 库存，不恢复 Redis seckill:stock:{skuId}，
     *   下一次 StockSyncTask 会把 Redis 里少了的库存同步回 MySQL，刚恢复的库存就丢了。
     *   改为同步恢复 Redis 库存并清除售罄标记。
     */
    private void restoreStock(Long orderId) {
        LambdaQueryWrapper<OmsOrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderItem::getOrderId, orderId);
        List<OmsOrderItem> orderItemList = omsOrderItemMapper.selectList(queryWrapper);

        if (orderItemList == null || orderItemList.isEmpty()) {
            throw new BaseException(MessageConstant.ORDER_ITEM_NOT_FOUND);
        }

        for (OmsOrderItem orderItem : orderItemList) {
            pmsSkuStockMapper.restoreStock(orderItem.getProductSkuId(), orderItem.getProductQuantity());

            // 同步恢复 Redis 秒杀库存，防止下次 sync 任务覆盖 MySQL 恢复的库存
            String stockKey = "seckill:stock:" + orderItem.getProductSkuId();
            stringRedisTemplate.opsForValue().increment(stockKey, orderItem.getProductQuantity());
            // 删除售罄标记，让该 SKU 可以继续被秒杀
            stringRedisTemplate.delete("seckill:soldout:" + orderItem.getProductSkuId());
        }
    }
}
