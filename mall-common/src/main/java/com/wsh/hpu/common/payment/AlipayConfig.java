package com.wsh.hpu.common.payment;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {

    /** 应用ID（沙箱APPID，注意与PID不同） */
    private String appId;

    /** 商家PID */
    private String pid;

    /** 应用私钥（你自己的密钥对中的私钥） */
    private String privateKey;

    /** 支付宝公钥（上传应用公钥后支付宝返回的） */
    private String alipayPublicKey;

    /** 网关地址：沙箱用 https://openapi-sandbox.dl.alipaydev.com/gateway.do */
    private String gatewayUrl;

    /** 异步通知地址 */
    private String notifyUrl;

    /** 同步跳转地址*/
    private String returnUrl;

    /** 格式，固定 json */
    private String format = "json";

    /** 字符集，固定 UTF-8 */
    private String charset = "UTF-8";

    /** 签名方式，固定 RSA2 */
    private String signType = "RSA2";
}
