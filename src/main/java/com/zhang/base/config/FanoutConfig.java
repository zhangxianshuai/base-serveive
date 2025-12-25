package com.zhang.base.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 发布/订阅模式（Fanout交换机）配置类
 */
@Configuration
public class FanoutConfig {
    // ========== 1. 声明 Fanout 交换机 ==========
    public static final String FANOUT_EXCHANGE_NAME = "test_fanout_exchange";

    @Bean
    public FanoutExchange fanoutExchange() {
        // 声明持久化 Fanout 交换机（durable = true）
        return new FanoutExchange(FANOUT_EXCHANGE_NAME, true, false);
    }

    // ========== 2. 声明 2 个独立队列 ==========
    // 队列1：用于消费者1接收消息
    public static final String FANOUT_QUEUE_NAME_1 = "test_fanout_queue_1";
    // 队列2：用于消费者2接收消息
    public static final String FANOUT_QUEUE_NAME_2 = "test_fanout_queue_2";

    @Bean
    public Queue fanoutQueue1() {
        // 持久化队列
        return new Queue(FANOUT_QUEUE_NAME_1, true);
    }

    @Bean
    public Queue fanoutQueue2() {
        // 持久化队列
        return new Queue(FANOUT_QUEUE_NAME_2, true);
    }

    // ========== 3. 将 2 个队列绑定到 Fanout 交换机 ==========
    // 绑定队列1到交换机
    @Bean
    public Binding bindingQueue1ToFanoutExchange(Queue fanoutQueue1, FanoutExchange fanoutExchange) {
        // Fanout 交换机忽略路由键，此处 routingKey 传空字符串即可
        return BindingBuilder.bind(fanoutQueue1).to(fanoutExchange);
    }

    // 绑定队列2到交换机
    @Bean
    public Binding bindingQueue2ToFanoutExchange(Queue fanoutQueue2, FanoutExchange fanoutExchange) {
        return BindingBuilder.bind(fanoutQueue2).to(fanoutExchange);
    }
}