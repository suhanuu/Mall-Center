package com.wsh.hpu.pojo.dto.admin;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UmsAdminDTO {

    private String username;//用户名
    private String password;//密码
    private String icon;//头像url
    private Integer status;
}
