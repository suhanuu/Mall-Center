package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单商品明细表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("oms_order_item")
public class OmsOrderItem {

    /**
     * 主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单 ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 商品 ID
     */
    private Long productId;

    /**
     * 商品 SKU ID
     */
    private Long productSkuId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品主图 URL
     */
    private String productPic;

    /**
     * 销售价格（下单时的价格）
     */
    private BigDecimal productPrice;

    /**
     * 购买数量
     */
    private Integer productQuantity;
}