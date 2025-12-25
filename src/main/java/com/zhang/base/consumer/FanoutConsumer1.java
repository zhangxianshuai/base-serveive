package com.zhang.base.consumer;

import com.zhang.base.config.FanoutConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 发布/订阅模式消费者1（监听队列1）
 */
@Component
public class FanoutConsumer1 {
    @RabbitListener(queues = FanoutConfig.FANOUT_QUEUE_NAME_1)
    public void consumeMessage(String message) {
        System.out.println("【消费者1】从队列1接收消息：" + message);
        // 模拟业务处理（无需休眠，直观看到广播效果）
        System.out.println("【消费者1】处理消息完成：" + message);
    }
}