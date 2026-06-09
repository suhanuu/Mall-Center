 package com.wsh.hpu.admin.mapper;

  import com.baomidou.mybatisplus.core.mapper.BaseMapper;
  import com.wsh.hpu.pojo.entity.admin.UmsPermission;
  import org.apache.ibatis.annotations.Mapper;
  import org.apache.ibatis.annotations.Select;
  import java.util.List;

  @Mapper
  public interface UmsPermissionMapper extends BaseMapper<UmsPermission>
  {

      /** 根据角色ID列表查询权限 */
      List<UmsPermission> selectPermissionsByRoleIds(List<Long> roleIds);
  }