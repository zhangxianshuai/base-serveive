package com.zhang.base.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 消息持久化验证配置类
 */
@Configuration
public class PersistenceConfig {
    // ========== 1. 声明交换机（持久化，本次不做对比） ==========
    public static final String PERSISTENCE_EXCHANGE_NAME = "test_persistence_exchange";

    @Bean
    public TopicExchange persistenceExchange() {
        // durable=true：交换机持久化
        return new TopicExchange(PERSISTENCE_EXCHANGE_NAME, true, false);
    }

    // ========== 2. 声明 2 个队列（持久化 + 非持久化） ==========
    // 队列1：持久化队列（durable=true）
    public static final String PERSISTENT_QUEUE_NAME = "test_persistent_queue";
    // 队列2：非持久化队列（durable=false）
    public static final String NON_PERSISTENT_QUEUE_NAME = "test_non_persistent_queue";

    @Bean
    public Queue persistentQueue() {
        // 参数1：队列名；参数2：durable=true（持久化）；参数3：exclusive=false（非排他）；参数4：autoDelete=false（非自动删除）
        return new Queue(PERSISTENT_QUEUE_NAME, true, false, false);
    }

    @Bean
    public Queue nonPersistentQueue() {
        // durable=false：非持久化队列
        return new Queue(NON_PERSISTENT_QUEUE_NAME, false, false, false);
    }

    // ========== 3. 绑定队列到交换机（指定路由键） ==========
    @Bean
    public org.springframework.amqp.core.Binding bindingPersistentQueue(Queue persistentQueue, TopicExchange persistenceExchange) {
        return org.springframework.amqp.core.BindingBuilder.bind(persistentQueue).to(persistenceExchange).with("persistent.msg");
    }

    @Bean
    public org.springframework.amqp.core.Binding bindingNonPersistentQueue(Queue nonPersistentQueue, TopicExchange persistenceExchange) {
        return org.springframework.amqp.core.BindingBuilder.bind(nonPersistentQueue).to(persistenceExchange).with("non.persistent.msg");
    }
}