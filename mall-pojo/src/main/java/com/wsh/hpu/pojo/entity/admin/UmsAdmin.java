package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("ums_admin")
public class UmsAdmin {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String icon;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer status; //0:禁用 1:启用

}
