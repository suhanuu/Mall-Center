package com.wsh.hpu.admin.config;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    //消息转换器
    //rabbitTemplate序列化
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(objectMapper);
    }
    //常量
    public static final String EXCHANGE = "mall.product.exchange";
    public static final String SYNC_QUEUE = "mall.product.sync";
    public static final String DELETE_QUEUE = "mall.product.delete";
    public static final String SYNC_ROUTING_KEY = "product.sync";
    public static final String DELETE_ROUTING_KEY = "product.delete";

    //交换机
    @Bean
    public TopicExchange productExchange() {
        return new TopicExchange(EXCHANGE);
    }
    //队列
    @Bean
    public Queue syncQueue() {
        return new Queue(SYNC_QUEUE);
    }
    @Bean
    public Queue deleteQueue() {
        return new Queue(DELETE_QUEUE);
    }
    //绑定
    @Bean
    public Binding syncBinding() {
        return BindingBuilder
                .bind(syncQueue())
                .to(productExchange())
                .with(SYNC_ROUTING_KEY);
    }
    @Bean
    public Binding deleteBinding() {
        return BindingBuilder
                .bind(deleteQueue())
                .to(productExchange())
                .with(DELETE_ROUTING_KEY);
    }














}
