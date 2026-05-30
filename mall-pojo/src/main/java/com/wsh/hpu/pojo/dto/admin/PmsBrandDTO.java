package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PmsBrandDTO {

    /**
     * 品牌名称
     */
    @NotBlank(message = "品牌名称不能为空")
    private String name;

    /**
     * 品牌Logo
     */
    private String logo;

    /**
     * 品牌描述
     */
    private String description;

    /**
     * 显示状态：0->不显示 1->显示
     */
    private Integer showStatus;

    /**
     * 排序
     */
    private Integer sort;

}
