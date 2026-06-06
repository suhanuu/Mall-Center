package com.wsh.hpu.admin;

import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.properties.OssProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;


@SpringBootApplication
//@MapperScan("com.wsh.hpu.admin.mapper")
@ComponentScan(basePackages = {"com.wsh.hpu.admin","com.wsh.hpu.common","com.wsh.hpu.security"})
@EnableConfigurationProperties({JwtProperties.class, OssProperties.class})
public class MallAdminApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(
                MallAdminApplication.class, args);
    }
}
