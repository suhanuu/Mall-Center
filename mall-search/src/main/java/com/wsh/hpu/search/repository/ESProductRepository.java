package com.wsh.hpu.search.repository;

import com.wsh.hpu.search.document.EsProduct;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ESProductRepository extends ElasticsearchRepository<EsProduct, Long> {

}
