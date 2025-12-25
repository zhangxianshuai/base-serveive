package com.zhang.base.producer;

import com.zhang.base.config.TopicConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 主题模式生产者
 */
@Component
public class TopicProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送消息到 Topic 交换机（指定路由键）
     * @param routingKey 路由键
     * @param message 消息内容
     */
    public void sendTopicMessage(String routingKey, String message) {
        // 发送消息：参数1=交换机名，参数2=路由键，参数3=消息内容
        rabbitTemplate.convertAndSend(TopicConfig.TOPIC_EXCHANGE_NAME, routingKey, message);
        System.out.println("生产者发送消息：路由键=" + routingKey + "，消息内容=" + message);
    }
}