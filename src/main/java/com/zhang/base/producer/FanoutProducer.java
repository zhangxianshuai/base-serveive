package com.zhang.base.producer;

import com.zhang.base.config.FanoutConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 发布/订阅模式生产者
 */
@Component
public class FanoutProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送消息到 Fanout 交换机
     * @param message 消息内容
     */
    public void sendFanoutMessage(String message) {
        // 发送消息：参数1=交换机名，参数2=路由键（Fanout交换机忽略，传空字符串即可），参数3=消息内容
        rabbitTemplate.convertAndSend(FanoutConfig.FANOUT_EXCHANGE_NAME, "", message);
        System.out.println("生产者发送消息到 Fanout 交换机：" + message);
    }
}