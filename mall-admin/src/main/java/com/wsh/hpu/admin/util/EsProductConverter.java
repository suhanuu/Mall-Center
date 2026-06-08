package com.wsh.hpu.admin.util;

import com.wsh.hpu.pojo.entity.admin.PmsBrand;
  import com.wsh.hpu.pojo.entity.admin.PmsProduct;
  import com.wsh.hpu.pojo.entity.admin.PmsProductCategory;
import com.wsh.hpu.pojo.vo.admin.PmsBrandVO;
import com.wsh.hpu.search.document.EsProduct;

  /**
   * MySQL 实体 → ES 文档 转换器
   */
  public class EsProductConverter {

      /**
       * 构建 ES 商品文档
       * @param product   MySQL 商品
       * @param brand     品牌（可为 null）
       * @param category  分类（可为 null）
       */
      public static EsProduct build(PmsProduct product, PmsBrandVO brand,
  PmsProductCategory category) {
          return EsProduct.builder()
                  .id(product.getId())
                  .brandId(product.getBrandId())
                  .brandName(brand != null ? brand.getName() : null)
                  .productCategoryId(product.getProductCategoryId())
                  .categoryName(category != null ? category.getName() : null)
                  .name(product.getName())
                  .subTitle(product.getSubTitle())
                  .keywords(product.getKeywords())
                  .pic(product.getPic())
                  .price(product.getPrice())
                  .stock(product.getStock())
                  .sale(product.getSale())
                  .publishStatus(product.getPublishStatus())
                  .productSn(product.getProductSn())
                  .createTime(product.getCreateTime())
                  .build();
      }

      /**
       * 简易构建（无品牌名、分类名）
       */
      public static EsProduct buildSimple(PmsProduct product) {
          return build(product, null, null);
      }
  }