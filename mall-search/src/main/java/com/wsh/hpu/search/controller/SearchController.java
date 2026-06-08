package com.wsh.hpu.search.controller;

import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.search.document.EsProduct;
import com.wsh.hpu.search.dto.ProductSearchDTO;
import com.wsh.hpu.search.repository.ESProductRepository;
import com.wsh.hpu.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@Slf4j
@Tag(name = "搜索服务")
public class SearchController {
    @Autowired
    private SearchService searchService;
    @Autowired
    private ESProductRepository esProductRepository;

    /**
     * 商品搜索 对外给前端用
     * @param dto
     * @return
     */
    @GetMapping("/product")
    @Operation(summary = "商品搜索")
    public Result<PageResult> search(ProductSearchDTO dto){
        log.info("搜索请求：{}",dto);
        PageResult pageResult = searchService.search(dto);
        return Result.success(pageResult);
    }


    /**
     * 同步单个商品到 ES（内部调用 — admin 增/改商品时触发）
     */
    @PostMapping("/es/syncProduct")
    @Operation(summary = "同步商品到ES")
    public Result syncProduct(@RequestBody EsProduct esProduct){
        log.info("同步商品: id={}, name={}", esProduct.getId(), esProduct.getName());
        esProductRepository.save(esProduct);
        return Result.success();
    }
    /**
     * 从 ES 删除商品（内部调用 — admin 删除/下架商品时触发）
     */
    @DeleteMapping("/es/product/{id}")
    @Operation(summary = "从ES删除商品")
    public Result deleteProduct(@PathVariable Long id) {
        log.info("删除商品: id={}", id);
        esProductRepository.deleteById(id);
        return Result.success();
    }
    /**
     * 批量同步（内部调用 — 全量重建索引）
     */
    @PostMapping("/es/batchSync")
    @Operation(summary = "批量同步商品到ES")
    public Result batchSync(@RequestBody List<EsProduct> productList) {
        log.info("批量同步商品: {}条", productList.size());
        esProductRepository.saveAll(productList);
        return Result.success();
    }



}
