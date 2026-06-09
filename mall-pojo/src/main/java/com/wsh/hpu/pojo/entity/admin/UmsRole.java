package com.wsh.hpu.pojo.entity.admin;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  @TableName("ums_role")
  public class UmsRole {

      @TableId(type = IdType.AUTO)
      private Long id;
      private String name;        // 角色名称（如：超级管理员）
      private String code;        // 角色编码（如：SUPER_ADMIN）
      private String description; // 角色描述
      private Integer status;// 0:禁用 1:启用
      @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
      private LocalDateTime createTime;

  }