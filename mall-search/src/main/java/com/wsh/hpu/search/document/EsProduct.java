package com.wsh.hpu.search.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ES 商品文档 —— 对应 ES 索引 mall_product
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "mall_product")
public class EsProduct {

    /**
     * 商品ID（直接复用 MySQL 主键，作为 ES 文档 ID）
     */
    @Id
    private Long id;

    /**
     * 品牌ID（用于精确过滤，用 Keyword 类型不分词）
     */
    @Field(type = FieldType.Long)
    private Long brandId;

    /**
     * 品牌名称（冗余存储，ES 不 join，展示直接取）
     */
    @Field(type = FieldType.Keyword)
    private String brandName;

    /**
     * 商品分类ID
     */
    @Field(type = FieldType.Long)
    private Long productCategoryId;

    /**
     * 分类名称（冗余存储）
     */
    @Field(type = FieldType.Keyword)
    private String categoryName;

    /**
     * 商品名称（核心搜索字段，ik_max_word 细粒度分词）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word",
            searchAnalyzer = "ik_smart")
    private String name;

    /**
     * 副标题/卖点（辅助搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word",
            searchAnalyzer = "ik_smart")
    private String subTitle;

    /**
     * 搜索关键字（辅助搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word",
            searchAnalyzer = "ik_smart")
    private String keywords;

    /**
     * 商品主图
     */
    @Field(type = FieldType.Keyword, index = false)
    private String pic;

    /**
     * 商品价格
     */
    @Field(type = FieldType.Double)
    private BigDecimal price;

    /**
     * 库存
     */
    @Field(type = FieldType.Integer)
    private Integer stock;

    /**
     * 销量（可用于排序：按销量排序）
     */
    @Field(type = FieldType.Integer)
    private Integer sale;

    /**
     * 上架状态：0->下架 1->上架
     */
    @Field(type = FieldType.Integer)
    private Integer publishStatus;

    /**
     * 货号
     */
    @Field(type = FieldType.Keyword)
    private String productSn;

    /**
     * 创建时间（可用于排序：按新品排序）
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}