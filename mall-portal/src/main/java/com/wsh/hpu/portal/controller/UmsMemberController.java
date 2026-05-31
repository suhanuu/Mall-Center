package com.wsh.hpu.portal.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.pojo.dto.user.UmsMemberDTO;
import com.wsh.hpu.pojo.dto.user.UserLoginDTO;
import com.wsh.hpu.pojo.dto.user.UserUpdatePasswordDTO;
import com.wsh.hpu.pojo.vo.user.UmsMemberVO;
import com.wsh.hpu.pojo.vo.user.UserLoginVO;
import com.wsh.hpu.portal.mapper.UmsMemberMapper;
import com.wsh.hpu.portal.service.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
    //todo 使用阿里云发送短信
    @GetMapping("/getAuthCode")
    @Operation(summary = "发送短信验证码")
    public Result<String> sendAuthCode(@RequestParam("telephone") String phone, HttpServletRequest request) {
        log.info("发送短信验证码，手机号：{}", phone);

        String clientIp = getClientIp(request);

        // ========== 限流检查 ==========

        // 1. IP 限流：同一 IP 每分钟最多 3 次
        String ipKey = "limit:sms:ip:" + clientIp;
        String ipCount = stringRedisTemplate.opsForValue().get(ipKey);
        if (ipCount != null && Integer.parseInt(ipCount) >= 3) {
            log.warn("IP {} 验证码发送过于频繁", clientIp);
            return Result.error(MessageConstant.SMS_RATE_LIMIT_IP);
        }

        // 2. 手机号限流：同一手机号 60 秒内只能发一次
        String phoneKey = "limit:sms:phone:" + phone;
        Boolean sendBefore = stringRedisTemplate.hasKey(phoneKey);
        if (Boolean.TRUE.equals(sendBefore)) {
            log.warn("手机号 {} 60秒内重复请求验证码", phone);
            return Result.error(MessageConstant.SMS_RATE_LIMIT_PHONE);
        }
        // 3. 每日限流：同一手机号每天最多 10 条
        String dailyKey = "limit:sms:daily:" + phone;
        String dailyCount = stringRedisTemplate.opsForValue().get(dailyKey);
        if (dailyCount != null && Integer.parseInt(dailyCount) >= 10) {
            log.warn("手机号 {} 今日验证码发送已达上限", phone);
            return Result.error(MessageConstant.SMS_DAILY_LIMIT);
        }

        // ========== 通过检查，发送验证码 ==========

        String code = String.format("%06d", new Random().nextInt(1000000));
        String redisKey = AUTH_CODE + phone;
        stringRedisTemplate.opsForValue().set(redisKey, code, Auth_code_TTL, TimeUnit.MINUTES);

        // 记录限流计数
        stringRedisTemplate.opsForValue().increment(ipKey, 1);
        stringRedisTemplate.expire(ipKey, 60, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().set(phoneKey, "1", 60, TimeUnit.SECONDS);
        stringRedisTemplate.opsForValue().increment(dailyKey, 1);
        stringRedisTemplate.expire(dailyKey, getSecondsUntilMidnight(), TimeUnit.SECONDS);

        log.info("验证码已保存至Redis，手机号：{}，验证码：{}", phone, code);
        return Result.success(STR."验证码：\{code}");
    }

    /**
     * 获取客户端真实 IP（支持反向代理）
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");//代理头 真实IP
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");//真实头
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能包含多个 IP（客户端, 代理1, 代理2），取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 距离午夜的秒数（用于每日限流 TTL）
     */
    private long getSecondsUntilMidnight() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
        return ChronoUnit.SECONDS.between(now, midnight);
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
