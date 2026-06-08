package com.wsh.hpu.search.service.Impl;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.wsh.hpu.search.vo.EsProductVO;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightField;
import co.elastic.clients.json.JsonData;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.search.document.EsProduct;
import com.wsh.hpu.search.dto.ProductSearchDTO;
import com.wsh.hpu.search.repository.ESProductRepository;
import com.wsh.hpu.search.service.SearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.query.HighlightQuery;
import org.springframework.data.elasticsearch.core.query.highlight.Highlight;
import org.springframework.data.elasticsearch.core.query.highlight.HighlightParameters;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 搜索服务实现类
 */
@Service
@Slf4j
public class SearchServiceImpl implements SearchService {

    @Autowired
    private ESProductRepository esProductRepository;
    @Autowired
    private ElasticsearchOperations elasticsearchOperations;


    //构建ES搜索查询
    private NativeQuery buildQuery(ProductSearchDTO productSearchDTO){
        //1、构建Bool Query
        List<Query> mustClauses = new ArrayList<>();
        List<Query> filterClauses = new ArrayList<>();
        //关键词搜索
        if(StringUtils.hasText(productSearchDTO.getKeyword())){
            mustClauses.add(
                    Query.of(q->q.multiMatch(mm->
                            mm.query(productSearchDTO.getKeyword())
                                    .fields("name^3","subTitle^2","keywords")
                                    .operator(Operator.And)))//所有词匹配，挺高精准度
            );
        }
        //过滤条件
        //只搜索已上架的商品
        filterClauses.add(
                Query.of(q->q.term(t->t.field("publishStatus").value(1)))
        );
        if(productSearchDTO.getBrandId()!=null){
            filterClauses.add(
                    Query.of(q->q.term(t->t.field("brandId").value(productSearchDTO.getBrandId())))
            );
        }
        if(productSearchDTO.getProductCategoryId()!=null){
            filterClauses.add(
                    Query.of(q->q.term(t->t.field("productCategoryId").value(productSearchDTO.getProductCategoryId())))
            );
        }
        if(productSearchDTO.getMinPrice()!=null || productSearchDTO.getMaxPrice()!=null){
            filterClauses.add(
                    Query.of(q->q.range(r->{
                        var builder = r.field("price");
                        if (productSearchDTO.getMinPrice() != null)
                            builder.gte(JsonData.of(productSearchDTO.getMinPrice()));
                        if (productSearchDTO.getMaxPrice() != null)
                            builder.lte(JsonData.of(productSearchDTO.getMaxPrice()));
                        return builder;
                    }))
            );
        }

        //2、构建排序
        List<SortOptions> sortList = new ArrayList<>();
        Integer sort = productSearchDTO.getSort();
        if (sort == null) sort = 0;
        switch (sort){
            case 1 -> sortList.add(SortOptions.of(s->s.field(f->
                    f.field("price").order(SortOrder.Asc))));
            case 2 -> sortList.add(SortOptions.of(s->s.field(f->
                    f.field("price").order(SortOrder.Desc))));
            case 3 -> sortList.add(SortOptions.of(s->s.field(f->
                    f.field("sale").order(SortOrder.Desc))));
            case 4 -> sortList.add(SortOptions.of(s->s.field(f->
                    f.field("createTime").order(SortOrder.Desc))));
            default -> sortList.add(SortOptions.of(s->s.score(sc->sc)));//综合排序，按相关性得分
        }
        //3、组装查询
        //  高亮配置
        HighlightField nameHighlight = new HighlightField("name");
        HighlightField subTitleHighlight = new
                HighlightField("subTitle");
        HighlightParameters highlightParams =
                HighlightParameters.builder()
                        .withPreTags("<em>")
                        .withPostTags("</em>")
                        .build();
        Highlight highlight = new Highlight(highlightParams,
                List.of(nameHighlight, subTitleHighlight));
        HighlightQuery highlightQuery = new HighlightQuery(highlight,
                EsProduct.class);
        int pageNum = productSearchDTO.getPageNum() != null ? productSearchDTO.getPageNum() : 1;
        int pageSize = productSearchDTO.getPageSize() != null ? productSearchDTO.getPageSize() :
                20;

        return NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .must(mustClauses)
                        .filter( filterClauses)
                ))
                .withSort(sortList)
                .withHighlightQuery(highlightQuery)
                .withPageable(PageRequest.of(pageNum - 1, pageSize))
                .build();
    }


    /**
     *执行搜索
     * @param productSearchDTO 搜索条件（关键词、品牌、分类、价格、排序、分页）
     * @return
     */

    @Override
    public PageResult search(ProductSearchDTO productSearchDTO) {
        log.info("开始执行搜索{}", productSearchDTO);
        //1、构建查询
        NativeQuery query = buildQuery(productSearchDTO);
        //2、执行查询
        SearchHits<EsProduct> searchHits = elasticsearchOperations.search(query, EsProduct.class);

        //3、转化结果
        List<EsProductVO> voList = searchHits.getSearchHits().stream().map(this::convertToVO).toList();

        //4、返回结果
        return new PageResult(voList, searchHits.getTotalHits());



    }
    /**
     * EsProduct → EsProductVO，处理高亮
     */
    private EsProductVO convertToVO(SearchHit<EsProduct> hit) {
        EsProduct product = hit.getContent();
        EsProductVO vo = EsProductVO.builder()
                .id(product.getId())
                .brandId(product.getBrandId())
                .brandName(product.getBrandName())
                .productCategoryId(product.getProductCategoryId())
                .categoryName(product.getCategoryName())
                .nameOriginal(product.getName())      // 原始文本
                .subTitle(product.getSubTitle())
                .pic(product.getPic())
                .price(product.getPrice())
                .stock(product.getStock())
                .sale(product.getSale())
                .productSn(product.getProductSn())
                .createTime(product.getCreateTime())
                .build();

        // 用高亮片段替换原始值
        List<String> nameHighlights = hit.getHighlightField("name");
        if (!nameHighlights.isEmpty()) {
            vo.setName(nameHighlights.get(0));        // 高亮版本，含<em> 标签
        } else {
            vo.setName(product.getName());
        }

        List<String> subHighlights = hit.getHighlightField("subTitle");
        if (subHighlights != null && !subHighlights.isEmpty()) {
            vo.setSubTitle(subHighlights.get(0));
        }

        return vo;
    }
}
























