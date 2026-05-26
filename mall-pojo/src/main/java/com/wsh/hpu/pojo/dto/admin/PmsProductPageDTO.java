package com.wsh.hpu.pojo.dto.admin;


import lombok.Data;

@Data
public class PmsProductPageDTO {

    private String keyword;//商品关键字
    private Long brandId;//品牌id
    private Long productCategoryId;//商品分类id
    private Integer pageNum = 1; //当前页码
    private Integer pageSize = 10;//每页数量
}
