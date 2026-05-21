package com.wsh.hpu.admin;

import com.wsh.hpu.common.properties.JwtProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

@SpringBootApplication
//@MapperScan("com.wsh.hpu.admin.mapper")
@EnableConfigurationProperties(JwtProperties.class)
public class MallAdminApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(
                MallAdminApplication.class, args);
    }
}
