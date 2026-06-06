package com.wsh.hpu.portal;

import com.wsh.hpu.common.properties.JwtProperties;
import com.wsh.hpu.common.properties.OssProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {"com.wsh.hpu.portal","com.wsh.hpu.common","com.wsh.hpu.security"})
@EnableScheduling // 开启定时任务
@EnableConfigurationProperties({JwtProperties.class, OssProperties.class})
public class MallPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(MallPortalApplication.class, args);
    }
}
