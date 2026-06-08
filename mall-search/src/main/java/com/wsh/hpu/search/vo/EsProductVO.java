package com.wsh.hpu.search.vo;

  import io.swagger.v3.oas.annotations.media.Schema;
  import lombok.AllArgsConstructor;
  import lombok.Builder;
  import lombok.Data;
  import lombok.NoArgsConstructor;

  import java.math.BigDecimal;
  import java.time.LocalDateTime;

  /**
   * 搜索结果 VO —— 返回给前端的商品信息
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Schema(description = "搜索结果商品")
  public class EsProductVO {

      @Schema(description = "商品ID")
      private Long id;

      @Schema(description = "品牌ID")
      private Long brandId;

      @Schema(description = "品牌名称")
      private String brandName;

      @Schema(description = "商品分类ID")
      private Long productCategoryId;

      @Schema(description = "分类名称")
      private String categoryName;

      @Schema(description = "商品名称（高亮后的，匹配关键词被 <em> 包裹）")
      private String name;

      @Schema(description = "商品名称（原始文本，无高亮标签）")
      private String nameOriginal;

      @Schema(description = "副标题（高亮后）")
      private String subTitle;

      @Schema(description = "商品主图")
      private String pic;

      @Schema(description = "商品价格")
      private BigDecimal price;

      @Schema(description = "库存")
      private Integer stock;

      @Schema(description = "销量")
      private Integer sale;

      @Schema(description = "货号")
      private String productSn;

      @Schema(description = "上架时间")
      private LocalDateTime createTime;
  }