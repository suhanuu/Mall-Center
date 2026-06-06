package com.wsh.hpu.portal.service.Impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.exception.BaseException;
import com.wsh.hpu.common.utils.PasswordEncoderUtil;
import com.wsh.hpu.pojo.dto.user.UmsMemberDTO;
import com.wsh.hpu.pojo.dto.user.UserLoginDTO;
import com.wsh.hpu.pojo.dto.user.UserUpdatePasswordDTO;
import com.wsh.hpu.pojo.entity.user.UmsMember;
import com.wsh.hpu.pojo.vo.user.UmsMemberVO;
import com.wsh.hpu.pojo.vo.user.UserLoginVO;
import com.wsh.hpu.portal.mapper.UmsMemberMapper;
import com.wsh.hpu.portal.service.UmsMemberService;
import com.wsh.hpu.security.token.JwtTokenProvider;
import com.wsh.hpu.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
public class UmsMemberServiceImpl implements UmsMemberService {

    @Autowired
    private UmsMemberMapper umsMemberMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
//    @Autowired
//    private JwtProperties jwtProperties;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private static final String AUTH_CODE = "auth:code"; // 验证码key
    private static final String TOKEN_HEAD = "Bearer ";

    /**
     * 会员注册
     *
     * @param umsMemberDTO
     * @return
     */
    @Override
    public UmsMemberVO register(UmsMemberDTO umsMemberDTO) {
        String username = umsMemberDTO.getUsername();
        String phone = umsMemberDTO.getPhone();
        String authCode = umsMemberDTO.getAuthCode();

        if (StringUtils.hasText(phone)) {
            if (!StringUtils.hasText(authCode)) {
                throw new BaseException(MessageConstant.AUTH_CODE_EMPTY);
            }
            String redisKey = AUTH_CODE + phone;
            String redisCode = stringRedisTemplate.opsForValue().get(redisKey);
            // 验证码不存在
            if (redisCode == null) {
                throw new BaseException(MessageConstant.AUTH_CODE_EXPIRED);
            }
            if (!redisCode.equals(authCode)) {
                throw new BaseException(MessageConstant.AUTH_CODE_ERROR);
            }
            stringRedisTemplate.delete(redisKey);
        }
        //判断用户名是否存在
        LambdaQueryWrapper<UmsMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UmsMember::getUsername, username);
        UmsMember existMember = umsMemberMapper.selectOne(queryWrapper);
        if (existMember != null) {
            throw new BaseException(MessageConstant.USERNAME_ALREADY_EXISTS);
        }
        //判断手机号是否存在
        if (StringUtils.hasText(phone)) {
            LambdaQueryWrapper<UmsMember> phoneQueryWrapper = new LambdaQueryWrapper<>();
            phoneQueryWrapper.eq(UmsMember::getPhone, phone);
            UmsMember existPhoneMember = umsMemberMapper.selectOne(phoneQueryWrapper);
            if (existPhoneMember != null) {
                throw new BaseException(MessageConstant.PHONE_ALREADY_EXISTS);
            }
        }
        UmsMember member = new UmsMember();
        member.setUsername(username);// 用户名
        member.setPassword(PasswordEncoderUtil.encode(umsMemberDTO.getPassword()));// 密码
        member.setPhone(phone);// 手机号
        member.setNickname(username);// 默认使用用户名
        member.setStatus(1); //0:禁用，1:启用
        umsMemberMapper.insert(member);
        return new UmsMemberVO().builder()
                .id(member.getId())
                .username(member.getUsername())
                .nickname(member.getNickname())
                .phone(member.getPhone())
                .status(member.getStatus())
                .createTime(member.getCreateTime())
                .icon(member.getIcon())
                .gender(member.getGender())
                .build();

    }

    /**
     * 会员登录
     *
     * @param userLoginDTO
     * @return
     */
    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO) {
        String username = userLoginDTO.getUsername();
        String password = userLoginDTO.getPassword();
        //1、查询条件
        LambdaQueryWrapper<UmsMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UmsMember::getUsername, username);
        //2、查询数据库
        UmsMember member = umsMemberMapper.selectOne(queryWrapper);
        if (member == null) {
            throw new BaseException(MessageConstant.USER_NOT_FOUND);
        }
        //3、判断密码是否相等
        if (!PasswordEncoderUtil.matches(password, member.getPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_ERROR);
        }
        //4、相等、生成token
        String token = jwtTokenProvider.createToken(member.getId(), member.getUsername());
        return new UserLoginVO().builder()
                .token(token)
                .tokenHead(TOKEN_HEAD)
                .build();
    }

    /**
     * 获取会员信息
     *
     * @return
     */
    @Override
    public UmsMemberVO info() {
        Long memberId = SecurityUtils.getCurrentUserId();
        //log.info("memberId:{}", memberId);
        UmsMember member = umsMemberMapper.selectById(memberId);
        return new UmsMemberVO().builder()
                .id(member.getId())
                .username(member.getUsername())
                .nickname(member.getNickname())
                .phone(member.getPhone())
                .status(member.getStatus())
                .createTime(member.getCreateTime())
                .icon(member.getIcon())
                .gender(member.getGender())
                .build();
    }

    /**
     * 修改密码
     *
     * @param userUpdatePasswordDTO
     */
    @Override
    public void updatePassword(UserUpdatePasswordDTO userUpdatePasswordDTO) {
        Long memberId = SecurityUtils.getCurrentUserId();
        UmsMember member = umsMemberMapper.selectById(memberId);
        if (PasswordEncoderUtil.matches(userUpdatePasswordDTO.getPassword(), member.getPassword())) {
            throw new BaseException(MessageConstant.PASSWORD_SAME_AS_OLD);
        }
        //判断验证码
        String redisKey = AUTH_CODE + userUpdatePasswordDTO.getTelephone();
        String redisCode = stringRedisTemplate.opsForValue().get(redisKey);
        if (redisCode == null) {
            throw new BaseException(MessageConstant.AUTH_CODE_EXPIRED);
        }
        if (!redisCode.equals(userUpdatePasswordDTO.getAuthCode())) {
            throw new BaseException(MessageConstant.AUTH_CODE_ERROR);
        }
        stringRedisTemplate.delete(redisKey);
        //修改密码
        member.setPassword(PasswordEncoderUtil.encode(userUpdatePasswordDTO.getPassword()));
        umsMemberMapper.updateById(member);

    }

    /**
     * 刷新token
     *
     * @return
     */
    @Override
    public UserLoginVO refreshToken() {
        long memberId = SecurityUtils.getCurrentUserId();
        UmsMember member = umsMemberMapper.selectById(memberId);
        if (member == null) {
            throw new BaseException(MessageConstant.USER_NOT_FOUND);
        }
        if (member.getStatus() == 0) {
            throw new BaseException(MessageConstant.ACCOUNT_LOCKED);
        }
        // 生成新的 token
       String token = jwtTokenProvider.createToken(member.getId(), member.getUsername());
        return new UserLoginVO().builder()
                .token(token)
                .tokenHead(TOKEN_HEAD)
                .build();
    }
}
