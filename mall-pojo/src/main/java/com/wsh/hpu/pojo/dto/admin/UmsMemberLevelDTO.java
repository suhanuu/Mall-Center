package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UmsMemberLevelDTO {

    @NotBlank(message = "等级名称不能为空")
    private String name;

    @NotNull(message = "成长值不能为空")
    @Min(value = 0, message = "成长值不能小于0")
    private Integer growthPoint;

    /**
     * 是否为默认等级：0->不是 1->是
     */
    private Integer defaultStatus;
}
