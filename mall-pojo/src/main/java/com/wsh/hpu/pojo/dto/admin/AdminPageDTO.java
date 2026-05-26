package com.wsh.hpu.pojo.dto.admin;

import lombok.Data;

@Data
public class AdminPageDTO {
    private Integer pageNum = 1;//当前页码
    private Integer pageSize = 10;//每页大小
}
