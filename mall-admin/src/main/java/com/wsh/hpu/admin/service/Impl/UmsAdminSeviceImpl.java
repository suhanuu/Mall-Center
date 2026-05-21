package com.wsh.hpu.admin.service.Impl;

import com.wsh.hpu.admin.mapper.UmsAdminMapper;
import com.wsh.hpu.admin.service.UmsAdminService;
import com.wsh.hpu.common.context.BaseContext;
import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.utils.JwtUtil;
import com.wsh.hpu.common.utils.PasswordEncoderUtil;
import com.wsh.hpu.pojo.dto.AdminLoginDTO;
import com.wsh.hpu.pojo.dto.UmsAdminDTO;
import com.wsh.hpu.pojo.entity.UmsAdmin;
import com.wsh.hpu.pojo.vo.AdminLoginVO;
import com.wsh.hpu.pojo.vo.UmsAdminVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class UmsAdminSeviceImpl implements UmsAdminService {

    @Autowired
    private UmsAdminMapper umsAdminMapper;
    @Autowired
    private JwtProperties jwtProperties;
    /**
     * 用户注册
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
     * @param adminLoginDTO
     * @return
     */
    //todo 后续可以将jwt令牌存入redis中
    @Override
    public AdminLoginVO login(AdminLoginDTO adminLoginDTO) {
        //1、查询数据库
        UmsAdmin umsAdmin = umsAdminMapper.selectByPasswordAndUsername(adminLoginDTO);
        //2、判断用户是否存在
        if (umsAdmin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        //3、验证密码
        if(!PasswordEncoderUtil.matches(adminLoginDTO.getPassword(), umsAdmin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        //4、判断账号是否被禁用
        if (umsAdmin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        //5、生成token
        Map<String, Object> claims = new HashMap<String, Object>();
        claims.put("username", umsAdmin.getUsername());
        claims.put("id", umsAdmin.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        return AdminLoginVO.builder()
                .token(token)
                .tokenHead("Bearer")
                .build();

    }

    /**
     * 查询用户信息
     * @return
     */
    @Override
    public UmsAdminVO userInfo() {
        // 获取当前登录用户id
       Long id = BaseContext.getCurrentId();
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
    //todo 登出功能 把储存在redis的token删除
    @Override
    public void logout() {

    }
}
