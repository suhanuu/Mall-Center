package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.pojo.dto.user.UmsMemberDTO;
import com.wsh.hpu.pojo.dto.user.UserLoginDTO;
import com.wsh.hpu.pojo.dto.user.UserUpdatePasswordDTO;
import com.wsh.hpu.pojo.vo.user.UmsMemberVO;
import com.wsh.hpu.pojo.vo.user.UserLoginVO;
import com.wsh.hpu.portal.mapper.UmsMemberMapper;
import com.wsh.hpu.portal.service.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/sso")
@Slf4j
@Tag(name = "会员认证")
public class UmsMemberController {
    @Autowired
    private UmsMemberService umsMemberService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private static final String AUTH_CODE = "auth:code"; // 验证码key
    private static final long Auth_code_TTL = 5;// 验证码有效期
    /**
     * 会员注册
     * @param umsMemberDTO
     * @return
     */
    //todo 后续注册需要实现绑定手机号功能
    @PostMapping("/register")
    @Operation(summary = "会员注册")
    public Result<UmsMemberVO> register(@Valid @RequestBody UmsMemberDTO umsMemberDTO) {
        log.info("会员注册{}", umsMemberDTO);
        return Result.success(umsMemberService.register(umsMemberDTO));

    }
    //todo 模拟获取验证码
    @GetMapping("/getAuthCode")
    @Operation(summary = "发送短信验证码")
    public Result<String> sendAuthCode(@RequestParam("telephone") String phone) {
        log.info("发送短信验证码，手机号：{}", phone);

        String code = String.format("%06d", new Random().nextInt(1000000));
        String redisKey = AUTH_CODE + phone;
        stringRedisTemplate.opsForValue().set(redisKey, code, Auth_code_TTL, TimeUnit.MINUTES);
        log.info("验证码已保存至Redis，手机号：{}，验证码：{}", phone, code);

        return Result.success(STR."验证码：\{code}");
    }

    /**
     * 会员登录
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    @Operation(summary = "会员登录")
    public Result<UserLoginVO> login(@Valid @RequestBody UserLoginDTO userLoginDTO) {
        log.info("会员登录{}", userLoginDTO);
        return Result.success(umsMemberService.login(userLoginDTO));
    }

    /**
     * 会员信息
     * @return
     */
    @GetMapping("/info")
    @Operation(summary = "会员信息")
    public Result<UmsMemberVO> info() {
        log.info("会员信息");
        return Result.success(umsMemberService.info());
    }

    /**
     * 修改密码
     * @param userUpdatePasswordDTO
     * @return
     */

    @PutMapping("/updatePassword")
    @Operation(summary = "修改密码")
    public Result updatePassword(@Valid @RequestBody UserUpdatePasswordDTO userUpdatePasswordDTO){
        log.info("修改密码{}", userUpdatePasswordDTO);
        umsMemberService.updatePassword(userUpdatePasswordDTO);
        return Result.success();

    }

    /**
     * 刷新token
     * @return
     */
    @GetMapping("/refreshToken")
    @Operation(summary = "刷新token")
    public Result<UserLoginVO> refreshToken(){
        log.info("刷新token");
        UserLoginVO userLoginVO = umsMemberService.refreshToken();
        return Result.success(userLoginVO);
    }


}
