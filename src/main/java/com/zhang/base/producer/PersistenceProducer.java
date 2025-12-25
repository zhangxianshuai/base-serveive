package com.zhang.base.producer;

import com.zhang.base.config.PersistenceConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息持久化验证生产者
 */
@Component
public class PersistenceProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送消息（指定是否持久化 + 目标路由键）
     * @param routingKey 路由键（对应队列）
     * @param messageContent 消息内容
     * @param isPersistent 是否持久化消息
     */
    public void sendMessage(String routingKey, String messageContent, boolean isPersistent) {
        // 1. 创建消息属性
        MessageProperties messageProperties = new MessageProperties();
        if (isPersistent) {
            // 设置消息持久化：落地到磁盘
            messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        } else {
            // 消息非持久化：仅存在于内存
            messageProperties.setDeliveryMode(MessageDeliveryMode.NON_PERSISTENT);
        }

        // 2. 创建消息对象
        Message message = new Message(messageContent.getBytes(), messageProperties);

        // 3. 发送消息
        rabbitTemplate.send(PersistenceConfig.PERSISTENCE_EXCHANGE_NAME, routingKey, message);
        System.out.println("发送消息：路由键=" + routingKey + "，是否持久化=" + isPersistent + "，内容=" + messageContent);
    }

    // ========== 封装 3 种核心场景的消息发送 ==========
    // 场景1：持久化队列 + 持久化消息
    public void sendPersistentMsgToPersistentQueue() {
        String routingKey = "persistent.msg";
        String content = "持久化队列+持久化消息- 测试重启后是否留存";
        sendMessage(routingKey, content, true);
    }

    // 场景2：持久化队列 + 非持久化消息
    public void sendNonPersistentMsgToPersistentQueue() {
        String routingKey = "persistent.msg";
        String content = "持久化队列+非持久化消息- 测试重启后是否留存";
        sendMessage(routingKey, content, false);
    }

    // 场景3：非持久化队列 + 持久化消息
    public void sendPersistentMsgToNonPersistentQueue() {
        String routingKey = "non.persistent.msg";
        String content = "非持久化队列+持久化消息- 测试重启后是否留存";
        sendMessage(routingKey, content, true);
    }
}