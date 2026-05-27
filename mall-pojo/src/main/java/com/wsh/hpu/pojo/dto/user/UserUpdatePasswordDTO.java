package com.wsh.hpu.pojo.dto.user;

import lombok.Data;

@Data
public class UserUpdatePasswordDTO {
    private String telephone;//手机号
    private String password;//密码
    private String authCode;//验证码
}
