package com.wsh.hpu.pojo.dto.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;//用户名

    @NotBlank(message = "密码不能为空")
    private String password;//密码
}
