package com.wsh.hpu.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.entity.UmsAdmin;
import com.wsh.hpu.pojo.vo.AdminLoginVO;
import com.wsh.hpu.pojo.vo.UmsAdminVO;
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

    /**
     * 查询所有用户（分页）
     * @param page 分页对象
     * @return
     */
    @Select("select * from ums_admin")
    IPage<UmsAdminVO> selectAll(Page<UmsAdminVO> page);

    /**
     * 根据id查询用户
     * @param id
     * @return
     */
    UmsAdmin searchById(Long id);

    /**
     * 修改用户信息
     * @param umsAdmin
     */
    void updateUser(UmsAdmin umsAdmin);
}
