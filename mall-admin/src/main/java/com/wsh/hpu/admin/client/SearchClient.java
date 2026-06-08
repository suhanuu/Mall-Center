package com.wsh.hpu.admin.client;

import com.wsh.hpu.search.document.EsProduct;
  import lombok.extern.slf4j.Slf4j;
  import org.springframework.beans.factory.annotation.Value;
  import org.springframework.http.MediaType;
  import org.springframework.stereotype.Component;
  import org.springframework.web.client.RestClient;

  import java.util.List;

  /**
   * 调用 mall-search 内部接口的 HTTP 客户端
   */
  @Slf4j
  @Component
  public class SearchClient {

      private final RestClient restClient;

      public SearchClient(@Value("${mall.search.base-url:http://localhost:8087}") String baseUrl) {
          this.restClient = RestClient.create(baseUrl);
      }
      /**
       * 同步单个商品到 ES
       */
      public void syncProduct(EsProduct esProduct) {
          try {
              restClient.post()
                      .uri("/search/es/syncProduct")
                      .contentType(MediaType.APPLICATION_JSON)
                      .body(esProduct)
                      .retrieve()
                      .toBodilessEntity();
              log.debug("同步商品成功: id={}", esProduct.getId());
          } catch (Exception e) {
              log.error("同步商品失败: id={}, error={}", esProduct.getId(), e.getMessage());
          }
      }

      /**
       * 从 ES 删除商品
       */
      public void deleteProduct(Long productId) {
          try {
              restClient.delete()
                      .uri("/search/es/product/{id}", productId)
                      .retrieve()
                      .toBodilessEntity();
              log.debug("删除商品成功: id={}", productId);
          } catch (Exception e) {
              log.error("删除商品失败: id={}, error={}", productId, e.getMessage());
          }
      }

      /**
       * 批量同步
       */
      public void batchSync(List<EsProduct> productList) {
          try {
              restClient.post()
                      .uri("/search/es/batchSync")
                      .contentType(MediaType.APPLICATION_JSON)
                      .body(productList)
                      .retrieve()
                      .toBodilessEntity();
              log.debug("批量同步成功: {}条", productList.size());
          } catch (Exception e) {
              log.error("批量同步失败: error={}", e.getMessage());
          }
      }
  }