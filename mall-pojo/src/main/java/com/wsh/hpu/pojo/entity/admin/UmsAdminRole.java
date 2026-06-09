 package com.wsh.hpu.pojo.entity.admin;

  import com.baomidou.mybatisplus.annotation.IdType;
  import com.baomidou.mybatisplus.annotation.TableId;
  import com.baomidou.mybatisplus.annotation.TableName;
  import lombok.AllArgsConstructor;
  import lombok.Builder;
  import lombok.Data;
  import lombok.NoArgsConstructor;

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  @TableName("ums_admin_role")
  public class UmsAdminRole {

      @TableId(type = IdType.AUTO)
      private Long id;
      private Long adminId;   // 用户ID
      private Long roleId;    // 角色ID

  }