package com.wsh.hpu.admin.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wsh.hpu.admin.mapper.UmsAdminMapper;
import com.wsh.hpu.admin.mapper.UmsAdminRoleMapper;
import com.wsh.hpu.admin.mapper.UmsRoleMapper;
import com.wsh.hpu.admin.service.UmsAdminService;
import com.wsh.hpu.common.Api.PageResult;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.utils.JwtUtil;
import com.wsh.hpu.common.utils.PasswordEncoderUtil;
import com.wsh.hpu.pojo.dto.admin.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.admin.AdminPageDTO;
import com.wsh.hpu.pojo.dto.admin.UmsAdminDTO;
import com.wsh.hpu.pojo.entity.admin.UmsAdmin;
import com.wsh.hpu.pojo.entity.admin.UmsAdminRole;
import com.wsh.hpu.pojo.entity.admin.UmsRole;
import com.wsh.hpu.pojo.vo.admin.AdminLoginVO;
import com.wsh.hpu.pojo.vo.admin.UmsAdminVO;
import com.wsh.hpu.security.token.JwtTokenProvider;
import com.wsh.hpu.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class UmsAdminSeviceImpl implements UmsAdminService {

    private static final String TOKEN_PREFIX = "admin:token:";

    @Autowired
    private UmsAdminMapper umsAdminMapper;
//    @Autowired
//    private JwtProperties jwtProperties;
//    @Autowired
//    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UmsAdminRoleMapper umsAdminRoleMapper;
    @Autowired
    private UmsRoleMapper umsRoleMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 用户注册
     *
     * @param umsAdminDTO
     * @return
     */
    @Transactional
    @Override
    public UmsAdminVO register(UmsAdminDTO umsAdminDTO) {
        UmsAdmin umsAdmin = new UmsAdmin();
        BeanUtils.copyProperties(umsAdminDTO, umsAdmin);

        // 对密码进行加密
        String encodedPassword = PasswordEncoderUtil.encode(umsAdminDTO.getPassword());
        umsAdmin.setPassword(encodedPassword);
        umsAdmin.setStatus(1);//账号状态 1:启用 0：禁用
        // 插入数据库
        umsAdminMapper.insert(umsAdmin);

        // 自动分配默认角色：EDITOR（只读权限）
        UmsRole defaultRole = umsRoleMapper.selectOne(
                new LambdaQueryWrapper<UmsRole>().eq(UmsRole::getCode, "EDITOR")
        );
        if (defaultRole != null) {
            umsAdminRoleMapper.insert(
                    UmsAdminRole.builder()
                            .adminId(umsAdmin.getId())
                            .roleId(defaultRole.getId())
                            .build()
            );
        }

        return new UmsAdminVO().builder()
                .id(umsAdmin.getId())
                .username(umsAdmin.getUsername())
                .icon(umsAdmin.getIcon())
                .createTime(umsAdmin.getCreateTime())
                .status(umsAdmin.getStatus())
                .build();
    }

    /**
     * 登录
     *
     * @param adminLoginDTO
     * @return
     */
    @Override
    public AdminLoginVO login(AdminLoginDTO adminLoginDTO) {
        //1、查询数据库
        UmsAdmin umsAdmin = umsAdminMapper.selectByPasswordAndUsername(adminLoginDTO);
        //2、判断用户是否存在
        if (umsAdmin == null) {
            throw new BaseException(MessageConstant.LOGIN_FAILED);
        }
        //3、验证密码
        if (!PasswordEncoderUtil.matches(adminLoginDTO.getPassword(), umsAdmin.getPassword())) {
            throw new BaseException(MessageConstant.LOGIN_FAILED);
        }
        //4、判断账号是否被禁用
        if (umsAdmin.getStatus() == 0) {
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }
        //5、生成token
        String token = jwtTokenProvider.createToken(umsAdmin.getId(), umsAdmin.getUsername());
        return AdminLoginVO.builder()
                .token(token)
                .tokenHead("Bearer")
                .build();

    }

    /**
     * 查询用户信息
     *
     * @return
     */
    @Override
    public UmsAdminVO userInfo() {
        // 获取当前登录用户id
        Long id = SecurityUtils.getCurrentUserId();
        //2、根据id查询用户信息
        UmsAdmin umsAdmin = umsAdminMapper.selectById(id);
        return UmsAdminVO.builder()
                .id(umsAdmin.getId())
                .username(umsAdmin.getUsername())
                .icon(umsAdmin.getIcon())
                .createTime(umsAdmin.getCreateTime())
                .status(umsAdmin.getStatus())
                .build();
    }

    /**
     * 登出功能
     */
    @Override
    public void logout() {
        Long adminId = SecurityUtils.getCurrentUserId();
        //把储存在redis的token删除
        if (adminId != null) {
            jwtTokenProvider.invalidateToken(adminId);
        }
    }

    @Override
    public PageResult userList(AdminPageDTO adminPageDTO) {

        // 创建 MyBatis-Plus 分页对象
        Page<UmsAdminVO> page = new Page<>(adminPageDTO.getPageNum(), adminPageDTO.getPageSize());

        // 执行分页查询
        IPage<UmsAdminVO> result = umsAdminMapper.selectAll(page);


        return new PageResult(result.getRecords(), result.getTotal());
    }

    /**
     * 根据id查询用户信息
     *
     * @param id
     * @return
     */
    @Override
    public UmsAdminVO getUserById(Long id) {
        UmsAdmin umsAdmin = umsAdminMapper.searchById(id);
        return UmsAdminVO.builder()
                .id(umsAdmin.getId())
                .username(umsAdmin.getUsername())
                .icon(umsAdmin.getIcon())
                .createTime(umsAdmin.getCreateTime())
                .status(umsAdmin.getStatus())
                .build();
    }

    /**
     * 修改用户信息
     * @param id
     * @param umsAdminDTO
     */

    @Override
    public void updateUser(Long id, UmsAdminDTO umsAdminDTO) {
        UmsAdmin umsAdmin = new UmsAdmin();
        // 将 DTO 转换成实体对象
        BeanUtils.copyProperties(umsAdminDTO, umsAdmin);
        log.info("修改用户信息{}", umsAdmin);
        //密码加密
        if(umsAdminDTO.getPassword() != null)
        {
            String encodedPassword = PasswordEncoderUtil.encode(umsAdminDTO.getPassword());
            umsAdmin.setPassword(encodedPassword);
        }
        umsAdmin.setId(id);
        umsAdminMapper.updateUser(umsAdmin);
    }

    /**
     * 删除用户
     * @param id
     */
    @Override
    public void deleteUser(Long id) {
        umsAdminMapper.deleteById( id);
    }

    /**
     * 更新用户状态
     * @param id
     * @param status
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        // 更新用户状态 使用mybatis-plus
        umsAdminMapper.updateById(UmsAdmin.builder().status(status).id(id).build());
    }
}