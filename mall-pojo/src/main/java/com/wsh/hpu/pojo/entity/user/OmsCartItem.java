package com.wsh.hpu.pojo.entity.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("oms_cart_item")
public class OmsCartItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员id
     */
    private Long memberId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 商品SKU id
     */
    private Long productSkuId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品主图
     */
    private String productPic;

    /**
     * 加入购物车的价格
     */
    private BigDecimal price;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}