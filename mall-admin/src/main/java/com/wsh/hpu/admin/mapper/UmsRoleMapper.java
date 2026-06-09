package com.wsh.hpu.admin.mapper;

  import com.baomidou.mybatisplus.core.mapper.BaseMapper;
  import com.wsh.hpu.pojo.entity.admin.UmsRole;
  import org.apache.ibatis.annotations.Mapper;
  import org.apache.ibatis.annotations.Select;
  import java.util.List;

  @Mapper
  public interface UmsRoleMapper extends BaseMapper<UmsRole> {

      /** 根据用户ID查询其拥有的角色 */
      @Select("SELECT r.* FROM ums_role r " +
              "INNER JOIN ums_admin_role ar ON r.id = ar.role_id " +
              "WHERE ar.admin_id = #{adminId} AND r.status = 1")
      List<UmsRole> selectRolesByAdminId(Long adminId);
  }