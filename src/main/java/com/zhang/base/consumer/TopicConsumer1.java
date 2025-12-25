package com.zhang.base.consumer;

import com.zhang.base.config.TopicConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 主题模式消费者1（监听队列1，绑定 user.add）
 */
@Component
public class TopicConsumer1 {
    @RabbitListener(queues = TopicConfig.TOPIC_QUEUE_NAME_1)
    public void consumeMessage(String message) {
        System.out.println("【消费者1】从队列1接收消息：" + message);
        System.out.println("【消费者1】处理消息完成：" + message);
    }
}