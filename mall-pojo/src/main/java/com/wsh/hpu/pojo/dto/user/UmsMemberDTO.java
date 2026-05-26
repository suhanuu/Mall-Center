package com.wsh.hpu.pojo.dto.user;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会员表
 */
@Data
public class UmsMemberDTO implements Serializable {

    /**
     * 用户名
     */
    @NotBlank
    private String username;

    /**
     * 密码 (建议在实际业务中存储加密后的密文)
     */
    @NotBlank
    private String password;

    /**
     * 昵称
     */
    @NotBlank
    private String nickname;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 验证码
     */
    private String authCode;

}