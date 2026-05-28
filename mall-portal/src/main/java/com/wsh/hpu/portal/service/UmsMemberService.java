package com.wsh.hpu.portal.service;

import com.wsh.hpu.pojo.dto.user.UmsMemberDTO;
import com.wsh.hpu.pojo.dto.user.UserLoginDTO;
import com.wsh.hpu.pojo.dto.user.UserUpdatePasswordDTO;
import com.wsh.hpu.pojo.vo.user.UmsMemberVO;
import com.wsh.hpu.pojo.vo.user.UserLoginVO;

public interface UmsMemberService {
    /**
     * 会员注册
     * @param umsMemberDTO
     * @return
     */
    UmsMemberVO register(UmsMemberDTO umsMemberDTO);

    /**
     * 登录
      * @param userLoginDTO
     * @return
     */
    UserLoginVO login(UserLoginDTO userLoginDTO);

    /**
     * 获取会员信息
     * @return
     */
    UmsMemberVO info();

    /**
     * 修改密码
     * @param userUpdatePasswordDTO
     */
    void updatePassword(UserUpdatePasswordDTO userUpdatePasswordDTO);

    /**
     * 刷新token
     * @return
     */
    UserLoginVO refreshToken();
}
