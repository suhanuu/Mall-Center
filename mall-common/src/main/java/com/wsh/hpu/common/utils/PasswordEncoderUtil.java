package com.wsh.hpu.common.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类
 */
public class PasswordEncoderUtil {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * 对明文密码进行加密
     * @param plainPassword 明文密码
     * @return 加密后的密码
     */
    public static String encode(String plainPassword) {
        return encoder.encode(plainPassword);
    }
    
    /**
     * 验证密码是否匹配
     * @param plainPassword 明文密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String plainPassword, String encodedPassword) {
        return encoder.matches(plainPassword, encodedPassword);
    }
}
