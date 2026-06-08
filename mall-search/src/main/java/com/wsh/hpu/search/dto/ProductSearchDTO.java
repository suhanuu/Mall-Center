package com.wsh.hpu.search.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
  @Schema(description = "商品搜索请求参数")
  public class ProductSearchDTO {

      @Schema(description = "搜索关键词", example = "蓝牙耳机")
      private String keyword;

      @Schema(description = "品牌ID（精确过滤）", example = "1")
      private Long brandId;

      @Schema(description = "商品分类ID（精确过滤）", example = "10")
      private Long productCategoryId;

      @Schema(description = "最低价格", example = "50")
      private BigDecimal minPrice;

      @Schema(description = "最高价格", example = "500")
      private BigDecimal maxPrice;

      @Schema(description = "排序方式: 0=综合排序(默认) 1=价格升序 2=价格降序 3=销量降序 4=新品降序", example = "0")
      @Min(0) @Max(4)
      private Integer sort;

      @Schema(description = "页码", example = "1")
      @Min(1)
      private Integer pageNum = 1;

      @Schema(description = "每页条数", example = "20")
      @Min(1) @Max(100)
      private Integer pageSize = 20;
  }