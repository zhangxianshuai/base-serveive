package com.zhang.base.consumer;

import com.zhang.base.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 工作队列消费者1（处理速度慢）
 */
@Component
public class WorkQueueConsumer1 {
    // 轮询分发：无需额外配置；公平分发：添加containerFactory
    @RabbitListener(queues = RabbitMqConfig.WORK_QUEUE_NAME,containerFactory = "fairWorkQueueContainerFactory")
    public void consumeMessage(String message) {
        System.out.println("【消费者1】接收消息：" + message);
        // 模拟慢处理：休眠2000ms
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("【消费者1】处理完成：" + message);
    }
}