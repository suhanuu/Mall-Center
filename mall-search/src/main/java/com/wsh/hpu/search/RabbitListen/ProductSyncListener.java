package com.wsh.hpu.search.RabbitListen;


import com.wsh.hpu.search.document.EsProduct;
import com.wsh.hpu.search.repository.ESProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 商品同步消息消费者
 * 监听 RabbitMQ 队列，收到消息后操作 ES
 */
@Component
@Slf4j
public class ProductSyncListener {

    @Autowired
    private ESProductRepository esProductRepository;


    /**
     * 监听同步队列 —— 新增/修改商品
     * @param esProduct 消息体（JSON 自动反序列化为 EsProduct 对象）
     */

    @RabbitListener(queues = "mall.product.sync", containerFactory = "rabbitListenerContainerFactory")
    public void handleSync(EsProduct esProduct){
        log.info("收到同步消息: id={}, name={}", esProduct.getId(),
                esProduct.getName());
        try {
            esProductRepository.save(esProduct);
            log.debug("ES 写入成功: id={}", esProduct.getId());
        } catch (Exception e) {
            log.error("ES 写入失败: id={}, error={}", esProduct.getId(),
                    e.getMessage());
            throw e; // 抛异常，MQ 会自动重试
        }

    }
    /**
     * 监听删除队列 —— 下架/删除商品
     * @param productId 消息体（JSON 自动反序列化为 Long）
     */
    @RabbitListener(queues = "mall.product.delete", containerFactory = "rabbitListenerContainerFactory")
    public void handleDelete(Long productId) {
        log.info("收到删除消息: id={}", productId);
        try {
            esProductRepository.deleteById(productId);
            log.debug("ES 删除成功: id={}", productId);
        } catch (Exception e) {
            log.error("ES 删除失败: id={}, error={}", productId,
                    e.getMessage());
            throw e; // 抛异常，MQ 会自动重试
        }
    }



}
