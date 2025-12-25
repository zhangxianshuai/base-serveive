package com.zhang.base.producer;

import com.zhang.base.config.RabbitMqConfig;
import com.zhang.base.entity.doc.Test;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * RabbitMQ 消息生产者
 */
@Component
@RequiredArgsConstructor // 构造器注入依赖（替代 @Autowired）
public class RabbitMqProducer {
    // 注入 RabbitTemplate（Spring 自动配置，直接使用）
    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送消息到测试队列
     * @param message 要发送的消息内容
     */
    public void sendTestMessage(String message) {
        // 参数说明：队列名、消息内容
        rabbitTemplate.convertAndSend(RabbitMqConfig.TEST_QUEUE_NAME, message);
        System.out.println("消息发送成功：" + message);
    }

    public void sendUserMessage(Test user) {
        // convertAndSend 会自动将对象转为 JSON（Spring 自动配置了消息转换器）
        rabbitTemplate.convertAndSend(RabbitMqConfig.TEST_QUEUE_NAME, user);
        System.out.println("用户消息发送成功：" + user);
    }

    // 发送消息到 user.add 路由键（对应队列1）
    public void sendDirectMessage1(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.DIRECT_EXCHANGE_NAME,
                RabbitMqConfig.ROUTING_KEY_1,
                message
        );
        System.out.println("直连交换机消息1发送成功：" + message);
    }

    // 发送消息到 user.update 路由键（对应队列2）
    public void sendDirectMessage2(String message) {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.DIRECT_EXCHANGE_NAME,
                RabbitMqConfig.ROUTING_KEY_2,
                message
        );
        System.out.println("直连交换机消息2发送成功：" + message);
    }

    /**
     * 发送用户修改消息
     * @param user 修改后的用户对象
     */
    public void sendUserUpdateMessage(Test user) {
        CorrelationData correlationData = new CorrelationData(UUID.randomUUID().toString());
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.USER_UPDATE_EXCHANGE,
                RabbitMqConfig.USER_UPDATE_ROUTING_KEY,
                user,
                correlationData
        );
        System.out.println("用户修改消息发送成功：" + user);
    }

    /**
     * 发送多条测试消息
     * @param count 消息数量
     */
    public void sendWorkMessages(int count) {
        for (int i = 1; i <= count; i++) {
            String message = "工作队列测试消息 - " + i;
            // 发送消息到工作队列（直接指定队列名，使用默认交换机""）
            rabbitTemplate.convertAndSend(RabbitMqConfig.WORK_QUEUE_NAME, message);
            System.out.println("生产者发送消息：" + message);
            // 休眠500ms，模拟消息分批发送
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}