package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("pms_sku_stock")
public class PmsSkuStock {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;// 商品id
    private Long productId;// 商品sku编号
    private String skuCode;// 商品sku编码
    private BigDecimal price;// 商品价格
    private Integer stock;// 商品库存
    private String spData;// 商品销售属性，json格式
}
