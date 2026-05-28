package com.wsh.hpu.pojo.entity.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 会员收货地址表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("ums_member_receive_address")
public class UmsMemberReceiveAddress implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 收货人名称
     */
    private String name;

    /**
     * 电话号码
     */
    private String phoneNumber;

    /**
     * 省份/直辖市
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 详细地址(街道)
     */
    private String detailAddress;
    /**
     * 是否默认地址
     */
    private Integer defaultStatus;
}