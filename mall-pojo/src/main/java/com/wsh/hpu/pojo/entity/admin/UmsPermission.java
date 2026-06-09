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
  @TableName("ums_permission")
  public class UmsPermission {

      @TableId(type = IdType.AUTO)
      private Long id;
      private String name;        // 权限名称（如：创建商品）
      private String code;        // 权限编码（如：pms:product:create）
      private String description; // 权限描述
      @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
      private LocalDateTime createTime;

  }