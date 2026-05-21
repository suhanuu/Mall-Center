package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.entity.UmsAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UmsAdminMapper extends BaseMapper<UmsAdmin> {

    /**
     * 根据用户名和密码查询用户
     * @param adminLoginDTO
     * @return
     */
    @Select("select * from ums_admin where username = #{username}")
    UmsAdmin selectByPasswordAndUsername(AdminLoginDTO adminLoginDTO);
}
