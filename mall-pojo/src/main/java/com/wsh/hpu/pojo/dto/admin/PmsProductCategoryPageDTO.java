package com.wsh.hpu.pojo.dto.admin;

import lombok.Data;

@Data
public class PmsProductCategoryPageDTO {
    private Integer pageNum = 1; //当前页码
    private Integer pageSize = 10;//每页数量
}
