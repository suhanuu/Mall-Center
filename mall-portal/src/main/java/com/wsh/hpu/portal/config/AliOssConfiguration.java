package com.wsh.hpu.portal.config;


import com.wsh.hpu.common.properties.OssProperties;
import com.wsh.hpu.common.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@Slf4j
public class AliOssConfiguration {

    @Bean
    @ConditionalOnMissingBean(AliOssUtil.class) //容器只有这一个bean
    public AliOssUtil aliOssUtil(OssProperties ossProperties){
        return new AliOssUtil(ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret(),
                ossProperties.getBucketName());
    }
}
