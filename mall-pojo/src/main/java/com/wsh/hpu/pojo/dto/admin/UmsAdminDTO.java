package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UmsAdminDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;//用户名

    @Size(min = 6, message = "密码至少6位")
    private String password;//密码

    private String icon;//头像url
    private Integer status;
}
