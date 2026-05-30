package com.wsh.hpu.pojo.dto.user;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdatePasswordDTO {

    @NotBlank(message = "手机号不能为空")
    private String telephone;//手机号

    @NotBlank(message = "新密码不能为空")
    private String password;//密码

    @NotBlank(message = "验证码不能为空")
    private String authCode;//验证码
}
