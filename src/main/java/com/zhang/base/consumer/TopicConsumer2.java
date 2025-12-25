package com.zhang.base.consumer;

import com.zhang.base.config.TopicConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 主题模式消费者2（监听队列2，绑定 user.#）
 */
@Component
public class TopicConsumer2 {
    @RabbitListener(queues = TopicConfig.TOPIC_QUEUE_NAME_2)
    public void consumeMessage(String message) {
        System.out.println("【消费者2】从队列2接收消息：" + message);
        System.out.println("【消费者2】处理消息完成：" + message);
    }
}