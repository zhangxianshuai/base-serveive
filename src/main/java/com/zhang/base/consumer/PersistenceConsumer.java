package com.zhang.base.consumer;

import com.zhang.base.config.PersistenceConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消息持久化验证消费者（暂时注释消费逻辑，让消息积压）
 */
@Component
public class PersistenceConsumer {
    // 监听持久化队列（暂时注释，确保消息积压）
    @RabbitListener(queues = PersistenceConfig.PERSISTENT_QUEUE_NAME)
    public void consumePersistentQueueMsg(String message) {
        System.out.println("【持久化队列消费者】接收消息：" + message);
        System.out.println("【持久化队列消费者】处理完成：" + message);
    }

    // 监听非持久化队列（暂时注释，确保消息积压）
    @RabbitListener(queues = PersistenceConfig.NON_PERSISTENT_QUEUE_NAME)
    public void consumeNonPersistentQueueMsg(String message) {
        System.out.println("【非持久化队列消费者】接收消息：" + message);
        System.out.println("【非持久化队列消费者】处理完成：" + message);
    }
}