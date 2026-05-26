package com.wsh.hpu.pojo.vo.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会员表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UmsMemberVO implements Serializable {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 会员等级ID
     */
    private Long memberLevelId;

    /**
     * 用户名
     */
    private String username;


    /**
     * 昵称
     */
    private String nickname;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态：0->禁用；1->启用
     */
    private Integer status;

    /**
     */
    private LocalDateTime createTime;

    /**
     * 头像URL
     */
    private String icon;

    /**
     * 性别：0->未知；1->男；2->女
     */
    private Integer gender;
}