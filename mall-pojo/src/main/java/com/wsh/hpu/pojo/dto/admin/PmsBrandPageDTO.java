package com.wsh.hpu.pojo.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PmsBrandPageDTO {

    private String keyword;//品牌名称关键字
    private Integer pageNum = 1;//当前页码
    private Integer pageSize = 10;//每页数量
}
