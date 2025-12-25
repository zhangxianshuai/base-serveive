package com.zhang.base.consumer;

import com.zhang.base.config.RabbitMqConfig;
import com.zhang.base.entity.doc.Test;
import com.zhang.base.service.TestService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * RabbitMQ 消息消费者
 */
@Component
public class RabbitMqConsumer {

    @Autowired
    private TestService testService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 监听测试队列，消费消息
     * @param message 从队列中获取的消息内容
     */
    @RabbitListener(queues = RabbitMqConfig.TEST_QUEUE_NAME) // 指定监听的队列名
    public void consumeTestMessage(String message) {
        System.out.println("消息接收成功：" + message);
        // 此处可编写业务逻辑（如存储数据库、调用接口等）
    }

    // 在 RabbitMqConsumer 中添加方法
    @RabbitListener(queues = RabbitMqConfig.TEST_QUEUE_NAME)
    public void consumeUserMessage(Test test) {
        System.out.println("用户消息接收成功：" + test);
    }

    // 监听队列1
    @RabbitListener(queues = RabbitMqConfig.DIRECT_QUEUE_1)
    public void consumeDirectQueue1(String message) {
        System.out.println("直连队列1接收消息：" + message);
    }

    // 监听队列2
    @RabbitListener(queues = RabbitMqConfig.DIRECT_QUEUE_2)
    public void consumeDirectQueue2(String message) {
        System.out.println("直连队列2接收消息：" + message);
    }

    @RabbitListener(queues = RabbitMqConfig.USER_UPDATE_QUEUE)
    public void consumeUserUpdateMessage(Test user) {
        String messageKey = "user:update:" + user.getThirdCode(); // 唯一标识（用户ID）
        String lockValue = UUID.randomUUID().toString();

        try {
            // 1. 幂等性控制：确保同一消息只处理一次
            Boolean isProcessed = redisTemplate.opsForValue().setIfAbsent(
                    messageKey, lockValue, 5, TimeUnit.MINUTES // 5分钟过期，避免死锁
            );
            if (Boolean.FALSE.equals(isProcessed)) {
                System.out.println("消息已处理过，无需重复执行：" + user.getThirdCode());
                return;
            }

            // 2. 执行业务逻辑
            System.out.println("接收用户修改消息，处理业务：" + user);
            testService.update(user);

            System.out.println("用户修改业务处理完成");
        } catch (Exception e) {
            System.err.println("用户修改业务处理失败：" + e.getMessage());
            // 异常处理：记录日志，后续手动补偿
        } finally {
            // 3. 释放幂等性锁（可选，若业务执行成功，也可让锁自然过期）
            String currentValue = redisTemplate.opsForValue().get(messageKey);
            if (lockValue.equals(currentValue)) {
                redisTemplate.delete(messageKey);
            }
        }
    }
}
