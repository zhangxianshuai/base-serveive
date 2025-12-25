package com.zhang.base.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 主题模式（Topic交换机）配置类
 */
@Configuration
public class TopicConfig {
    // ========== 1. 声明 Topic 交换机 ==========
    public static final String TOPIC_EXCHANGE_NAME = "test_topic_exchange";

    @Bean
    public TopicExchange topicExchange() {
        // 声明持久化 Topic 交换机（durable = true）
        return new TopicExchange(TOPIC_EXCHANGE_NAME, true, false);
    }

    // ========== 2. 声明 2 个独立队列 ==========
    // 队列1：绑定路由键 user.add（仅匹配用户新增消息）
    public static final String TOPIC_QUEUE_NAME_1 = "test_topic_queue_1";
    // 队列2：绑定路由键 user.#（匹配所有用户相关消息）
    public static final String TOPIC_QUEUE_NAME_2 = "test_topic_queue_2";

    @Bean
    public Queue topicQueue1() {
        // 持久化队列
        return new Queue(TOPIC_QUEUE_NAME_1, true);
    }

    @Bean
    public Queue topicQueue2() {
        // 持久化队列
        return new Queue(TOPIC_QUEUE_NAME_2, true);
    }

    // ========== 3. 将 2 个队列绑定到 Topic 交换机（指定不同路由键） ==========
    // 队列1 绑定路由键：user.add（精确匹配）
    @Bean
    public Binding bindingQueue1ToTopicExchange(Queue topicQueue1, TopicExchange topicExchange) {
        String routingKey1 = "user.add"; // 精确路由键
        return BindingBuilder.bind(topicQueue1).to(topicExchange).with(routingKey1);
    }

    // 队列2 绑定路由键：user.#（模糊匹配，匹配所有用户相关消息）
    @Bean
    public Binding bindingQueue2ToTopicExchange(Queue topicQueue2, TopicExchange topicExchange) {
        String routingKey2 = "user.#"; // 模糊路由键
        return BindingBuilder.bind(topicQueue2).to(topicExchange).with(routingKey2);
    }
}