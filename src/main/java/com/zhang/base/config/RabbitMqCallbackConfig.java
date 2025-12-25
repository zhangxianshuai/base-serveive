package com.zhang.base.config;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMqCallbackConfig {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 项目启动后初始化回调
    @EventListener(ApplicationReadyEvent.class)
    public void initCallback() {
        // 1. 消息发送到交换机的确认回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("消息发送失败！原因：" + cause + "，CorrelationId：" + (correlationData != null ? correlationData.getId() : "无"));
                // 补偿逻辑：消息重发/持久化到数据库
            }
        });

        // 2. 消息未投递到队列的返回回调
        rabbitTemplate.setReturnsCallback(returnedMessage -> {
            System.err.println("消息未投递到队列！交换机：" + returnedMessage.getExchange()
                    + "，路由键：" + returnedMessage.getRoutingKey()
                    + "，消息：" + new String(returnedMessage.getMessage().getBody()));
        });
    }
}
