package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 会员等级表
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("ums_member_level")
public class UmsMemberLevel implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 等级名称
     */
    private String name;

    /**
     * 需要成长值
     */
    private Integer growthPoint;

    /**
     * 是否为默认等级：0->不是 1->是
     */
    private Integer defaultStatus;
}
